package com.example.relebohilemarupingfarmcaresystem.dashboard.farmer;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.example.relebohilemarupingfarmcaresystem.util.NotificationHelper;
import com.example.relebohilemarupingfarmcaresystem.worker.AlertCheckWorker;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.concurrent.TimeUnit;

public class FarmerDashboard extends AppCompatActivity {
    BottomNavigationView bottomNav;
    ActivityResultLauncher<String> notifPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_dashboard);

        NotificationHelper.createChannel(this);
        scheduleAlertWorker();

        notifPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> {});

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        bottomNav = findViewById(R.id.farmerBottomNav);
        loadFragment(new FarmerHome());

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) {
                loadFragment(new FarmerHome());
            } else if (id == R.id.reports) {
               loadFragment(new FarmerReport());
            } else if (id == R.id.alerts) {
                NotificationHelper.markAlertsAsSeen(this, getLatestAlertId());
                clearAlertBadge();
                loadFragment(new FarmerAlert());
            } else if (id == R.id.profile) {
                loadFragment(new FarmerProfile());
            }
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkForNewAlerts();
    }

    private void scheduleAlertWorker() {
        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                AlertCheckWorker.class, 15, TimeUnit.MINUTES)
                .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "alert_check",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest);
    }

    private void checkForNewAlerts() {
        DBHelper dbHelper = new DBHelper(this);
        Cursor c = dbHelper.getLatestAlert();
        if (c.moveToFirst()) {
            int latestId = c.getInt(0);
            String title  = c.getString(1);
            String message = c.getString(2);
            int lastSeen = NotificationHelper.getLastSeenAlertId(this);
            if (latestId > lastSeen) {
                NotificationHelper.sendAlertNotification(this, title, message);
                showAlertBadge();
            }
        }
        c.close();
        dbHelper.close();
    }

    private int getLatestAlertId() {
        DBHelper dbHelper = new DBHelper(this);
        Cursor c = dbHelper.getLatestAlert();
        int id = 0;
        if (c.moveToFirst()) id = c.getInt(0);
        c.close();
        dbHelper.close();
        return id;
    }

    private void showAlertBadge() {
        bottomNav.getOrCreateBadge(R.id.alerts);
    }

    private void clearAlertBadge() {
        bottomNav.removeBadge(R.id.alerts);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.farmerFragmentContainer, fragment)
                .commit();
    }
}