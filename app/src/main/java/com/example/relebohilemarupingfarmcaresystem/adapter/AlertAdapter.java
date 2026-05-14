package com.example.relebohilemarupingfarmcaresystem.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.model.Alert;

import java.util.ArrayList;

public class AlertAdapter extends ArrayAdapter<Alert> {

    public AlertAdapter(Context context, ArrayList<Alert> alerts) {
        super(context, 0, alerts);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_alert, parent, false);
        }

        Alert alert = getItem(position);

        TextView title = convertView.findViewById(R.id.txtTitle);
        TextView message = convertView.findViewById(R.id.txtMessage);
        TextView date = convertView.findViewById(R.id.txtDate);
        TextView by = convertView.findViewById(R.id.txtBy);

        title.setText(alert.getTitle());
        message.setText(alert.getMessage());
        date.setText(alert.getDate());
        by.setText("By: " + alert.getCreatedBy());

        return convertView;
    }
}
