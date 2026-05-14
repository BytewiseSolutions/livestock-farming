package com.example.relebohilemarupingfarmcaresystem.dashboard.veterinary;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;

public class VetHome extends Fragment {

    public VetHome() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_vet_home, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.vetToolbar);
        toolbar.setTitle("Vet Dashboard");
        toolbar.setTitleTextColor(Color.WHITE);

        SharedPreferences prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE);
        String name = prefs.getString("name", "Vet");
        int vetId   = prefs.getInt("user_id", -1);

        TextView txtWelcome       = view.findViewById(R.id.txtWelcome);
        TextView txtPendingCount  = view.findViewById(R.id.txtPendingCount);
        TextView txtResponseCount = view.findViewById(R.id.txtResponseCount);
        LinearLayout recentContainer = view.findViewById(R.id.recentReportsContainer);

        txtWelcome.setText("Welcome, Dr. " + name + " 👋");

        DBHelper dbHelper = new DBHelper(getContext());
        txtPendingCount.setText(String.valueOf(
                dbHelper.getReportCountByStatus(-1, "Pending Review")
                + dbHelper.getReportCountByStatus(-1, "Under Investigation")));
        txtResponseCount.setText(String.valueOf(dbHelper.getResponseCountByVet(vetId)));

        // Load 5 most recent reports
        Cursor c = dbHelper.getAllReports();
        int count = 0;
        if (c.moveToFirst()) {
            do {
                int reportId     = c.getInt(0);
                String animal    = c.getString(1);
                String symptoms  = c.getString(2);
                String status    = c.getString(3);
                String date      = c.getString(4);
                recentContainer.addView(buildReportCard(inflater, recentContainer,
                        reportId, animal, symptoms, status, date));
                count++;
            } while (c.moveToNext() && count < 5);
        }
        c.close();

        if (count == 0) {
            TextView empty = new TextView(getContext());
            empty.setText("No reports yet");
            empty.setTextColor(Color.parseColor("#777777"));
            empty.setPadding(0, 8, 0, 8);
            recentContainer.addView(empty);
        }

        dbHelper.close();

        view.findViewById(R.id.btnViewPending).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.vetFragmentContainer, new VetReports())
                        .addToBackStack(null)
                        .commit());

        view.findViewById(R.id.btnViewResponses).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.vetFragmentContainer, new Responses())
                        .addToBackStack(null)
                        .commit());

        return view;
    }

    private View buildReportCard(LayoutInflater inflater, ViewGroup parent,
                                  int reportId, String animal, String symptoms,
                                  String status, String date) {
        View v = inflater.inflate(R.layout.item_report_history, parent, false);
        ((TextView) v.findViewById(R.id.txtAnimalName)).setText(animal);
        ((TextView) v.findViewById(R.id.txtSymptoms)).setText(symptoms);
        ((TextView) v.findViewById(R.id.txtDate)).setText(date);
        TextView txtStatus = v.findViewById(R.id.txtStatus);
        txtStatus.setText(status);
        txtStatus.getBackground().setTint(statusColor(status));
        v.setOnClickListener(click ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.vetFragmentContainer, VetReportDetails.newInstance(reportId))
                        .addToBackStack(null)
                        .commit());
        return v;
    }

    private int statusColor(String status) {
        switch (status) {
            case "Under Investigation": return Color.parseColor("#1976D2");
            case "Advice Provided":     return Color.parseColor("#388E3C");
            case "Visit Scheduled":     return Color.parseColor("#7B1FA2");
            case "Case Resolved":       return Color.parseColor("#2E7D32");
            default:                    return Color.parseColor("#F57C00");
        }
    }
}