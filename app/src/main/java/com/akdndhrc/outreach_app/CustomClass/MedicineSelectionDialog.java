package com.akdndhrc.outreach_app.CustomClass;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SearchView;

import com.akdndhrc.outreach_app.Adapter.MedicineAdapter;
import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;
import java.util.List;

public class MedicineSelectionDialog extends Dialog {
    private Context context;
    private List<MedicineItem> medicineList;
    private ArrayList<MedicineItem> selectedMedicines;
    private MedicineSelectionListener listener;
    private MedicineAdapter adapter;

    private EditText etTotalPrice;

    public MedicineSelectionDialog(
            Context context,
            List<MedicineItem> medicineList,
            ArrayList<MedicineItem> selectedMedicines,
            MedicineSelectionListener listener,
            EditText etTotalPrice
    ) {
        super(context);
        this.context = context;
        this.medicineList = medicineList;
        this.selectedMedicines = new ArrayList<>(selectedMedicines);
        this.listener = listener;
        this.etTotalPrice = etTotalPrice;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_medicine_selection);

        // Make the dialog fullscreen
        if (getWindow() != null) {
            getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT)); // Optional: Transparent background
        }

        ListView listView = findViewById(R.id.listView);
        Button btnDone = findViewById(R.id.btnDone);
        Button btnCancel = findViewById(R.id.btnCancel);
        SearchView searchView = findViewById(R.id.searchView);

        adapter = new MedicineAdapter(context, medicineList, this::calculateTotalPrice);
        listView.setAdapter(adapter);

        // Restore previous selections
        for (int i = 0; i < medicineList.size(); i++) {
            for (MedicineItem selected : selectedMedicines) {
                if (medicineList.get(i).getUid().equals(selected.getUid())) {
                    medicineList.get(i).setQuantity(selected.getQuantity());
                }
            }
        }
        adapter.notifyDataSetChanged();
       // calculateTotalPrice(); // Calculate total price initially

        btnDone.setOnClickListener(view -> {
            ArrayList<MedicineItem> selectedItems = new ArrayList<>(adapter.getSelectedItems());
            listener.onMedicinesSelected(selectedItems);

            // Calculate total price when Done is clicked
            double total = 0;
            for (MedicineItem item : selectedItems) {
                total += item.getQuantity() * item.getPrice();
            }

            // Update the Total Price EditText
            etTotalPrice.setText(String.format("Rs %.2f", total));

            dismiss();
        });


        btnCancel.setOnClickListener(view -> dismiss());

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return true;
            }
        });

    }

    private void calculateTotalPrice() {
        double total = 0;
        for (MedicineItem item : adapter.getSelectedItems()) {
            total += item.getQuantity() * item.getPrice();
        }
        Log.d("000123", "Total Price: " + total);
        etTotalPrice.setText(String.format("Rs %.2f", total));
    }

    public interface MedicineSelectionListener {
        void onMedicinesSelected(ArrayList<MedicineItem> selectedMedicines);
    }
}
