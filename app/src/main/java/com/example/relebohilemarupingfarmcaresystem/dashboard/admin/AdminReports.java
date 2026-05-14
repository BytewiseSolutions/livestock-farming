package com.example.relebohilemarupingfarmcaresystem.dashboard.admin;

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
import com.example.relebohilemarupingfarmcaresystem.adapter.ReportHistoryAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.ArrayList;
import java.util.List;

public class AdminReports extends Fragment {

    public AdminReports() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_reports, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.adminToolbar);
        toolbar.setTitle("Reports");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        RecyclerView recycler = view.findViewById(R.id.recyclerReports);
        TextView txtEmpty     = view.findViewById(R.id.txtEmpty);

        List<ReportHistoryAdapter.ReportItem> items = new ArrayList<>();

        DBHelper dbHelper = new DBHelper(getContext());
        Cursor cursor = dbHelper.getAllReports();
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
                            .replace(R.id.adminFragmentContainer, ReportDetails.newInstance(item.reportId))
                            .addToBackStack(null)
                            .commit()
            ));
        }

        return view;
    }
}
