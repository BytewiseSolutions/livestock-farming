package com.example.relebohilemarupingfarmcaresystem.dashboard.farmer;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;

public class FarmerHome extends Fragment {

    public FarmerHome() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_farmer_home, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.farmerToolbar);
        toolbar.setTitle("Farmer Dashboard");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        SharedPreferences prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE);
        String name = prefs.getString("name", "Farmer");
        int userId = prefs.getInt("user_id", -1);

        TextView txtWelcome = view.findViewById(R.id.txtWelcome);
        TextView txtAnimalCount = view.findViewById(R.id.txtAnimalCount);
        TextView txtReportCount = view.findViewById(R.id.txtReportCount);
        TextView txtAlertCount = view.findViewById(R.id.txtAlertCount);
        TextView txtRecentAlertTitle = view.findViewById(R.id.txtRecentAlertTitle);
        TextView txtRecentAlertMessage = view.findViewById(R.id.txtRecentAlertMessage);
        View btnReportDisease = view.findViewById(R.id.btn_report_disease);
        View btnReportHistory = view.findViewById(R.id.btn_report_history);

        txtWelcome.setText("Welcome, " + name + " 👋");

        DBHelper dbHelper = new DBHelper(getContext());
        txtAnimalCount.setText(String.valueOf(dbHelper.getAnimalCount()));
        txtAlertCount.setText(String.valueOf(dbHelper.getAlertCount()));

        View healthDot = view.findViewById(R.id.healthDot);
        TextView txtHealthStatus = view.findViewById(R.id.txtHealthStatus);
        int pendingCount = dbHelper.getReportCountByStatus(userId, "Pending Review");
        if (pendingCount == 0) {
            healthDot.setBackgroundColor(android.graphics.Color.parseColor("#2E7D32"));
            txtHealthStatus.setText("Normal Activity");
            txtHealthStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
        } else if (pendingCount <= 2) {
            healthDot.setBackgroundColor(android.graphics.Color.parseColor("#F57C00"));
            txtHealthStatus.setText("Active Cases (" + pendingCount + " pending)");
            txtHealthStatus.setTextColor(android.graphics.Color.parseColor("#F57C00"));
        } else {
            healthDot.setBackgroundColor(android.graphics.Color.parseColor("#D32F2F"));
            txtHealthStatus.setText("High Alert (" + pendingCount + " pending)");
            txtHealthStatus.setTextColor(android.graphics.Color.parseColor("#D32F2F"));
        }

        Cursor alertCursor = dbHelper.getAllAlerts();
        if (alertCursor.moveToFirst()) {
            txtRecentAlertTitle.setText(alertCursor.getString(1));
            txtRecentAlertMessage.setText(alertCursor.getString(2));
        } else {
            txtRecentAlertTitle.setText("No alerts");
            txtRecentAlertMessage.setText("");
        }
        alertCursor.close();

        int farmerReportCount = 0;
        Cursor reportCursor = dbHelper.getReportsByUser(userId);
        if (reportCursor.moveToFirst()) farmerReportCount = reportCursor.getCount();
        reportCursor.close();
        txtReportCount.setText(String.valueOf(farmerReportCount));

        dbHelper.close();

        btnReportDisease.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.farmerFragmentContainer, new ReportDisease())
                        .addToBackStack(null)
                        .commit()
        );

        btnReportHistory.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.farmerFragmentContainer, new ReportHistory())
                        .addToBackStack(null)
                        .commit()
        );

        return view;
    }
}