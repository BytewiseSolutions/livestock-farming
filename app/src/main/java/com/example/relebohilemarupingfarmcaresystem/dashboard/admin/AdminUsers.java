package com.example.relebohilemarupingfarmcaresystem.dashboard.admin;

import android.app.AlertDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.adapter.UserAdapter;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.example.relebohilemarupingfarmcaresystem.model.User;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class AdminUsers extends Fragment implements UserAdapter.OnUserActionListener {

    ListView userList;
    DBHelper dbHelper;
    ArrayList<User> users;
    UserAdapter adapter;

    public AdminUsers() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_admin_users, container, false);

        userList = view.findViewById(R.id.userList);
        FloatingActionButton btnAddUser = view.findViewById(R.id.btnAddUser);

        MaterialToolbar toolbar = view.findViewById(R.id.adminToolbar);
        toolbar.setTitle("Manage Users");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        dbHelper = new DBHelper(getContext());
        users = new ArrayList<>();
        adapter = new UserAdapter(getContext(), users, this);
        userList.setAdapter(adapter);
        loadUsers();

        btnAddUser.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.adminFragmentContainer, new AddUser())
                    .addToBackStack(null)
                    .commit();
        });

        userList.setOnItemLongClickListener((parent, itemView, position, id) -> {

            User selectedUser = users.get(position);

            new AlertDialog.Builder(getContext())
                    .setTitle("Delete User")
                    .setMessage("Delete " + selectedUser.getFullName() + "?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        dbHelper.deleteUser(selectedUser.getId());
                        loadUsers();
                    })
                    .setNegativeButton("No", null)
                    .show();

            return true;
        });

        return view;
    }

    private void loadUsers() {

        users.clear();

        Cursor cursor = dbHelper.getAllUsers();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("user_id"));
                String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));

                String firstName = cursor.getString(cursor.getColumnIndexOrThrow("first_name"));
                String lastName = cursor.getString(cursor.getColumnIndexOrThrow("last_name"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));

                users.add(new User(id, firstName, lastName, role, phone, email));

            } while (cursor.moveToNext());
        }

        cursor.close();

        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDelete(User user) {
        dbHelper.deleteUser(user.getId());
        loadUsers();
    }

    @Override
    public void onEdit(User user) {

        AddUser fragment = new AddUser();

        Bundle bundle = new Bundle();
        bundle.putInt("id", user.getId());
        bundle.putString("firstName", user.getFirstName());
        bundle.putString("lastName", user.getLastName());
        bundle.putString("email", user.getEmail());
        bundle.putString("phone", user.getPhone());
        bundle.putString("role", user.getRole());

        fragment.setArguments(bundle);

        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.adminFragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }
}