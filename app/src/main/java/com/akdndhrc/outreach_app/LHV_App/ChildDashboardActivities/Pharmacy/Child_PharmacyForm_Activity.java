package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Pharmacy;

import static com.akdndhrc.outreach_app.Utils.ls;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.akdndhrc.outreach_app.CustomClass.MedicineItem;
import com.akdndhrc.outreach_app.CustomClass.MedicineSelectionDialog;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Vaccination.Child_VaccinationRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Pharmacy.Mother_PharmacyForm_Activity;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;


public class Child_PharmacyForm_Activity extends Activity implements MedicineSelectionDialog.MedicineSelectionListener  {

    Context ctx = Child_PharmacyForm_Activity.this;


    Button btn_submit;

    EditText etTotalPrice, etSelectMedicine, etSelectDate;

    ImageView iv_home;

    String child_uid, TodayDate, login_useruid;

    ArrayList<String> arrayList_SelectedMedicine = new ArrayList<>();

    ArrayList<String> arrayList_PreviewMedicine = new ArrayList<>();
    ArrayList<String> arrayList_Rates = new ArrayList<>();

    ArrayAdapter<String> adapter;
    int amount = 0;

    String mData[][];
    String selectedItem, selectedUID;

    String medicine_name, medicine_rate, medicine_code;

    Lister ls;

    ProgressDialog progressdialog;

