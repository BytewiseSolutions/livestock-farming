package com.example.relebohilemarupingfarmcaresystem.dashboard.farmer;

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
import com.example.relebohilemarupingfarmcaresystem.adapter.ReportHistoryAdapter;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.ArrayList;
import java.util.List;

public class ReportHistory extends Fragment {

    public ReportHistory() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_report_history, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.farmerToolbar);
        toolbar.setTitle("Report History");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        RecyclerView recycler = view.findViewById(R.id.recyclerReports);
        TextView txtEmpty     = view.findViewById(R.id.txtEmpty);

        SharedPreferences prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        List<ReportHistoryAdapter.ReportItem> items = new ArrayList<>();

        DBHelper dbHelper = new DBHelper(getContext());
        Cursor cursor = dbHelper.getReportsByUser(userId);
        if (cursor.moveToFirst()) {
            do {
                items.add(new ReportHistoryAdapter.ReportItem(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        dbHelper.close();

        if (items.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recycler.setVisibility(View.VISIBLE);
            recycler.setLayoutManager(new LinearLayoutManager(getContext()));
            recycler.setAdapter(new ReportHistoryAdapter(items, item ->
                    requireActivity().getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.farmerFragmentContainer, FarmerReportDetail.newInstance(item.reportId))
                            .addToBackStack(null)
                            .commit()
            ));
        }

        return view;
    }
}