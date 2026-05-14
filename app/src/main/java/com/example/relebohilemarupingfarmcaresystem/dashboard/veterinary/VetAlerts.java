package com.example.relebohilemarupingfarmcaresystem.dashboard.veterinary;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.adapter.AlertAdapter;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.example.relebohilemarupingfarmcaresystem.model.Alert;
import com.example.relebohilemarupingfarmcaresystem.util.NotificationHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class VetAlerts extends Fragment {

    DBHelper dbHelper;
    ArrayList<Alert> alerts;
    AlertAdapter adapter;
    TextView txtEmpty, txtActive, txtResolved;
    ListView listView;

    public VetAlerts() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_vet_alerts, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.vetToolbar);
        toolbar.setTitle("Disease Alerts");
        toolbar.setTitleTextColor(Color.WHITE);

        listView   = view.findViewById(R.id.recyclerAlerts);
        txtEmpty   = view.findViewById(R.id.txtEmpty);
        txtActive  = view.findViewById(R.id.txtActiveAlerts);
        txtResolved = view.findViewById(R.id.txtResolved);

        alerts  = new ArrayList<>();
        adapter = new AlertAdapter(getContext(), alerts);
        listView.setAdapter(adapter);

        dbHelper = new DBHelper(getContext());
        loadAlerts();

        FloatingActionButton fab = view.findViewById(R.id.fabAddAlert);
        fab.setOnClickListener(v -> showCreateAlertDialog());

        return view;
    }

    private void showCreateAlertDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_create_alert, null);
        EditText etTitle   = dialogView.findViewById(R.id.etAlertTitle);
        EditText etMessage = dialogView.findViewById(R.id.etAlertMessage);

        new AlertDialog.Builder(getContext())
                .setTitle("New Alert")
                .setView(dialogView)
                .setPositiveButton("Send", (dialog, which) -> {
                    String title   = etTitle.getText().toString().trim();
                    String message = etMessage.getText().toString().trim();
                    if (title.isEmpty() || message.isEmpty()) {
                        Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    SharedPreferences prefs = requireActivity()
                            .getSharedPreferences("session", Context.MODE_PRIVATE);
                    int vetId = prefs.getInt("user_id", -1);
                    dbHelper.insertAlert(title, message, vetId);
                    NotificationHelper.sendAlertNotification(requireContext(), title, message);
                    loadAlerts();
                    Toast.makeText(getContext(), "Alert sent", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadAlerts() {
        alerts.clear();
        Cursor cursor = dbHelper.getAllAlerts();
        if (cursor.moveToFirst()) {
            do {
                alerts.add(new Alert(
                        cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4) + " " + cursor.getString(5)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        txtActive.setText("Active\n" + alerts.size());
        txtResolved.setText("Resolved\n" + dbHelper.getReportCountByStatus(-1, "Case Resolved"));
        adapter.notifyDataSetChanged();
        txtEmpty.setVisibility(alerts.isEmpty() ? View.VISIBLE : View.GONE);
        listView.setVisibility(alerts.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}