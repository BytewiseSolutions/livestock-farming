package com.example.relebohilemarupingfarmcaresystem.dashboard.admin;

import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import java.io.File;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;

public class ReportDetails extends Fragment {

    public static ReportDetails newInstance(int reportId) {
        ReportDetails f = new ReportDetails();
        Bundle args = new Bundle();
        args.putInt("report_id", reportId);
        f.setArguments(args);
        return f;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_report_details, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.adminToolbar);
        toolbar.setTitle("Report Details");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        int reportId = getArguments() != null ? getArguments().getInt("report_id", -1) : -1;
        if (reportId == -1) return view;

        TextView     txtStatus         = view.findViewById(R.id.txtDetailStatus);
        TextView     txtAnimal         = view.findViewById(R.id.txtDetailAnimal);
        TextView     txtSymptoms       = view.findViewById(R.id.txtDetailSymptoms);
        TextView     txtDescription    = view.findViewById(R.id.txtDetailDescription);
        TextView     txtCount          = view.findViewById(R.id.txtDetailCount);
        TextView     txtDate           = view.findViewById(R.id.txtDetailDate);
        TextView     txtLocation       = view.findViewById(R.id.txtDetailLocation);
        CardView     cardPhoto         = view.findViewById(R.id.cardPhoto);
        ImageView    imgPhoto          = view.findViewById(R.id.imgReportPhoto);
        TextView     txtNoResponse     = view.findViewById(R.id.txtNoResponse);
        LinearLayout responseContainer = view.findViewById(R.id.responseContainer);
        Spinner      spinnerStatus     = view.findViewById(R.id.spinnerStatus);
        Button       btnUpdateStatus   = view.findViewById(R.id.btnUpdateStatus);

        String[] statuses = {"Pending Review", "Under Investigation",
                "Advice Provided", "Visit Scheduled", "Case Resolved"};
        spinnerStatus.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, statuses));

        DBHelper dbHelper = new DBHelper(getContext());

        try {
            Cursor c = dbHelper.getReportDetail(reportId);

            if (c != null && c.moveToFirst()) {
                String animal      = c.getString(1);
                String symptoms    = c.getString(2);
                String description = c.getString(3);
                int    count       = c.getInt(4);
                String date        = c.getString(5);
                String photoPath   = c.getString(6);
                String status      = c.getString(7);

                int villageIndex = c.getColumnIndex("village");
                int latIndex     = c.getColumnIndex("latitude");
                int lngIndex     = c.getColumnIndex("longitude");

                String village = villageIndex != -1 && !c.isNull(villageIndex)
                        ? c.getString(villageIndex) : null;

                double lat = latIndex != -1 && !c.isNull(latIndex)
                        ? c.getDouble(latIndex) : 0;

                double lng = lngIndex != -1 && !c.isNull(lngIndex)
                        ? c.getDouble(lngIndex) : 0;

                txtAnimal.setText("Animal: " + animal);
                txtSymptoms.setText("Symptoms: " + symptoms);
                txtDescription.setText("Description: " + (description != null ? description : "N/A"));
                txtCount.setText("Animals Affected: " + count);
                txtDate.setText("Date Observed: " + date);

                String locationText;
                if (village != null && !village.isEmpty()) {
                    locationText = village + String.format(" (%.5f, %.5f)", lat, lng);
                } else if (lat != 0 || lng != 0) {
                    locationText = String.format("%.5f° %s, %.5f° %s",
                            Math.abs(lat), lat < 0 ? "S" : "N",
                            Math.abs(lng), lng < 0 ? "W" : "E");
                } else {
                    locationText = "Not recorded";
                }

                txtLocation.setText("Location: " + locationText);
                txtStatus.setText(status);
                txtStatus.setBackgroundTintList(ColorStateList.valueOf(statusColor(status)));

                // Pre-select current status in spinner
                for (int i = 0; i < statuses.length; i++) {
                    if (statuses[i].equals(status)) {
                        spinnerStatus.setSelection(i);
                        break;
                    }
                }

                if (photoPath != null && !photoPath.isEmpty()) {
                    cardPhoto.setVisibility(View.VISIBLE);
                    imgPhoto.setImageURI(Uri.fromFile(new File(photoPath)));
                }
            }

            if (c != null) c.close();

            Cursor r = dbHelper.getResponsesForReport(reportId);

            if (r != null && r.moveToFirst()) {
                txtNoResponse.setVisibility(View.GONE);
                responseContainer.setVisibility(View.VISIBLE);

                do {
                    String responseText = r.getString(0);
                    String responseDate = r.getString(1);
                    String vetName      = r.getString(2) + " " + r.getString(3);

                    View v = inflater.inflate(R.layout.item_vet_response, responseContainer, false);
                    ((TextView) v.findViewById(R.id.txtVetName)).setText("Dr. " + vetName);
                    ((TextView) v.findViewById(R.id.txtResponseText)).setText(responseText);
                    ((TextView) v.findViewById(R.id.txtResponseDate)).setText(responseDate);

                    responseContainer.addView(v);

                } while (r.moveToNext());
            }

            if (r != null) r.close();

            btnUpdateStatus.setOnClickListener(v -> {
                String selected = statuses[spinnerStatus.getSelectedItemPosition()];
                dbHelper.updateReportStatus(reportId, selected);
                txtStatus.setText(selected);
                txtStatus.setBackgroundTintList(ColorStateList.valueOf(statusColor(selected)));
                Toast.makeText(getContext(), "Status updated", Toast.LENGTH_SHORT).show();
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            dbHelper.close();
        }

        return view;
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
