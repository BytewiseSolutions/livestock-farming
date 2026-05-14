package com.example.relebohilemarupingfarmcaresystem.dashboard.admin;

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
import androidx.fragment.app.Fragment;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.adapter.AlertAdapter;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.example.relebohilemarupingfarmcaresystem.model.Alert;
import com.example.relebohilemarupingfarmcaresystem.util.NotificationHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class AdminAlerts extends Fragment {

    ListView alertList;
    DBHelper dbHelper;
    ArrayList<Alert> alerts;
    AlertAdapter adapter;
    TextView txtEmpty;

    public AdminAlerts() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_alerts, container, false);

        alertList = view.findViewById(R.id.alertList);
        txtEmpty  = view.findViewById(R.id.txtEmpty);

        MaterialToolbar toolbar = view.findViewById(R.id.adminToolbar);
        toolbar.setTitle("Alerts");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        dbHelper = new DBHelper(getContext());
        alerts   = new ArrayList<>();
        adapter  = new AlertAdapter(getContext(), alerts);
        alertList.setAdapter(adapter);
        loadAlerts();

        alertList.setOnItemLongClickListener((parent, v, position, id) -> {
            Alert alert = alerts.get(position);
            new AlertDialog.Builder(getContext())
                    .setTitle("Delete Alert")
                    .setMessage("Delete \"" + alert.getTitle() + "\"?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        dbHelper.deleteAlert(alert.getId());
                        loadAlerts();
                        Toast.makeText(getContext(), "Alert deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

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
                    int adminId = prefs.getInt("user_id", -1);
                    dbHelper.insertAlert(title, message, adminId);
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
        if (cursor != null && cursor.moveToFirst()) {
            do {
                alerts.add(new Alert(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4) + " " + cursor.getString(5)
                ));
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        adapter.notifyDataSetChanged();
        txtEmpty.setVisibility(alerts.isEmpty() ? View.VISIBLE : View.GONE);
        alertList.setVisibility(alerts.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}