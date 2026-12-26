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

import java.io.File;

final class UpdateInstaller {
    static final String APK_MIME = "application/vnd.android.package-archive";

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
        for (File file : files) {
            String name = file.getName();
            if (file.isFile()
                && !file.equals(keep)
                && name.startsWith("npltz-update-")
                && name.endsWith(".apk")) {
                file.delete();
            }
        }
    }

    static long enqueue(Context context, UpdateChecker.Release release,
                        String title, String description) {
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

    static void removeDownload(Context context, long downloadId) {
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
        Uri uri = FileProvider.getUriForFile(
            activity,
            activity.getPackageName() + ".updates",
            file
        );
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, APK_MIME);
        intent.setClipData(android.content.ClipData.newRawUri("update", uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }
}
