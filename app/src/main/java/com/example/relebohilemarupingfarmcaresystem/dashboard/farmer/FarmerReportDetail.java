package com.example.relebohilemarupingfarmcaresystem.dashboard.farmer;

import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;

public class FarmerReportDetail extends Fragment {

    public static FarmerReportDetail newInstance(int reportId) {
        FarmerReportDetail fragment = new FarmerReportDetail();
        Bundle args = new Bundle();
        args.putInt("report_id", reportId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_farmer_report_detail, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.farmerToolbar);
        toolbar.setTitle("Report Details");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        int reportId = getArguments() != null ? getArguments().getInt("report_id", -1) : -1;
        if (reportId == -1) return view;

        TextView txtStatus      = view.findViewById(R.id.txtDetailStatus);
        TextView txtAnimal      = view.findViewById(R.id.txtDetailAnimal);
        TextView txtSymptoms    = view.findViewById(R.id.txtDetailSymptoms);
        TextView txtDescription = view.findViewById(R.id.txtDetailDescription);
        TextView txtCount       = view.findViewById(R.id.txtDetailCount);
        TextView txtDate        = view.findViewById(R.id.txtDetailDate);
        TextView txtLocation    = view.findViewById(R.id.txtDetailLocation);
        CardView cardPhoto      = view.findViewById(R.id.cardPhoto);
        ImageView imgPhoto      = view.findViewById(R.id.imgReportPhoto);
        TextView txtNoResponse  = view.findViewById(R.id.txtNoResponse);
        LinearLayout responseContainer = view.findViewById(R.id.responseContainer);

        DBHelper dbHelper = new DBHelper(getContext());

        // Load report details
        Cursor c = dbHelper.getReportDetail(reportId);
        if (c.moveToFirst()) {
            String animal      = c.getString(1);
            String symptoms    = c.getString(2);
            String description = c.getString(3);
            int count          = c.getInt(4);
            String date        = c.getString(5);
            String photoPath   = c.getString(6);
            String status      = c.getString(7);
            String village     = c.getString(9);
            double lat         = c.getDouble(10);
            double lng         = c.getDouble(11);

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

            if (photoPath != null && !photoPath.isEmpty()) {
                cardPhoto.setVisibility(View.VISIBLE);
                imgPhoto.setImageURI(Uri.parse(photoPath));
            }
        }
        c.close();

        // Load vet responses
        Cursor r = dbHelper.getResponsesForReport(reportId);
        if (r.moveToFirst()) {
            txtNoResponse.setVisibility(View.GONE);
            responseContainer.setVisibility(View.VISIBLE);
            do {
                String responseText = r.getString(0);
                String responseDate = r.getString(1);
                String vetName      = r.getString(2) + " " + r.getString(3);
                responseContainer.addView(buildResponseView(inflater, responseContainer, vetName, responseText, responseDate));
            } while (r.moveToNext());
        }
        r.close();
        dbHelper.close();

        return view;
    }

    private View buildResponseView(LayoutInflater inflater, ViewGroup parent,
                                   String vetName, String responseText, String date) {
        View v = inflater.inflate(R.layout.item_vet_response, parent, false);
        ((TextView) v.findViewById(R.id.txtVetName)).setText("Dr. " + vetName);
        ((TextView) v.findViewById(R.id.txtResponseText)).setText(responseText);
        ((TextView) v.findViewById(R.id.txtResponseDate)).setText(date);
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
