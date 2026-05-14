package com.example.relebohilemarupingfarmcaresystem.adapter;

import android.content.res.ColorStateList;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.model.Report;

import java.util.ArrayList;

public class ReportAdapter extends ArrayAdapter<Report> {

    public ReportAdapter(Context context, ArrayList<Report> reports) {
        super(context, 0, reports);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_report, parent, false);
        }

        Report report = getItem(position);

        TextView animal = convertView.findViewById(R.id.txtAnimal);
        TextView symptoms = convertView.findViewById(R.id.txtSymptoms);
        TextView status = convertView.findViewById(R.id.txtStatus);
        TextView date = convertView.findViewById(R.id.txtDate);

        animal.setText(report.getAnimal());
        symptoms.setText(report.getSymptoms());
        status.setText(report.getStatus());
        date.setText(report.getDate());

        int color;
        switch (report.getStatus()) {
            case "Under Investigation": color = Color.parseColor("#1976D2"); break;
            case "Advice Provided":     color = Color.parseColor("#388E3C"); break;
            case "Visit Scheduled":     color = Color.parseColor("#7B1FA2"); break;
            case "Case Resolved":       color = Color.parseColor("#2E7D32"); break;
            default:                    color = Color.parseColor("#F57C00"); break;
        }
        status.setBackgroundTintList(ColorStateList.valueOf(color));

        return convertView;
    }
}
