package com.example.relebohilemarupingfarmcaresystem.dashboard.veterinary;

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

public class VetReports extends Fragment {

    public VetReports() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_vet_reports, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.vetToolbar);
        toolbar.setTitle("All Reports");
        toolbar.setTitleTextColor(Color.WHITE);

        RecyclerView recycler = view.findViewById(R.id.recyclerPendingReports);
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
                            .replace(R.id.vetFragmentContainer, VetReportDetails.newInstance(item.reportId))
                            .addToBackStack(null)
                            .commit()
            ));
        }

        return view;
    }
}
