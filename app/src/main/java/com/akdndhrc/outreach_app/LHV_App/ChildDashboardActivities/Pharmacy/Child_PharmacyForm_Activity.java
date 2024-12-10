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
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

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


public class Child_PharmacyForm_Activity extends Activity {

    Context ctx = Child_PharmacyForm_Activity.this;


    Button btn_submit;

    EditText etMedicinePrice, etSelectMedicine, etSelectDate;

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
        etMedicinePrice = findViewById(R.id.etMedicinePrice);
        etSelectMedicine = findViewById(R.id.etSelectMedicine);

        //Button
        btn_submit = findViewById(R.id.btn_submit);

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

        etSelectMedicine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                progressdialog = new ProgressDialog(Child_PharmacyForm_Activity.this);
                progressdialog.setMessage("Please Wait....");
                progressdialog.show();


                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        DialogSelectMedicine();
                    }

                }, 1500);
            }
        });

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

                    StringBuilder medicineCode = new StringBuilder();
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
                    }
                    try {
                        jobj.put("lat", "0.0");
                        jobj.put("lng", "0.0");
                        jobj.put("MedicineUID", arrayList_PreviewMedicine.toString());
                        jobj.put("MedicineName", etSelectMedicine.getText().toString());
                        jobj.put("MedicineCode", medicineCode.toString());  // Appended item_codes
                        jobj.put("MedicinePrice", price.toString());  // Appended prices
                        jobj.put("MedicineBatchNumber", batchNumber.toString());  // Appended batch numbers
                        jobj.put("MedicineExpiryDate", expiryDate.toString());  // Appended expiry dates
                        jobj.put("MedicineUnit", unit.toString());  // Appended units
                        jobj.put("TotalPrice", etMedicinePrice.getText().toString());
                        jobj.put("SelectedDate", etSelectDate.getText().toString());
                        jobj.put("AddedOn", added_on);
                        jobj.put("Datetime", datetime);
                        jobj.put("AddedBy", login_useruid);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                   /// Log.d("Generated JSON", jobj.toString());


                    String ans1 = "insert into PHARMACY (member_uid, member_uid, medicine_name, medicine_code, medicine_price,metadata, record_date, added_on,is_synced,added_by,is_disable)" +
                            "values" +
                            "(" +
                            "'" + child_uid + "'," +
                            "'" + arrayList_PreviewMedicine.toString() + "'," +
                            "'" + etSelectMedicine.getText().toString() + "'," +
                            "'" + arrayList_Rates.toString().split("@")[1] + "'," +
                            "'" + etMedicinePrice.getText().toString() + "'," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + added_on + "'," +
                            "'0'," +
                            "'" + login_useruid + "'," +
                            "'0'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000666", "Query: " + ans1);
                     //Log.d("000666", "Data: " + res.toString());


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

        arrayList_SelectedMedicine.clear();  // Clear previous selections
        amount = 0;

        // ListView Setup
        ListView lv = (ListView) view.findViewById(R.id.lv);
        lv.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        // TextViews for Done/Cancel buttons
        final TextView tvDone = (TextView) view.findViewById(R.id.tvDone);
        final TextView tvCancel = (TextView) view.findViewById(R.id.tvCancel);
        TextView tvRecord = (TextView) view.findViewById(R.id.tvRecord);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_multiple_choice, arrayList_SelectedMedicine);
        lv.setAdapter(adapter);

        try {
            // Query to get medicine names, UID, and price
            final String[][] mData_service = ls.executeReader("SELECT item_name, MIN(uid) AS uid, MIN(price) AS price FROM CSHOP_ITEM WHERE active = '1' GROUP BY item_name ORDER BY item_name ASC");

            // Populate the ListView with item names only
            for (int i = 0; i < mData_service.length; i++) {
                arrayList_SelectedMedicine.add(mData_service[i][0]);  // Only add item name to the list
            }

            adapter.notifyDataSetChanged();
            progressdialog.dismiss();
            // Pre-select items based on previous selection (UID)
            for (int i = 0; i < lv.getCount(); i++) {
                String itemName = (String) lv.getItemAtPosition(i);
                String uid = getUIDFromItemName(itemName); // Get the UID for this item
                if (arrayList_PreviewMedicine.contains(uid)) {
                    lv.setItemChecked(i, true); // Pre-select item if UID is in the selection list
                }
            }

        } catch (Exception ex) {
            Log.d("000333", "Exception :  " + ex.getMessage());
        }

        // Handle item click (selection or deselection)
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = (String) lv.getItemAtPosition(position); // Get the item name
                String selectedUID = getUIDFromItemName(selectedItem); // Fetch UID using the name
                //String price = getPriceFromUID(selectedUID); // Get the price for the selected UID
                String[] details = getDetailsFromUID(selectedUID);
                String price = details[0];  // Price
                String expiry = details[1];  // Expiry
                String batch = details[2];  // Batch
                String  code = details[3];  // Batch
                String  unit  = details[4];  // Batch

                // If UID is already selected, remove it from the list
                if (arrayList_PreviewMedicine.contains(selectedUID)) {
                    arrayList_PreviewMedicine.remove(selectedUID);
                    arrayList_Rates.remove(selectedUID + "@" + price+ "@" + expiry+ "@" + batch+ "@" + code+ "@" + unit);
                } else {
                    // If not selected, add the UID to the list
                    arrayList_PreviewMedicine.add(selectedUID);
                    arrayList_Rates.add(selectedUID + "@" + price+ "@" + expiry+ "@" + batch+ "@" + code+ "@" + unit);
                }

                Log.d("000696", "Selected Items: " + arrayList_PreviewMedicine);
                Log.d("000696", "Selected Rates: " + arrayList_Rates);
            }
        });

        // Handle Done button click
        tvDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StringBuilder selItems = new StringBuilder();
                amount = 0;

                // Concatenate selected items and calculate the total price
                for (String uid : arrayList_PreviewMedicine) {
                    String name = getItemNameFromUID(uid); // Get the name from UID
                    if (selItems.length() > 0) {
                        selItems.append("\n");
                    }
                    selItems.append("* ").append(name);
                }

                etSelectMedicine.setText(selItems.toString());

                // Calculate the total amount
                for (String rate : arrayList_Rates) {
                    String[] parts = rate.split("@");
                    try {
                        double itemPrice = Double.parseDouble(parts[1]); // Parse price as double
                        amount += itemPrice; // Add to total amount
                    } catch (NumberFormatException e) {
                        Log.d("000333", "Error parsing price: " + e.getMessage());
                    }
                }

                // Display the total price
                etMedicinePrice.setText(String.valueOf(amount));
                alertD.dismiss();
            }
        });

        // Handle Cancel button click
        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertD.dismiss();
            }
        });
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
