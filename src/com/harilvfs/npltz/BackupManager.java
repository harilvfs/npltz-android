// exports and restores events and settings as a JSON backup file.
package com.harilvfs.npltz;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

final class BackupManager {
    private static final String PREFS_FILE = "npltz";
    private static final String KEY_EVENTS = "calendar_events_v1";
    private static final String FORMAT = "npltz-backup";
    private static final int FORMAT_VERSION = 1;
    private static final int MAX_BACKUP_BYTES = 5 * 1024 * 1024;
    private static final int MAX_EVENTS = 600;
    private static final int MAX_TITLE = 80;
    private static final int MAX_NOTE = 500;
    private static final String AUTO_BACKUP_NAME = "npltz-autobackup.json";
    private static final String AUTO_BACKUP_DIR =
        Environment.DIRECTORY_DOWNLOADS + "/Npltz/";
    private static final ExecutorService AUTO_BACKUP_EXECUTOR =
        Executors.newSingleThreadExecutor();
    private static final AtomicBoolean AUTO_BACKUP_RUNNING = new AtomicBoolean(false);
    private static final AtomicBoolean AUTO_BACKUP_DIRTY = new AtomicBoolean(false);

    static final class Backup {
        final Map<String, Object> values;
        final JSONArray events;
        final int eventCount;
        final int settingCount;

        Backup(Map<String, Object> values, JSONArray events) {
            this.values = values;
            this.events = events;
            this.eventCount = events.length();
            this.settingCount = values.size();
        }
    }

    private BackupManager() {
    }

    static String suggestedFileName() {
        LocalDateTime now = LocalDateTime.now();
        return String.format(
            Locale.US,
            "npltz-backup-%04d%02d%02d-%02d%02d.json",
            now.getYear(),
            now.getMonthValue(),
            now.getDayOfMonth(),
            now.getHour(),
            now.getMinute()
        );
    }

    static void write(Context context, OutputStream out) throws IOException, JSONException {
        SharedPreferences prefs = context.getApplicationContext()
            .getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
        JSONObject root = new JSONObject();
        root.put("format", FORMAT);
        root.put("version", FORMAT_VERSION);
        root.put("createdAt", Instant.now().toString());
        root.put("events", sanitizeEvents(parseArray(prefs.getString(KEY_EVENTS, "[]"))));

        JSONArray entries = new JSONArray();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (KEY_EVENTS.equals(entry.getKey()) || entry.getValue() == null) {
                continue;
            }
            JSONObject item = encodeValue(entry.getKey(), entry.getValue());
            if (item != null) {
                entries.put(item);
            }
        }
        root.put("preferences", entries);

