// downloads release apks and opens the system package installer.
package com.harilvfs.npltz;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;

import androidx.core.content.FileProvider;

import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.Map;

final class UpdateInstaller {
    static final String APK_MIME = "application/vnd.android.package-archive";

    private static final long FIRST_IN_APP_DOWNLOAD_ID = 1L << 30;
    private static final Map<Long, InAppDownload> IN_APP_DOWNLOADS = new HashMap<>();
    private static long nextInAppDownloadId = FIRST_IN_APP_DOWNLOAD_ID;

    private UpdateInstaller() {
    }

    static String fileName(String tag) {
        String safe = tag == null ? "update" : tag.replaceAll("[^A-Za-z0-9._-]", "_");
        if (safe.isEmpty()) {
            safe = "update";
        }
        return "npltz-update-" + safe + ".apk";
    }

    static File updateFile(Context context, String tag) {
        File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (dir == null) {
            dir = new File(context.getFilesDir(), Environment.DIRECTORY_DOWNLOADS);
        }
        return new File(dir, fileName(tag));
    }

    static void cleanupOtherUpdates(Context context, String keepTag) {
        File keep = updateFile(context, keepTag);
        File dir = keep.getParentFile();
        if (dir == null) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        String keepName = keep.getName();
        for (File file : files) {
            String name = file.getName();
            if (file.isFile()
                && !name.equals(keepName)
                && !name.equals(keepName + ".part")
                && name.startsWith("npltz-update-")
                && (name.endsWith(".apk") || name.endsWith(".apk.part"))) {
                file.delete();
            }
        }
    }

