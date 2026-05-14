package com.example.relebohilemarupingfarmcaresystem.dashboard.admin;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.relebohilemarupingfarmcaresystem.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashboard extends AppCompatActivity {
    BottomNavigationView bottomNav;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        bottomNav = findViewById(R.id.adminBottomNav);
        loadFragment(new AdminHome());

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                loadFragment(new AdminHome());
            } else if (id == R.id.nav_users) {
                loadFragment(new AdminUsers());
            } else if (id == R.id.nav_reports) {
                loadFragment(new AdminReports());
            } else if (id == R.id.nav_alerts) {
                loadFragment(new AdminAlerts());
            } else if (id == R.id.nav_profile) {
                loadFragment(new AdminProfile());
            }
            return true;
        });
    }
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.adminFragmentContainer, fragment)
                .commit();
    }
}
