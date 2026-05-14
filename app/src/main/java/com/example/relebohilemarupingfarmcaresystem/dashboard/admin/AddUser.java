package com.example.relebohilemarupingfarmcaresystem.dashboard.admin;

import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.google.android.material.appbar.MaterialToolbar;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

public class AddUser extends Fragment {
    EditText etFirstName, etLastName, etEmail, etPhone, etPassword;
    Spinner spinnerRole;
    Button btnSave;
    boolean isEditMode = false;
    int userId = -1;
    DBHelper dbHelper;
    public AddUser() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_add_user, container, false);

        etFirstName = view.findViewById(R.id.etFirstName);
        etLastName = view.findViewById(R.id.etLastName);
        etEmail = view.findViewById(R.id.etEmail);
        etPhone = view.findViewById(R.id.etPhone);
        etPassword = view.findViewById(R.id.etPassword);
        spinnerRole = view.findViewById(R.id.spinnerRole);
        btnSave = view.findViewById(R.id.btnSave);

        MaterialToolbar toolbar = view.findViewById(R.id.adminToolbar);
        toolbar.setTitle("Add Users");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        dbHelper = new DBHelper(getContext());

        if (getArguments() != null) {

            isEditMode = true;

            userId = getArguments().getInt("id");
            etFirstName.setText(getArguments().getString("firstName"));
            etLastName.setText(getArguments().getString("lastName"));
            etEmail.setText(getArguments().getString("email"));
            etPhone.setText(getArguments().getString("phone"));

            String role = getArguments().getString("role");

            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerRole.getAdapter();
            int position = adapter.getPosition(role);
            spinnerRole.setSelection(position);

            btnSave.setText("Update User");

            etPassword.setVisibility(View.GONE);
        }

        btnSave.setOnClickListener(v -> saveUser());

        return view;
    }

    private void saveUser() {
        String first = etFirstName.getText().toString().trim();
        String last = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = isEditMode ? "" : etPassword.getText().toString().trim();
        String role = spinnerRole.getSelectedItem().toString();

        if (TextUtils.isEmpty(first) || TextUtils.isEmpty(email)) {
            Toast.makeText(getContext(), "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        DBHelper db = dbHelper;

        if (isEditMode) {
            db.updateUser(userId, first, last, email, phone, role);
            Toast.makeText(getContext(), "User updated", Toast.LENGTH_SHORT).show();
        } else {
            try {
                db.registerUser(first, last, email, phone, password, role);
                Toast.makeText(getContext(), "User added", Toast.LENGTH_SHORT).show();
            } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
                Toast.makeText(getContext(), "Error adding user", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        requireActivity().getSupportFragmentManager().popBackStack();
    }
}