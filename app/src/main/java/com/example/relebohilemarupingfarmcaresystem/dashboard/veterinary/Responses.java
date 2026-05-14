package com.example.relebohilemarupingfarmcaresystem.dashboard.veterinary;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.ArrayList;
import java.util.List;

public class Responses extends Fragment {

    public Responses() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_responses, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.vetToolbar);
        toolbar.setTitle("My Responses");
        toolbar.setTitleTextColor(Color.WHITE);

        RecyclerView recycler = view.findViewById(R.id.recyclerResponses);
        TextView txtEmpty     = view.findViewById(R.id.txtEmpty);

        SharedPreferences prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE);
        int vetId = prefs.getInt("user_id", -1);

        List<ResponseItem> items = new ArrayList<>();
        DBHelper dbHelper = new DBHelper(getContext());
        Cursor c = dbHelper.getResponsesByVet(vetId);
        if (c.moveToFirst()) {
            do {
                items.add(new ResponseItem(
                        c.getString(1),  // animal name
                        c.getString(2),  // symptoms
                        c.getString(3),  // response text
                        c.getString(4),  // response date
                        c.getString(5),  // report status
                        c.getInt(6)      // report id
                ));
            } while (c.moveToNext());
        }
        c.close();
        dbHelper.close();

        if (items.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recycler.setVisibility(View.VISIBLE);
            recycler.setLayoutManager(new LinearLayoutManager(getContext()));
            recycler.setAdapter(new ResponseAdapter(items));
        }

        return view;
    }

    // --- Data model ---
    static class ResponseItem {
        String animalName, symptoms, responseText, responseDate, status;
        int reportId;
        ResponseItem(String animalName, String symptoms, String responseText,
                     String responseDate, String status, int reportId) {
            this.animalName   = animalName;
            this.symptoms     = symptoms;
            this.responseText = responseText;
            this.responseDate = responseDate;
            this.status       = status;
            this.reportId     = reportId;
        }
    }

    // --- Adapter ---
    static class ResponseAdapter extends RecyclerView.Adapter<ResponseAdapter.VH> {
        private final List<ResponseItem> items;
        ResponseAdapter(List<ResponseItem> items) { this.items = items; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_response, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            ResponseItem item = items.get(position);
            h.txtAnimal.setText(item.animalName);
            h.txtSymptoms.setText("Symptoms: " + item.symptoms);
            h.txtResponse.setText(item.responseText);
            h.txtDate.setText(item.responseDate);
            h.txtStatus.setText(item.status);
            h.txtStatus.getBackground().setTint(statusColor(item.status));
        }

        @Override
        public int getItemCount() { return items.size(); }

        private int statusColor(String status) {
            switch (status) {
                case "Under Investigation": return Color.parseColor("#1976D2");
                case "Advice Provided":     return Color.parseColor("#388E3C");
                case "Visit Scheduled":     return Color.parseColor("#7B1FA2");
                case "Case Resolved":       return Color.parseColor("#2E7D32");
                default:                    return Color.parseColor("#F57C00");
            }
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView txtAnimal, txtSymptoms, txtResponse, txtDate, txtStatus;
            VH(@NonNull View v) {
                super(v);
                txtAnimal   = v.findViewById(R.id.txtAnimalName);
                txtSymptoms = v.findViewById(R.id.txtSymptoms);
                txtResponse = v.findViewById(R.id.txtResponseText);
                txtDate     = v.findViewById(R.id.txtResponseDate);
                txtStatus   = v.findViewById(R.id.txtReportStatus);
            }
        }
    }
}