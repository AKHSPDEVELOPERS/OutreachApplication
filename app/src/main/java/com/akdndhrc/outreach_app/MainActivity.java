package com.akdndhrc.outreach_app;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.akdndhrc.outreach_app.CustomClass.MedicineItem;
import com.akdndhrc.outreach_app.CustomClass.MedicineSelectionDialog;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity implements MedicineSelectionDialog.MedicineSelectionListener {
    private EditText edtSelectedMedicines, etTotalPrice;
    private List<MedicineItem> medicineList;
    private ArrayList<MedicineItem> selectedMedicines = new ArrayList<>();

    Button btnClick;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtSelectedMedicines = findViewById(R.id.edtSelectedMedicines);
        etTotalPrice = findViewById(R.id.etTotalPrice);
        btnClick = findViewById(R.id.btnClick);
        medicineList = new ArrayList<>();

        fetchDataFromDatabase();

        edtSelectedMedicines.setOnClickListener(view -> openMedicineSelectionDialog());

        btnClick.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                StringBuilder uid = new StringBuilder();
                StringBuilder itemCode = new StringBuilder();
                StringBuilder itemName = new StringBuilder();
                StringBuilder price = new StringBuilder();
                StringBuilder expiryDate = new StringBuilder();
                StringBuilder batchNumber = new StringBuilder();

                for (MedicineItem item : selectedMedicines) {
                    Log.d("000123", "UID: " + item.getUid());
                    Log.d("000123", "ItemCode: " + item.getItemCode());
                    Log.d("000123", "ItemName: " + item.getItemName());
                    Log.d("000123", "Price: " + item.getPrice());
                    Log.d("000123", "ExpiryDate: " + item.getExpiryDate());

                    uid.append(item.getUid()).append(", ");  // item_code
                    itemCode.append(item.getItemCode()).append(", ");  // item_code
                    itemName.append(item.getItemName()).append(", ");  // item_code
                    price.append(item.getPrice()).append(", ");  // item_code
                    expiryDate.append(item.getExpiryDate()).append(", ");  // item_code
                    batchNumber.append(item.getBatchNumber()).append(", ");  // item_code
                }
                Log.d("000123", "UID: " + uid);
                Log.d("000123", "ItemCode: " + itemCode);
                Log.d("000123", "ItemName: " + itemName);
                Log.d("000123", "Price: " + price);
                Log.d("000123", "ExpiryDate: " + expiryDate);
                Log.d("000123", "BatchNumber: " + batchNumber);
            }
        });

    }

    private void openMedicineSelectionDialog() {
        MedicineSelectionDialog dialog = new MedicineSelectionDialog(this, medicineList, selectedMedicines, selectedItems -> {
            selectedMedicines.clear();
            selectedMedicines.addAll(selectedItems);

            // Display selected medicines
            StringBuilder selectedText = new StringBuilder();
            for (MedicineItem item : selectedMedicines) {
                selectedText.append(item.getItemName()).append(" (Qty: ").append(item.getQuantity()).append("), ");
            }
            if (selectedText.length() > 2) {
                selectedText.setLength(selectedText.length() - 2); // Remove last comma
            }

            edtSelectedMedicines.setText(selectedText.toString());
        }, etTotalPrice);

        dialog.show();
    }


    private void fetchDataFromDatabase() {
        Lister ls = new Lister(this);
        ls.createAndOpenDB();

        String[][] mData_service = ls.executeReader(
                "SELECT item_name, uid, price, expiry_date , batch_number, item_code,item_unit FROM CSHOP_ITEM WHERE active = '1' ORDER BY item_name ASC"
        );

        for (String[] row : mData_service) {
            String itemName = row[0];
            String uid = row[1];
            double price = 0.0;
            String expiryDate = row[3];
            String batchNumber = row[4];
            String itemCode = row[5];
            String itemUnit = row[6];

            if (row[2] != null && !row[2].trim().isEmpty()) {
                try {
                    price = Double.parseDouble(row[2].trim());
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }

            if(batchNumber == null || batchNumber.isEmpty()) {
                batchNumber = "N/A";
            }

            if(expiryDate == null || expiryDate.isEmpty()) {
                expiryDate = "N/A";
            }

            medicineList.add(new MedicineItem(uid, itemName, price, expiryDate, batchNumber, itemCode, itemUnit));
        }
    }

    @Override
    public void onMedicinesSelected(ArrayList<MedicineItem> selectedMedicines) {
        Toast.makeText(this, "Selected Medicines: " + selectedMedicines.size(), Toast.LENGTH_SHORT).show();
    }
}
