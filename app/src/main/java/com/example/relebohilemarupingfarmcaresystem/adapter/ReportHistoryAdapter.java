package com.example.relebohilemarupingfarmcaresystem.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.relebohilemarupingfarmcaresystem.R;
import java.util.List;

public class ReportHistoryAdapter extends RecyclerView.Adapter<ReportHistoryAdapter.ViewHolder> {

    public static class ReportItem {
        public final int reportId;
        public final String animalName, symptoms, status, date;

        public ReportItem(int reportId, String animalName, String symptoms, String status, String date) {
            this.reportId   = reportId;
            this.animalName = animalName;
            this.symptoms   = symptoms;
            this.status     = status;
            this.date       = date;
        }
    }

    private final List<ReportItem> items;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ReportItem item);
    }

    public ReportHistoryAdapter(List<ReportItem> items, OnItemClickListener listener) {
        this.items    = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReportItem item = items.get(position);
        holder.txtAnimalName.setText(item.animalName);
        holder.txtSymptoms.setText(item.symptoms);
        holder.txtDate.setText(item.date);
        holder.txtStatus.setText(item.status);
        holder.txtStatus.setBackgroundTintList(ColorStateList.valueOf(statusColor(item.status)));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    private int statusColor(String status) {
        switch (status) {
            case "Under Investigation": return Color.parseColor("#1976D2");
            case "Advice Provided":     return Color.parseColor("#388E3C");
            case "Visit Scheduled":     return Color.parseColor("#7B1FA2");
            case "Case Resolved":       return Color.parseColor("#2E7D32");
            default:                    return Color.parseColor("#F57C00"); // Pending Review
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtAnimalName, txtSymptoms, txtStatus, txtDate;

        ViewHolder(View view) {
            super(view);
            txtAnimalName = view.findViewById(R.id.txtAnimalName);
            txtSymptoms   = view.findViewById(R.id.txtSymptoms);
            txtStatus     = view.findViewById(R.id.txtStatus);
            txtDate       = view.findViewById(R.id.txtDate);
        }
    }
}
