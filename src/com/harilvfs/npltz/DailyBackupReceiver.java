// writes the daily automatic backup at the scheduled time.
package com.harilvfs.npltz;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class DailyBackupReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null
            || !BackupManager.ACTION_DAILY_BACKUP.equals(intent.getAction())) {
            return;
        }
        Prefs prefs = new Prefs(context);
        if (!prefs.isAutoBackupEnabled()) {
            return;
        }
        final PendingResult result = goAsync();
        BackupManager.scheduleDailyBackup(
            context,
            prefs.getBackupHour(),
            prefs.getBackupMinute()
        );
        BackupManager.runScheduledBackup(context, result::finish);
    }
}
