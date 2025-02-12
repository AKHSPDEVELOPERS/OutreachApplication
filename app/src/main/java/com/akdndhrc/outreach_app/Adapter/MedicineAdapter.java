package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import com.akdndhrc.outreach_app.CustomClass.MedicineItem;
import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;
import java.util.List;

public class MedicineAdapter extends BaseAdapter implements Filterable {
    private Context context;
    private List<MedicineItem> originalList;
    private List<MedicineItem> filteredList;
    private MedicineFilter filter;

    private final Runnable onQuantityChangedCallback;

    public MedicineAdapter(Context context, List<MedicineItem> medicineList, Runnable onQuantityChangedCallback) {
        this.context = context;
        this.originalList = new ArrayList<>(medicineList);
        this.filteredList = medicineList;
        this.onQuantityChangedCallback = onQuantityChangedCallback;
    }

    @Override
    public int getCount() {
        return filteredList.size();
    }

    @Override
    public Object getItem(int position) {
        return filteredList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_item_medicine, parent, false);
        }

        TextView txtMedicineName = convertView.findViewById(R.id.txtMedicineName);
        TextView txtPrice = convertView.findViewById(R.id.txtMedicinePrice);
        TextView txtExpiryDate = convertView.findViewById(R.id.txtExpiryDate);
        Button btnIncrease = convertView.findViewById(R.id.btnIncrease);
        Button btnDecrease = convertView.findViewById(R.id.btnDecrease);
        TextView txtQuantity = convertView.findViewById(R.id.txtQuantity);
        TextView txtBatchNumber = convertView.findViewById(R.id.txtBatchNumber);

        MedicineItem item = filteredList.get(position);

        txtMedicineName.setText(item.getItemName());
        txtPrice.setText(String.format("Price: %.2f", item.getPrice()));
        txtQuantity.setText(String.valueOf(item.getQuantity()));
        txtExpiryDate.setText("Expiry: " + item.getExpiryDate());
        txtBatchNumber.setText("Batch #: " + item.getBatchNumber());

        btnIncrease.setOnClickListener(v -> {
            item.setQuantity(item.getQuantity() + 1);
            txtQuantity.setText(String.valueOf(item.getQuantity()));
            onQuantityChangedCallback.run();  // Update total price
        });

        btnDecrease.setOnClickListener(v -> {
            if (item.getQuantity() > 0) {
                item.setQuantity(item.getQuantity() - 1);
                txtQuantity.setText(String.valueOf(item.getQuantity()));
                onQuantityChangedCallback.run();  // Update total price
            }
        });

        return convertView;
    }

    @Override
    public Filter getFilter() {
        if (filter == null) {
            filter = new MedicineFilter();
        }
        return filter;
    }

    private class MedicineFilter extends Filter {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            if (constraint == null || constraint.length() == 0) {
                results.values = originalList;
                results.count = originalList.size();
            } else {
                List<MedicineItem> filtered = new ArrayList<>();
                for (MedicineItem item : originalList) {
                    if (item.getItemName().toLowerCase().contains(constraint.toString().toLowerCase())) {
                        filtered.add(item);
                    }
                }
                results.values = filtered;
                results.count = filtered.size();
            }
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredList = (List<MedicineItem>) results.values;
            notifyDataSetChanged();
        }
    }

    public List<MedicineItem> getSelectedItems() {
        List<MedicineItem> selectedItems = new ArrayList<>();
        for (MedicineItem item : filteredList) {
            if (item.getQuantity() > 0) {
                selectedItems.add(item);
            }
        }
        return selectedItems;
    }
}