    private List<MedicineItem> medicineList;
    private ArrayList<MedicineItem> selectedMedicines = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_form);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_PharmacyForm_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");


        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;

        } catch (Exception e) {
            Log.d("000666", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_home = findViewById(R.id.iv_home);


        etSelectDate = findViewById(R.id.etSelectDate);
        etTotalPrice = findViewById(R.id.etMedicinePrice);
        etSelectMedicine = findViewById(R.id.etSelectMedicine);

        //Button
        btn_submit = findViewById(R.id.btn_submit);

        medicineList = new ArrayList<>();

        fetchDataFromDatabase();

        etSelectMedicine.setOnClickListener(view -> openMedicineSelectionDialog());

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });

        etSelectDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_AdministeredDate();
            }
        });

     /*   etSelectMedicine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            
                progressdialog = new ProgressDialog(Child_PharmacyForm_Activity.this);
                progressdialog.setMessage("Please Wait....");
                progressdialog.show();


                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Overr ide
                    public void run() {

                        DialogSelectMedicine();
                    }

                }, 1500);
            }
        });*/

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {


                if (etSelectDate.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Date", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                if (etSelectMedicine.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Medicine", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }



                try {

                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());
                    String added_on = String.valueOf(System.currentTimeMillis());


                    JSONObject jobj = new JSONObject();

                   /* StringBuilder medicineCode = new StringBuilder();
                    StringBuilder price = new StringBuilder();
                    StringBuilder expiryDate = new StringBuilder();
                    StringBuilder batchNumber = new StringBuilder();
                    StringBuilder unit = new StringBuilder();

                    for (String rate : arrayList_Rates) {
                        String[] rateDetails = rate.split("@");

                        // Append values to the corresponding StringBuilder if the index exists
                        if (rateDetails.length > 4) {
                            medicineCode.append(rateDetails[4]).append(", ");  // item_code
                        }
                        if (rateDetails.length > 1) {
                            price.append(rateDetails[1]).append(", ");  // price
                        }
                        if (rateDetails.length > 2) {
                            expiryDate.append(rateDetails[2]).append(", ");  // expiry
                        }
                        if (rateDetails.length > 3) {
                            batchNumber.append(rateDetails[3]).append(", ");  // batch number
                        }
                        if (rateDetails.length > 5) {
                            unit.append(rateDetails[5]).append(", ");  // unit
                        }
                    }

// Remove trailing comma and space from each StringBuilder if any
                    if (medicineCode.length() > 0) {
                        medicineCode.setLength(medicineCode.length() - 2);  // Remove the last ", "
                    }
                    if (price.length() > 0) {
                        price.setLength(price.length() - 2);  // Remove the last ", "
                    }
                    if (expiryDate.length() > 0) {
                        expiryDate.setLength(expiryDate.length() - 2);  // Remove the last ", "
                    }
                    if (batchNumber.length() > 0) {
                        batchNumber.setLength(batchNumber.length() - 2);  // Remove the last ", "
                    }
                    if (unit.length() > 0) {
                        unit.setLength(unit.length() - 2);  // Remove the last ", "
                    }*/

                    StringBuilder uid = new StringBuilder();
                    StringBuilder itemCode = new StringBuilder();
                    StringBuilder itemName = new StringBuilder();
                    StringBuilder price = new StringBuilder();
                    StringBuilder expiryDate = new StringBuilder();
                    StringBuilder batchNumber = new StringBuilder();
                    StringBuilder itemUnit = new StringBuilder();
                    StringBuilder quantity = new StringBuilder();

                    for (MedicineItem item : selectedMedicines) {

                        uid.append(item.getUid()).append(", ");  // item_code
                        itemCode.append(item.getItemCode()).append(", ");  // item_code
                        itemName.append(item.getItemName()).append(", ");  // item_code
                        price.append(item.getPrice()).append(", ");  // item_code
                        expiryDate.append(item.getExpiryDate()).append(", ");  // item_code
                        batchNumber.append(item.getBatchNumber()).append(", ");  // item_code
                        itemUnit.append(item.getItemUnit()).append(", ");  // item_code
                        quantity.append(item.getQuantity()).append(", ");  // item_code
                    }
                   /* Log.d("000123", "UID: " + uid);
                    Log.d("000123", "ItemCode: " + itemCode);
                    Log.d("000123", "ItemName: " + itemName);
                    Log.d("000123", "Price: " + price);
                    Log.d("000123", "ExpiryDate: " + expiryDate);
                    Log.d("000123", "BatchNumber: " + batchNumber);*/


                    try {
                        jobj.put("lat", "0.0");
                        jobj.put("lng", "0.0");
                        jobj.put("MedicineUID", uid.toString());
                        jobj.put("MedicineCode", itemCode.toString());  // Appended item_codes
                        jobj.put("MedicineName", itemName.toString());
                        jobj.put("MedicinePrice", price.toString());  // Appended prices
                        jobj.put("MedicineExpiryDate", expiryDate.toString());  // Appended expiry dates
                        jobj.put("MedicineBatchNumber", batchNumber.toString());  // Appended batch numbers
                        jobj.put("MedicineUnit", itemUnit.toString());  // Appended units
                        jobj.put("MedicineQuantity", quantity.toString());  // Appended getQuantity
                        jobj.put("NameWithQuantity", etSelectMedicine.getText().toString());
                        jobj.put("TotalPrice", etTotalPrice.getText().toString().split(" ")[1]);
                        jobj.put("SelectedDate", etSelectDate.getText().toString());
                        jobj.put("AddedOn", added_on);
                        jobj.put("Datetime", datetime);
                        jobj.put("AddedBy", login_useruid);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                   Log.d("Generated JSON", jobj.toString());


                    String ans1 = "insert into PHARMACY (member_uid, medicine_name, medicine_code, medicine_price,metadata, record_date, added_on,is_synced,added_by,is_disable)" +
                            "values" +
                            "(" +
                            "'" + child_uid + "'," +
                            "'" + itemName.toString() + "'," +
                            "'" + itemCode.toString() + "'," +
                            "'" + etTotalPrice.getText().toString().split(" ")[1] + "'," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + added_on + "'," +
                            "'0'," +
                            "'" + login_useruid + "'," +
                            "'0'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000666", "Query: " + ans1);
                     Log.d("000666", "Data: " + res.toString());


                    if (res.toString().equalsIgnoreCase("true")) {
                        final Snackbar snackbar = Snackbar.make(v, "Form added successfully", Snackbar.LENGTH_SHORT);
                        View mySbView = snackbar.getView();
                        mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                        mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                        TextView textView = mySbView.findViewById(com.google.android.material.R.id.snackbar_text);
                        textView.setTextColor(Color.WHITE);
                        textView.setTextSize(15);
                        textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_check_black_24dp, 0);
                        textView.setCompoundDrawablePadding(10);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            textView.setCompoundDrawableTintList(ctx.getResources().getColorStateList(R.color.green_color));
                        }
                        snackbar.setDuration(2000);
                        snackbar.show();

                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                finish();
                            }
                        }, 1200);
                    } else {
                        final Snackbar snackbar = Snackbar.make(v, "Something wrong", Snackbar.LENGTH_SHORT);
                        View mySbView = snackbar.getView();
                        mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                        mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                        TextView textView = mySbView.findViewById(com.google.android.material.R.id.snackbar_text);
                        textView.setTextColor(Color.WHITE);
                        textView.setTextSize(15);
                        textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_close_black_24dp, 0);
                        textView.setCompoundDrawablePadding(10);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            textView.setCompoundDrawableTintList(ctx.getResources().getColorStateList(R.color.hp_listview_textview_redcolor));
                        }
                        snackbar.setDuration(2000);
                        snackbar.show();
                    }

                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(ctx, Child_PharmacyRecordList_Activity.class);
                            intent.putExtra("u_id", child_uid);
                            startActivity(intent);

                        }
                    }, 1200);
                } catch (Exception e) {
                    //    pbProgress_card.setVisibility(View.GONE);
                    Log.d("000666", "Err: " + e.getMessage());
                    Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
                } finally {

                }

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
                selectedText.append(item.getItemName()).append(" (Qty: ").append(item.getQuantity()).append("),\n");
            }
            if (selectedText.length() > 2) {
                selectedText.setLength(selectedText.length() - 2); // Remove last comma
            }

            etSelectMedicine.setText(selectedText.toString());
        }, etTotalPrice);

        dialog.show();
    }


    private void fetchDataFromDatabase() {
        Lister ls = new Lister(this);
        ls.createAndOpenDB();

        String[][] mData_service = ls.executeReader(
                "SELECT item_name, uid, price, expiry_date , batch_number, item_code, item_unit FROM CSHOP_ITEM WHERE active = '1' ORDER BY item_name ASC"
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

            medicineList.add(new MedicineItem(uid, itemName, price, expiryDate, batchNumber, itemCode,itemUnit));
        }
    }

    @Override
    public void onMedicinesSelected(ArrayList<MedicineItem> selectedMedicines) {
        Toast.makeText(this, "Selected Medicines: " + selectedMedicines.size(), Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        ls = new Lister(ctx);
        ls.createAndOpenDB();
    }

    public void Dialog_AdministeredDate() {


        final Calendar c = Calendar.getInstance();
        int mYear = c.get(Calendar.YEAR);
        int mMonth = c.get(Calendar.MONTH);
        int mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(ctx, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {
                        String selected_month, selected_day, selected_year = "null";
                        if (monthOfYear <= 8) {

                             selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("000987", "IF Selected Month: " + selected_month);

                        } else {
                             selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("000987", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                             selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("000987", "IF Selected Day: " + selected_day);

                        } else {
                             selected_day = String.valueOf(dayOfMonth);
                            Log.d("000987", "ELSE Selected Day: " + selected_day);
                        }
                         selected_year = String.valueOf(year);
                        Log.d("000987", "Selected Year: " + selected_year);

                        etSelectDate.setText(selected_year + "-" + selected_month + "-" + selected_day);
                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }


    private void DialogSelectMedicine() {
        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.dialog_select_medicine, null);

        final AlertDialog alertD = new AlertDialog.Builder(this).create();
        alertD.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        alertD.setView(view);
        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();

        arrayList_SelectedMedicine.clear();
        amount = 0;

        ListView lv = view.findViewById(R.id.lv);
        lv.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        SearchView searchView = view.findViewById(R.id.searchView);
        TextView tvDone = view.findViewById(R.id.tvDone);
        TextView tvCancel = view.findViewById(R.id.tvCancel);

        HashSet<String> selectedUIDs = new HashSet<>(arrayList_PreviewMedicine);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_multiple_choice, arrayList_SelectedMedicine) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                CheckedTextView checkedTextView = (CheckedTextView) view;

                String itemName = getItem(position);
                String uid = getUIDFromItemName(itemName);

                checkedTextView.setChecked(selectedUIDs.contains(uid));
                return view;
            }
        };

        lv.setAdapter(adapter);

        try {
            final String[][] mData_service = ls.executeReader("SELECT item_name, uid, price FROM CSHOP_ITEM WHERE active = '1' ORDER BY item_name ASC");

            for (String[] medicine : mData_service) {
                arrayList_SelectedMedicine.add(medicine[0]);
            }

            adapter.notifyDataSetChanged();

            for (int i = 0; i < lv.getCount(); i++) {
                String itemName = (String) lv.getItemAtPosition(i);
                String uid = getUIDFromItemName(itemName);
                if (selectedUIDs.contains(uid)) {
                    lv.setItemChecked(i, true);
                }
            }
        } catch (Exception ex) {
            Log.d("000333", "Exception: " + ex.getMessage());
        }

        // Handle SearchView filtering
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText, count -> {
                    for (int i = 0; i < lv.getCount(); i++) {
                        String itemName = (String) lv.getItemAtPosition(i);
                        String uid = getUIDFromItemName(itemName);
                        lv.setItemChecked(i, selectedUIDs.contains(uid));
                    }
                });
                return true;
            }
        });

        // Handle item selection
        lv.setOnItemClickListener((parent, view1, position, id) -> {
            String selectedItem = (String) lv.getItemAtPosition(position);
            String selectedUID = getUIDFromItemName(selectedItem);
            String[] details = getDetailsFromUID(selectedUID);

            String price = details[0];
            String expiry = details[1];
            String batch = details[2];
            String code = details[3];
            String unit = details[4];

            if (selectedUIDs.contains(selectedUID)) {
                selectedUIDs.remove(selectedUID);
                arrayList_PreviewMedicine.remove(selectedUID);
                arrayList_Rates.remove(selectedUID + "@" + price + "@" + expiry + "@" + batch + "@" + code + "@" + unit);
            } else {
                selectedUIDs.add(selectedUID);
                arrayList_PreviewMedicine.add(selectedUID);
                arrayList_Rates.add(selectedUID + "@" + price + "@" + expiry + "@" + batch + "@" + code + "@" + unit);
            }

            Log.d("000696", "Selected Items: " + arrayList_PreviewMedicine);
            Log.d("000696", "Selected Rates: " + arrayList_Rates);
        });

        // Handle Done button click
        tvDone.setOnClickListener(v -> {
            StringBuilder selItems = new StringBuilder();
            amount = 0;

            for (String uid : selectedUIDs) {
                String name = getItemNameFromUID(uid);
                if (selItems.length() > 0) {
                    selItems.append("\n");
                }
                selItems.append("* ").append(name);
            }

            etSelectMedicine.setText(selItems.toString());

            for (String rate : arrayList_Rates) {
                String[] parts = rate.split("@");
                try {
                    double itemPrice = Double.parseDouble(parts[1]);
                    amount += itemPrice;
                } catch (NumberFormatException e) {
                    Log.d("000333", "Error parsing price: " + e.getMessage());
                }
            }

            etTotalPrice.setText(String.valueOf(amount));
            alertD.dismiss();
        });

        // Handle Cancel button click
        tvCancel.setOnClickListener(v -> alertD.dismiss());
    }

    // Helper method to get UID from item name
    private String getUIDFromItemName(String itemName) {
        String uid = "";
        try {
            // Query the database to get UID for the given item name
            String[][] mData = ls.executeReader("SELECT uid FROM CSHOP_ITEM WHERE item_name = '" + itemName + "' LIMIT 1");
            if (mData.length > 0) {
                uid = mData[0][0]; // Return the UID associated with the item name
            }
        } catch (Exception e) {
            Log.d("000333", "Error getting UID for item " + itemName + ": " + e.getMessage());
        }
        return uid;
    }

    // Helper method to get item name from UID
    private String getItemNameFromUID(String uid) {
        String name = "";
        try {
            // Query the database to get item name for the given UID
            String[][] mData = ls.executeReader("SELECT item_name FROM CSHOP_ITEM WHERE uid = '" + uid + "' LIMIT 1");
            if (mData.length > 0) {
                name = mData[0][0]; // Return the item name associated with the UID
            }
        } catch (Exception e) {
            Log.d("000333", "Error getting item name for UID " + uid + ": " + e.getMessage());
        }
        return name;
    }

    // Helper method to get the price from UID
    private String getPriceFromUID(String uid) {
        String price = "0";  // Default value if no price is found
        try {
            // Execute the query to get the price for the given UID
            String[][] mData = ls.executeReader("SELECT price FROM CSHOP_ITEM WHERE uid = '" + uid + "' LIMIT 1");

            // Check if data is available and assign price
            if (mData.length > 0 && mData[0][0] != null && !mData[0][0].isEmpty()) {
                price = mData[0][0];  // Set the price if found and not empty
            } else {
                // If price is empty or null, it remains as "0"
                Log.d("000333", "Price for UID " + uid + " is empty. Defaulting to 0.");
            }
        } catch (Exception e) {
            Log.d("000333", "Error getting price for UID " + uid + ": " + e.getMessage());
        }
        return price;
    }

    private String[] getDetailsFromUID(String uid) {
        String[] details = new String[5];  // Index 0: price, Index 1: expiry, Index 2: batch
        details[0] = "0";  // Default price
        details[1] = "N/A";  // Default expiry
        details[2] = "N/A";  // Default batch
        details[3] = "N/A";  // Default batch
        details[4] = "N/A";  // Default batch

        try {
            // Execute the query to get price, expiry, and batch for the given UID
            String[][] mData = ls.executeReader("SELECT price, expiry_date, batch_number, item_code, item_unit FROM CSHOP_ITEM WHERE uid = '" + uid + "' LIMIT 1");

            // Check if data is available and assign the values
            if (mData.length > 0) {
                details[0] = mData[0][0] != null && !mData[0][0].isEmpty() ? mData[0][0] : "0";  // Price
                details[1] = mData[0][1] != null && !mData[0][1].isEmpty() ? mData[0][1] : "N/A";  // Expiry
                details[2] = mData[0][2] != null && !mData[0][2].isEmpty() ? mData[0][2] : "N/A";  // Batch
            } else {
                Log.d("000333", "No data found for UID " + uid);
            }
        } catch (Exception e) {
            Log.d("000333", "Error getting details for UID " + uid + ": " + e.getMessage());
        }

        return details;
    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }
}
