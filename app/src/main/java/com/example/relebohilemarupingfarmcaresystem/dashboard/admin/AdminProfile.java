package com.example.relebohilemarupingfarmcaresystem.dashboard.admin;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.example.relebohilemarupingfarmcaresystem.MainActivity;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

public class AdminProfile extends Fragment {

    public AdminProfile() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_profile, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.adminToolbar);
        toolbar.setTitle("Profile");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        SharedPreferences prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE);
        String name  = prefs.getString("name", "N/A");
        String email = prefs.getString("email", "N/A");
        String phone = prefs.getString("phone", "N/A");
        String role  = prefs.getString("role", "N/A");

        ((TextView) view.findViewById(R.id.txtName)).setText(name);
        ((TextView) view.findViewById(R.id.txtEmail)).setText(email);
        ((TextView) view.findViewById(R.id.txtPhone)).setText(phone);
        ((TextView) view.findViewById(R.id.txtRole)).setText(role);

        view.findViewById(R.id.btnViewProfile).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Profile Details")
                        .setMessage("Name: " + name + "\nEmail: " + email + "\nPhone: " + phone + "\nRole: " + role)
                        .setPositiveButton("Close", null)
                        .show());

        view.findViewById(R.id.btnChangePassword).setOnClickListener(v -> showChangePasswordDialog(email));

        view.findViewById(R.id.btnLogout).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Yes", (d, w) -> logout())
                        .setNegativeButton("No", null)
                        .show());

        return view;
    }

    private void showChangePasswordDialog(String email) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_change_password, null);
        EditText etNew     = dialogView.findViewById(R.id.etNewPassword);
        EditText etConfirm = dialogView.findViewById(R.id.etConfirmPassword);

        new AlertDialog.Builder(requireContext())
                .setTitle("Change Password")
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {
                    String newPass     = etNew.getText().toString().trim();
                    String confirmPass = etConfirm.getText().toString().trim();
                    if (newPass.isEmpty() || confirmPass.isEmpty()) {
                        Toast.makeText(getContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!newPass.equals(confirmPass)) {
                        Toast.makeText(getContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        DBHelper dbHelper = new DBHelper(getContext());
                        boolean ok = dbHelper.resetPassword(email, newPass);
                        dbHelper.close();
                        Toast.makeText(getContext(), ok ? "Password updated" : "Update failed",
                                Toast.LENGTH_SHORT).show();
                    } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
                        Toast.makeText(getContext(), "Error updating password", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
                .edit().clear().apply();
        Intent intent = new Intent(getActivity(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
