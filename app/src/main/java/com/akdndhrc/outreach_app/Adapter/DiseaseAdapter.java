package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DiseaseAdapter extends ArrayAdapter<String[]> {

    private Context context;
    private String[][] data;
    private ArrayList<Map<String, String>> selectedItems;
    private SparseBooleanArray checkedItems;

    public DiseaseAdapter(Context context, String[][] data, ArrayList<Map<String, String>> selectedItems) {
        super(context, R.layout.list_item, data);
        this.context = context;
        this.data = data;
        this.selectedItems = selectedItems;
        this.checkedItems = new SparseBooleanArray();

        // Restore previously selected items
        for (int i = 0; i < data.length; i++) {
            for (Map<String, String> item : selectedItems) {
                if (item.get("name").equals(data[i][0])) {
                    checkedItems.put(i, true);
                }
            }
        }
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_item, parent, false);
        }

        TextView textView = convertView.findViewById(R.id.textView);
        CheckBox checkBox = convertView.findViewById(R.id.checkBox);

        textView.setText(data[position][0]);

        checkBox.setChecked(checkedItems.get(position, false));

        checkBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean isChecked = checkedItems.get(position, false);
                if (isChecked) {
                    checkedItems.put(position, false);
                    removeSelectedItem(position);
                } else {
                    checkedItems.put(position, true);
                    addSelectedItem(position);
                }
            }
        });

        return convertView;
    }

    private void addSelectedItem(int position) {
        Map<String, String> item = new HashMap<>();
        item.put("name", data[position][0]);
        item.put("type", data[position][1]);
        selectedItems.add(item);
    }

    private void removeSelectedItem(int position) {
        for (Map<String, String> item : selectedItems) {
            if (item.get("name").equals(data[position][0])) {
                selectedItems.remove(item);
                break;
            }
        }
    }

    public void filter(String query) {
        // Implement your search filter logic here
    }
}