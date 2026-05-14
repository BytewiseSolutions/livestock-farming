package com.example.relebohilemarupingfarmcaresystem.dashboard.farmer;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.adapter.AlertAdapter;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.example.relebohilemarupingfarmcaresystem.model.Alert;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.ArrayList;

public class FarmerAlert extends Fragment {

    public FarmerAlert() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_farmer_alert, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.farmerToolbar);
        toolbar.setTitle("Disease Alerts");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        ListView alertList = view.findViewById(R.id.alertList);
        TextView txtEmpty  = view.findViewById(R.id.txtEmpty);

        ArrayList<Alert> alerts = new ArrayList<>();
        AlertAdapter adapter = new AlertAdapter(getContext(), alerts);
        alertList.setAdapter(adapter);

        DBHelper dbHelper = new DBHelper(getContext());
        Cursor cursor = dbHelper.getAllAlerts();
        if (cursor.moveToFirst()) {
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
        cursor.close();
        dbHelper.close();

        adapter.notifyDataSetChanged();

        if (alerts.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            alertList.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            alertList.setVisibility(View.VISIBLE);
        }

        return view;
    }
}