        byte[] bytes = root.toString(2).getBytes(StandardCharsets.UTF_8);
        out.write(bytes);
        out.flush();
    }

    static Backup read(InputStream in) throws IOException, JSONException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = in.read(chunk)) != -1) {
            if (buffer.size() + read > MAX_BACKUP_BYTES) {
                throw new IOException("Backup file is too large");
            }
            buffer.write(chunk, 0, read);
        }
        String raw = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        if (raw.startsWith("\uFEFF")) {
            raw = raw.substring(1);
        }
        JSONObject root = new JSONObject(raw);
        if (!FORMAT.equals(root.optString("format"))) {
            throw new JSONException("Not an Npltz backup");
        }
        int version = root.optInt("version", 0);
        if (version < 1 || version > FORMAT_VERSION) {
            throw new JSONException("Unsupported backup version");
        }
        JSONArray rawEvents = root.optJSONArray("events");
        JSONArray entries = root.optJSONArray("preferences");
        if (rawEvents == null || entries == null) {
            throw new JSONException("Missing backup data");
        }
        JSONArray events = sanitizeEvents(rawEvents);
        Map<String, Object> values = new HashMap<>();
        for (int i = 0; i < entries.length(); i++) {
            JSONObject item = entries.optJSONObject(i);
            if (item == null) {
                throw new JSONException("Invalid preference entry");
            }
            String key = item.getString("key");
            if (key == null || key.isEmpty() || KEY_EVENTS.equals(key)) {
                throw new JSONException("Invalid preference key");
            }
            String type = item.getString("type");
            if (!item.has("value")) {
                throw new JSONException("Missing preference value");
            }
            values.put(key, decodeValue(type, item.get("value")));
        }
        return new Backup(values, events);
    }

    static void apply(Context context, Backup backup) {
        SharedPreferences prefs = context.getApplicationContext()
            .getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit().clear();
        for (Map.Entry<String, Object> entry : backup.values.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (value instanceof Boolean) {
                editor.putBoolean(key, (Boolean) value);
            } else if (value instanceof Integer) {
                editor.putInt(key, (Integer) value);
            } else if (value instanceof Long) {
                editor.putLong(key, (Long) value);
            } else if (value instanceof Float) {
                editor.putFloat(key, (Float) value);
            } else if (value instanceof String) {
                editor.putString(key, (String) value);
            } else if (value instanceof Set) {
                Set<String> strings = new HashSet<>();
                for (Object element : (Set<?>) value) {
                    if (element != null) {
                        strings.add(String.valueOf(element));
                    }
                }
                editor.putStringSet(key, strings);
            }
        }
        editor.putString(KEY_EVENTS, backup.events.toString());
        if (!editor.commit()) {
            throw new IllegalStateException("Could not write restored preferences");
        }
        scheduleAutoBackup(context);
    }

    static void scheduleAutoBackup(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        final Context appContext = context.getApplicationContext();
        AUTO_BACKUP_DIRTY.set(true);
        if (!AUTO_BACKUP_RUNNING.compareAndSet(false, true)) {
            return;
        }
        AUTO_BACKUP_EXECUTOR.execute(() -> {
            try {
                do {
                    AUTO_BACKUP_DIRTY.set(false);
                    try {
                        writeAutoBackup(appContext);
                    } catch (Exception ignored) {
                    }
                } while (AUTO_BACKUP_DIRTY.get());
            } finally {
                AUTO_BACKUP_RUNNING.set(false);
                if (AUTO_BACKUP_DIRTY.get()) {
                    scheduleAutoBackup(appContext);
                }
            }
        });
    }

    @android.annotation.TargetApi(Build.VERSION_CODES.Q)
    private static void writeAutoBackup(Context context) throws IOException, JSONException {
        ContentResolver resolver = context.getContentResolver();
        Uri existing = findAutoBackup(resolver);
        if (existing != null && writeBackupToUri(context, resolver, existing)) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, AUTO_BACKUP_NAME);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, AUTO_BACKUP_DIR);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            throw new IOException("Could not create auto-backup file");
        }
        try (OutputStream out = resolver.openOutputStream(uri, "wt")) {
            if (out == null) {
                throw new IOException("Could not open auto-backup file");
            }
            write(context, out);
        } catch (Exception exception) {
            resolver.delete(uri, null, null);
            if (exception instanceof IOException) {
                throw (IOException) exception;
            }
            if (exception instanceof JSONException) {
                throw (JSONException) exception;
            }
            throw new IOException("Could not write auto-backup file");
        }
        ContentValues done = new ContentValues();
        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolver.update(uri, done, null, null);
    }

    private static boolean writeBackupToUri(Context context, ContentResolver resolver, Uri uri) {
        try (OutputStream out = resolver.openOutputStream(uri, "wt")) {
            if (out == null) {
                return false;
            }
            write(context, out);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    @android.annotation.TargetApi(Build.VERSION_CODES.Q)
    private static Uri findAutoBackup(ContentResolver resolver) {
        String[] projection = new String[]{MediaStore.MediaColumns._ID};
        String selection = MediaStore.MediaColumns.DISPLAY_NAME + "=? AND "
            + MediaStore.MediaColumns.RELATIVE_PATH + "=?";
        String[] args = new String[]{AUTO_BACKUP_NAME, AUTO_BACKUP_DIR};
        try (Cursor cursor = resolver.query(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            args,
            null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                long id = cursor.getLong(0);
                return ContentUris.withAppendedId(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    id
                );
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static JSONObject encodeValue(String key, Object value) throws JSONException {
        JSONObject item = new JSONObject();
        item.put("key", key);
        if (value instanceof Boolean) {
            item.put("type", "boolean");
            item.put("value", value);
        } else if (value instanceof Integer) {
            item.put("type", "int");
            item.put("value", value);
        } else if (value instanceof Long) {
            item.put("type", "long");
            item.put("value", value);
        } else if (value instanceof Float) {
            item.put("type", "float");
            item.put("value", value);
        } else if (value instanceof String) {
            item.put("type", "string");
            item.put("value", value);
        } else if (value instanceof Set) {
            JSONArray array = new JSONArray();
            for (Object element : (Set<?>) value) {
                if (element != null) {
                    array.put(String.valueOf(element));
                }
            }
            item.put("type", "string_set");
            item.put("value", array);
        } else {
            return null;
        }
        return item;
    }

    private static Object decodeValue(String type, Object raw) throws JSONException {
        if ("boolean".equals(type)) {
            if (!(raw instanceof Boolean)) {
                throw new JSONException("Invalid boolean value");
            }
            return raw;
        }
        if ("int".equals(type)) {
            if (!(raw instanceof Number)) {
                throw new JSONException("Invalid int value");
            }
            return ((Number) raw).intValue();
        }
        if ("long".equals(type)) {
            if (!(raw instanceof Number)) {
                throw new JSONException("Invalid long value");
            }
            return ((Number) raw).longValue();
        }
        if ("float".equals(type)) {
            if (!(raw instanceof Number)) {
                throw new JSONException("Invalid float value");
            }
            return ((Number) raw).floatValue();
        }
        if ("string".equals(type)) {
            if (!(raw instanceof String)) {
                throw new JSONException("Invalid string value");
            }
            return raw;
        }
        if ("string_set".equals(type)) {
            if (!(raw instanceof JSONArray)) {
                throw new JSONException("Invalid string set value");
            }
            Set<String> values = new HashSet<>();
            JSONArray array = (JSONArray) raw;
            for (int i = 0; i < array.length(); i++) {
                values.add(array.getString(i));
            }
            return values;
        }
        throw new JSONException("Unknown preference type");
    }

    private static JSONArray parseArray(String raw) {
        if (raw == null || raw.isEmpty()) {
            return new JSONArray();
        }
        try {
            return new JSONArray(raw);
        } catch (JSONException exception) {
            return new JSONArray();
        }
    }

    private static JSONArray sanitizeEvents(JSONArray raw) {
        JSONArray result = new JSONArray();
        int limit = Math.min(raw.length(), MAX_EVENTS);
        for (int i = 0; i < limit; i++) {
            JSONObject source = raw.optJSONObject(i);
            if (source == null) {
                continue;
            }
            long id = source.optLong("id", 0L);
            int year = source.optInt("year", 0);
            int month = source.optInt("month", 0);
            int day = source.optInt("day", 0);
            String title = clean(source.optString("title", ""), MAX_TITLE);
            if (id <= 0 || !validDate(year, month, day) || title.isEmpty()) {
                continue;
            }
            try {
                JSONObject event = new JSONObject();
                event.put("id", id);
                event.put("year", year);
                event.put("month", month);
                event.put("day", day);
                event.put("hour", Math.max(0, Math.min(23, source.optInt("hour", 0))));
                event.put("minute", Math.max(0, Math.min(59, source.optInt("minute", 0))));
                event.put("title", title);
                event.put("note", clean(source.optString("note", ""), MAX_NOTE));
                event.put("notified", source.optBoolean("notified", false));
                result.put(event);
            } catch (JSONException ignored) {
            }
        }
        return result;
    }

    private static boolean validDate(int year, int month, int day) {
        return year >= CalendarLogic.BS_EPOCH_YEAR
            && year <= CalendarLogic.BS_MAX_YEAR
            && month >= 1
            && month <= 12
            && day >= 1
            && day <= CalendarLogic.daysInMonth(year, month);
    }

    private static String clean(String value, int limit) {
        String clean = value == null ? "" : value.trim();
        if (clean.length() > limit) {
            clean = clean.substring(0, limit).trim();
        }
        return clean;
    }
}
