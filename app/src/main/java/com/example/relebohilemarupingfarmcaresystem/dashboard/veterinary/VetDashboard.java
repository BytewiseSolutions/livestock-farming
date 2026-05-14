package com.example.relebohilemarupingfarmcaresystem.dashboard.veterinary;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class VetDashboard extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vet_dashboard);

        BottomNavigationView bottomNav = findViewById(R.id.vetBottomNav);
        loadFragment(new VetHome());

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_vet_dashboard) {
                loadFragment(new VetHome());
            } else if (id == R.id.nav_pending_reports) {
                loadFragment(new VetReports());
            } else if (id == R.id.nav_responses) {
                loadFragment(new Responses());
            } else if (id == R.id.nav_alerts) {
                loadFragment(new VetAlerts());
            } else if (id == R.id.nav_profile) {
                loadFragment(new VetProfile());
            }
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.vetFragmentContainer, fragment)
                .commit();
    }
}