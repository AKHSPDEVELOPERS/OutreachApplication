package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.akdndhrc.outreach_app.R;

import java.util.List;

public class SelectedItemsAdapter extends BaseAdapter {

    private Context context;
    private List<String> selectedItems;

    public SelectedItemsAdapter(Context context, List<String> selectedItems) {
        this.context = context;
        this.selectedItems = selectedItems;
    }

    @Override
    public int getCount() {
        return selectedItems.size();
    }

    @Override
    public Object getItem(int position) {
        return selectedItems.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.custom_lv_whatproblem_layout, parent, false);
        }

        // Get the selected item (e.g., "External Ear (Ears)")
        String selectedItem = selectedItems.get(position);

        // Split the selected item into name and category (e.g., "External Ear" and "Ears")
        String[] parts = selectedItem.split(" \\(");
        String itemName = parts[0];
        String itemCategory = parts[1].replace(")", "");

        // Set the item name and category to the TextViews in the layout
        TextView tvProblemName = convertView.findViewById(R.id.tvProblemName);
        TextView tvSpName = convertView.findViewById(R.id.tvSpName);

       tvProblemName.setText(itemName);
        tvSpName.setText(itemCategory);

        return convertView;
    }
}
