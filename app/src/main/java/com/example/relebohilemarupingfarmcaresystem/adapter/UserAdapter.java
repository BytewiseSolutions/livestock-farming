package com.example.relebohilemarupingfarmcaresystem.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.model.User;

import java.util.ArrayList;

public class UserAdapter extends ArrayAdapter<User> {
    public interface OnUserActionListener {
        void onDelete(User user);
        void onEdit(User user);
    }
    private OnUserActionListener listener;
    public UserAdapter(Context context, ArrayList<User> users, OnUserActionListener listener) {
        super(context, 0, users);
        this.listener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_user, parent, false);
        }

        User user = getItem(position);

        TextView name = convertView.findViewById(R.id.txtName);
        TextView role = convertView.findViewById(R.id.txtRole);
        TextView phone = convertView.findViewById(R.id.txtPhone);

        ImageView btnEdit = convertView.findViewById(R.id.btnEdit);
        ImageView btnDelete = convertView.findViewById(R.id.btnDelete);

        name.setText(user.getFullName());
        role.setText(user.getRole());
        phone.setText(user.getPhone());

        btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(user);
            }
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("Delete User")
                    .setMessage("Delete " + user.getFullName() + "?")
                    .setPositiveButton("Yes", (d, w) -> {
                        if (listener != null) {
                            listener.onDelete(user);
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        return convertView;
    }
}
