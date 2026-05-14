package com.example.relebohilemarupingfarmcaresystem.dashboard.admin;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;

public class AdminHome extends Fragment {
    DBHelper dbHelper;
    TextView txtUsers, txtReports, txtAlerts, txtAnimals;

    public AdminHome() {
        // Required empty public constructor
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        dbHelper = new DBHelper(getContext());
        txtUsers   = view.findViewById(R.id.txtUsersCount);
        txtReports = view.findViewById(R.id.txtReportsCount);
        txtAlerts  = view.findViewById(R.id.txtAlertsCount);
        txtAnimals = view.findViewById(R.id.txtAnimalsCount);

        Button btnAddUser    = view.findViewById(R.id.btnAddUser);
        Button btnViewReports = view.findViewById(R.id.btnViewReports);
        View usersCard = view.findViewById(R.id.cardUsers);
        View reportsCard = view.findViewById(R.id.cardReports);
        View alertsCard = view.findViewById(R.id.cardAlerts);
        View animalsCard = view.findViewById(R.id.cardAnimals);

        MaterialToolbar toolbar = view.findViewById(R.id.adminToolbar);
        toolbar.setTitle("Admin Dashboard");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        usersCard.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.adminFragmentContainer, new AdminUsers())
                    .addToBackStack(null)
                    .commit();
        });

        reportsCard.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.adminFragmentContainer, new AdminReports())
                    .addToBackStack(null)
                    .commit();
        });
        alertsCard.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.adminFragmentContainer, new AdminAlerts())
                    .addToBackStack(null)
                    .commit();
        });

        animalsCard.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.adminFragmentContainer, new AdminReports())
                    .addToBackStack(null)
                    .commit();
        });

        btnAddUser.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.adminFragmentContainer, new AddUser())
                    .addToBackStack(null)
                    .commit();
        });

        btnViewReports.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.adminFragmentContainer, new AdminReports())
                    .addToBackStack(null)
                    .commit();
        });

        txtUsers.setText("Users: " + dbHelper.getUserCount());
        txtReports.setText("Reports: " + dbHelper.getReportCount());
        txtAlerts.setText("Alerts: " + dbHelper.getAlertCount());
        txtAnimals.setText("Animals: " + dbHelper.getAnimalCount());

        LinearLayout recentContainer = view.findViewById(R.id.recentReportsContainer);
        Cursor c = dbHelper.getAllReports();
        int count = 0;
        if (c.moveToFirst()) {
            do {
                String animal  = c.getString(1);
                String status  = c.getString(3);
                String date    = c.getString(4);
                TextView tv = new TextView(getContext());
                tv.setText("\u2022 " + animal + " — " + status + " (" + date + ")");
                tv.setPadding(0, 6, 0, 6);
                tv.setTextColor(Color.parseColor("#333333"));
                recentContainer.addView(tv);
                count++;
            } while (c.moveToNext() && count < 5);
        }
        c.close();
        if (count == 0) {
            TextView empty = new TextView(getContext());
            empty.setText("No reports yet");
            empty.setTextColor(Color.parseColor("#777777"));
            recentContainer.addView(empty);
        }

        dbHelper.close();
        return view;
    }

}