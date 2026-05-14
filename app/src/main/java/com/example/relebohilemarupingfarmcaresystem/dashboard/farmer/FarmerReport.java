package com.example.relebohilemarupingfarmcaresystem.dashboard.farmer;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;

public class FarmerReport extends Fragment {

    public FarmerReport() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_farmer_report, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.farmerToolbar);
        toolbar.setTitle("Report");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        SharedPreferences prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        TextView txtPending  = view.findViewById(R.id.txtPendingCount);
        TextView txtApproved = view.findViewById(R.id.txtApprovedCount);
        TextView txtRejected = view.findViewById(R.id.txtRejectedCount);

        DBHelper dbHelper = new DBHelper(getContext());
        txtPending.setText("Pending Review: "    + dbHelper.getReportCountByStatus(userId, "Pending Review"));
        txtApproved.setText("Advice Provided: "   + dbHelper.getReportCountByStatus(userId, "Advice Provided"));
        txtRejected.setText("Case Resolved: "     + dbHelper.getReportCountByStatus(userId, "Case Resolved"));
        dbHelper.close();

        view.findViewById(R.id.card_new_report).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.farmerFragmentContainer, new ReportDisease())
                        .addToBackStack(null)
                        .commit()
        );

        view.findViewById(R.id.card_view_history).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.farmerFragmentContainer, new ReportHistory())
                        .addToBackStack(null)
                        .commit()
        );

        return view;
    }
}