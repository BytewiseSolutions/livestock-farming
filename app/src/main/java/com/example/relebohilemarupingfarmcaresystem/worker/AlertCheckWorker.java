package com.example.relebohilemarupingfarmcaresystem.worker;

import android.content.Context;
import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.example.relebohilemarupingfarmcaresystem.util.NotificationHelper;

public class AlertCheckWorker extends Worker {

    public AlertCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        DBHelper dbHelper = new DBHelper(getApplicationContext());
        Cursor c = dbHelper.getLatestAlert();
        if (c.moveToFirst()) {
            int latestId   = c.getInt(0);
            String title   = c.getString(1);
            String message = c.getString(2);
            int lastSeen   = NotificationHelper.getLastSeenAlertId(getApplicationContext());
            if (latestId > lastSeen) {
                NotificationHelper.sendAlertNotification(getApplicationContext(), title, message);
                NotificationHelper.markAlertsAsSeen(getApplicationContext(), latestId);
            }
        }
        c.close();
        dbHelper.close();
        return Result.success();
    }
}