    static long enqueue(Context context, UpdateChecker.Release release,
                        String title, String description) {
        if (useInAppDownloader()) {
            return startInAppDownload(context, release);
        }
        DownloadManager manager = (DownloadManager) context.getSystemService(
            Context.DOWNLOAD_SERVICE
        );
        if (manager == null) {
            throw new IllegalStateException("download manager unavailable");
        }
        File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (dir == null) {
            throw new IllegalStateException("download storage unavailable");
        }
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("download directory unavailable");
        }
        File file = new File(dir, fileName(release.tag));
        if (file.exists()) {
            file.delete();
        }
        DownloadManager.Request request = new DownloadManager.Request(
            Uri.parse(release.downloadUrl)
        );
        request.setTitle(title);
        request.setDescription(description);
        request.setMimeType(APK_MIME);
        request.setNotificationVisibility(
            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
        );
        request.setAllowedOverMetered(true);
        request.setAllowedOverRoaming(false);
        request.addRequestHeader("User-Agent", "Npltz-Android");
        request.setDestinationInExternalFilesDir(
            context,
            Environment.DIRECTORY_DOWNLOADS,
            fileName(release.tag)
        );
        return manager.enqueue(request);
    }

    // old system tls can't verify github, so download in-app with bundled roots.
    private static boolean useInAppDownloader() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1;
    }

    private static long startInAppDownload(Context context, UpdateChecker.Release release) {
        File target = updateFile(context, release.tag);
        File dir = target.getParentFile();
        if (dir == null) {
            throw new IllegalStateException("download directory unavailable");
        }
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("download directory unavailable");
        }
        if (target.exists() && !target.delete()) {
            throw new IllegalStateException("update file unavailable");
        }
        File part = new File(dir, target.getName() + ".part");
        if (part.exists()) {
            part.delete();
        }
        long id;
        InAppDownload task;
        synchronized (IN_APP_DOWNLOADS) {
            id = nextInAppDownloadId++;
            task = new InAppDownload(release.downloadUrl, part, target);
            IN_APP_DOWNLOADS.put(id, task);
        }
        task.thread = new Thread(() -> download(task), "npltz-update-download");
        task.thread.start();
        return id;
    }

    private static void download(InAppDownload task) {
        task.status = DownloadManager.STATUS_RUNNING;
        HttpURLConnection connection = null;
        InputStream input = null;
        OutputStream output = null;
        try {
            connection = TlsCompat.open(
                task.url,
                "application/octet-stream",
                "Npltz-Android"
            );
            task.connection = connection;
            if (task.cancelled) {
                throw new IOException("cancelled");
            }
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("unexpected HTTP status " + status);
            }
            long total = parseContentLength(connection.getHeaderField("Content-Length"));
            if (total > 0) {
                task.total = total;
            }
            input = connection.getInputStream();
            output = new BufferedOutputStream(new FileOutputStream(task.part));
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                if (task.cancelled) {
                    throw new IOException("cancelled");
                }
                output.write(buffer, 0, read);
                task.downloaded += read;
            }
            output.flush();
            closeQuietly(output);
            output = null;
            closeQuietly(input);
            input = null;
            connection.disconnect();
            connection = null;
            task.connection = null;
            if (task.cancelled) {
                throw new IOException("cancelled");
            }
            if (task.part.length() <= 0) {
                throw new IOException("empty update file");
            }
            if (task.target.exists() && !task.target.delete()) {
                throw new IOException("cannot replace update file");
            }
            if (!task.part.renameTo(task.target)) {
                throw new IOException("cannot finalize update file");
            }
            task.status = DownloadManager.STATUS_SUCCESSFUL;
        } catch (Exception exception) {
            closeQuietly(output);
            closeQuietly(input);
            if (connection != null) {
                connection.disconnect();
            }
            task.connection = null;
            task.part.delete();
            task.status = DownloadManager.STATUS_FAILED;
        }
    }

    private static long parseContentLength(String value) {
        if (value == null) {
            return -1L;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException exception) {
            return -1L;
        }
    }

    private static void closeQuietly(Closeable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (IOException ignored) {
        }
    }

    static final class Progress {
        final int status;
        final long downloaded;
        final long total;

        Progress(int status, long downloaded, long total) {
            this.status = status;
            this.downloaded = downloaded;
            this.total = total;
        }
    }

    static Progress progress(Context context, long downloadId) {
        synchronized (IN_APP_DOWNLOADS) {
            InAppDownload task = IN_APP_DOWNLOADS.get(downloadId);
            if (task != null) {
                return new Progress(task.status, task.downloaded, task.total);
            }
        }
        if (useInAppDownloader()) {
            return new Progress(-1, 0, -1);
        }
        DownloadManager manager = (DownloadManager) context.getSystemService(
            Context.DOWNLOAD_SERVICE
        );
        if (manager == null) {
            return new Progress(-1, 0, -1);
        }
        try (Cursor cursor = manager.query(
            new DownloadManager.Query().setFilterById(downloadId))) {
            if (cursor == null || !cursor.moveToFirst()) {
                return new Progress(-1, 0, -1);
            }
            int statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
            int downloadedIndex = cursor.getColumnIndex(
                DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR
            );
            int totalIndex = cursor.getColumnIndex(
                DownloadManager.COLUMN_TOTAL_SIZE_BYTES
            );
            int status = statusIndex >= 0 ? cursor.getInt(statusIndex) : -1;
            long downloaded = downloadedIndex >= 0
                ? Math.max(0L, cursor.getLong(downloadedIndex))
                : 0L;
            long total = totalIndex >= 0 ? cursor.getLong(totalIndex) : -1L;
            return new Progress(status, downloaded, total);
        } catch (RuntimeException exception) {
            return new Progress(-1, 0, -1);
        }
    }

    static int status(Context context, long downloadId) {
        synchronized (IN_APP_DOWNLOADS) {
            InAppDownload task = IN_APP_DOWNLOADS.get(downloadId);
            if (task != null) {
                return task.status;
            }
        }
        if (useInAppDownloader()) {
            return -1;
        }
        DownloadManager manager = (DownloadManager) context.getSystemService(
            Context.DOWNLOAD_SERVICE
        );
        if (manager == null) {
            return -1;
        }
        try (Cursor cursor = manager.query(
            new DownloadManager.Query().setFilterById(downloadId))) {
            if (cursor == null || !cursor.moveToFirst()) {
                return -1;
            }
            int index = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
            return index >= 0 ? cursor.getInt(index) : -1;
        } catch (RuntimeException exception) {
            return -1;
        }
    }

    static void forgetDownload(long downloadId) {
        synchronized (IN_APP_DOWNLOADS) {
            IN_APP_DOWNLOADS.remove(downloadId);
        }
    }

    static void removeDownload(Context context, long downloadId) {
        InAppDownload task;
        synchronized (IN_APP_DOWNLOADS) {
            task = IN_APP_DOWNLOADS.remove(downloadId);
        }
        if (task != null) {
            task.cancelled = true;
            HttpURLConnection connection = task.connection;
            if (connection != null) {
                connection.disconnect();
            }
            if (task.thread != null) {
                task.thread.interrupt();
            }
            task.part.delete();
            return;
        }
        if (useInAppDownloader()) {
            return;
        }
        DownloadManager manager = (DownloadManager) context.getSystemService(
            Context.DOWNLOAD_SERVICE
        );
        if (manager == null) {
            return;
        }
        try {
            manager.remove(downloadId);
        } catch (RuntimeException exception) {
            // the download is already gone.
        }
    }

    static boolean canInstall(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return true;
        }
        return context.getPackageManager().canRequestPackageInstalls();
    }

    static boolean openInstallPermissionSettings(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return false;
        }
        Uri packageUri = Uri.parse("package:" + context.getPackageName());
        Intent intent = new Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            packageUri
        );
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
            return true;
        } catch (RuntimeException exception) {
            try {
                Intent details = new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    packageUri
                );
                details.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(details);
                return true;
            } catch (RuntimeException ignored) {
                return false;
            }
        }
    }

    static void install(Activity activity, String tag) {
        File file = updateFile(activity, tag);
        if (!file.isFile()) {
            throw new IllegalStateException("update file missing");
        }
        boolean legacyInstaller = Build.VERSION.SDK_INT < Build.VERSION_CODES.N;
        Uri uri = legacyInstaller
            ? Uri.fromFile(file)
            : FileProvider.getUriForFile(
                activity,
                activity.getPackageName() + ".updates",
                file
            );
        Intent intent = new Intent(legacyInstaller
            ? Intent.ACTION_VIEW
            : Intent.ACTION_INSTALL_PACKAGE);
        intent.setDataAndType(uri, APK_MIME);
        if (!legacyInstaller) {
            intent.setClipData(android.content.ClipData.newRawUri("update", uri));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }

    private static final class InAppDownload {
        final String url;
        final File part;
        final File target;
        volatile int status = DownloadManager.STATUS_PENDING;
        volatile long downloaded;
        volatile long total = -1L;
        volatile boolean cancelled;
        volatile HttpURLConnection connection;
        Thread thread;

        InAppDownload(String url, File part, File target) {
            this.url = url;
            this.part = part;
            this.target = target;
        }
    }
}
