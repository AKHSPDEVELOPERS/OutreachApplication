package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildSHSActivities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;

import androidx.annotation.RequiresApi;

import com.akdndhrc.outreach_app.Adapter.SelectedItemsAdapter;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring.ExtraActivity;
import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.Adapter.Adt_WhatProblem;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;


import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherAHSActivities.Mother_AHSForm_Activity;
import com.akdndhrc.outreach_app.ListHelper;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;


import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class Child_SHSForm_Activity extends AppCompatActivity {


    Context ctx = Child_SHSForm_Activity.this;

    EditText et_BMI, et_Weight, et_Height, et_WhatProblem;
    Spinner sp_ProblemIdentified, spPerformedBy, spWhatProblem, spStunted;
    Button btn_submit;
    LinearLayout ll_WhatProblem, ll_FacilityName;

    ImageView iv_home, iv_receipt;
    String child_uid, TodayDate, login_useruid, bill_id;
   /* double latitude;
    double longitude;
    ServiceLocation serviceLocation;*/

    ListView lv, lv_whatproblem;
    TextView tvCancel, tvRecord, tvDone;
    ArrayAdapter<String> adapter;
    ArrayList<String> arrayList_PreviewItems = new ArrayList<>();
    ArrayList<String> arrayList_ListItems = new ArrayList<>();
    ArrayList<String> arrayList_SpWhatProblem = new ArrayList<>();
    String problem, whatProblem;
    TextView tvBMI_Status;
    String[][] mData_billing;
    String print_servicesName;
    Adt_WhatProblem adt_whatProblem;
    String selectedService, selectedRates, print_servicesNameAndRates;
    JSONObject jsonObject;

    private ArrayList<String> selectedItemsWithCategory;
    //private ArrayAdapter<String> selectedItemsAdapter;
    Lister ls;

    private SelectedItemsAdapter selectedItemsAdapter;


    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_shs_form);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_SHSForm_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");
        bill_id = getIntent().getExtras().getString("bill_id");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            // Log.d("000333", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000333", "Shared Err:" + e.getMessage());
        }

       /* try {
            serviceLocation = new ServiceLocation(ctx);
            serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocation.callAsynchronousTask();
        } catch (Exception e) {
            Log.d("000333", "GPS Service Err:  " + e.getMessage());
        }*/

        //ImageView
        iv_receipt = findViewById(R.id.iv_receipt);
        iv_home = findViewById(R.id.iv_home);
        iv_home.setVisibility(View.GONE);

        //EditText
        et_BMI = findViewById(R.id.et_BMI);
        et_Weight = findViewById(R.id.et_Weight);
        et_Height = findViewById(R.id.et_Height);
        et_WhatProblem = findViewById(R.id.et_WhatProblem);


        //Spinner
        sp_ProblemIdentified = findViewById(R.id.sp_ProblemIdentified);
        spPerformedBy = findViewById(R.id.spPerformedBy);
        spStunted = findViewById(R.id.spStunted);

        //TextView
        tvBMI_Status = findViewById(R.id.tvBMI_Status);

        //Button
        btn_submit = findViewById(R.id.btn_submit);

        //LinearLayout
        ll_WhatProblem = findViewById(R.id.ll_WhatProblem);
        //ll_FacilityName = findViewById(R.id.ll_FacilityName);

        //ListView
        lv_whatproblem = findViewById(R.id.lv_whatproblem);

        iv_receipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                print_receipt();
            }
        });

        ///////////////////////////////  WEIGHT  / ////////////////////////////////

        et_Weight.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateBMI();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ///////////////////////////////  HEIGHT  / ////////////////////////////////
        et_Height.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateBMI();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        spinner_data();


        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);

            }
        });

        selectedItemsWithCategory = new ArrayList<>();
        selectedItemsAdapter = new SelectedItemsAdapter(this, selectedItemsWithCategory);
        lv_whatproblem.setAdapter(selectedItemsAdapter);


        et_WhatProblem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                whatProblemDialog();
            }
        });


        lv_whatproblem.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                whatProblemDialog();
            }
        });


        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                saveForm(v);

            }
        });
    }

    private void saveForm(View v) {
        if (et_Weight.getText().toString().isEmpty()) {
            final Snackbar snackbar = Snackbar.make(v, "Please Enter Weight Value", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (et_Height.getText().toString().isEmpty()) {
            final Snackbar snackbar = Snackbar.make(v, "Please Enter Height Value", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (et_BMI.getText().toString().isEmpty()) {
            final Snackbar snackbar = Snackbar.make(v, "Please Enter Body Mass Index", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (spStunted.getSelectedItemPosition() == 0) {
            final Snackbar snackbar = Snackbar.make(v, "Please Select Stunted Status", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (sp_ProblemIdentified.getSelectedItemPosition() == 0) {
            final Snackbar snackbar = Snackbar.make(v, "Please Select Problem Identified", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (sp_ProblemIdentified.getSelectedItemPosition() == 1) {
            problem = "none";
            whatProblem = "none";
        }

        if (sp_ProblemIdentified.getSelectedItemPosition() == 2 && selectedItemsWithCategory.size() == 0) {
            final Snackbar snackbar = Snackbar.make(v, "Please Select What Problem", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (spPerformedBy.getSelectedItemPosition() == 0) {
            final Snackbar snackbar = Snackbar.make(v, "Please Select Performed By", Snackbar.LENGTH_SHORT);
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
            jobj.put("lat", "" + "0.0");
            jobj.put("lng", "" + "0.0");
            jobj.put("Weight", "" + et_Weight.getText().toString());
            jobj.put("Height", "" + et_Height.getText().toString());
            jobj.put("BMIValue", "" + et_BMI.getText().toString());
            jobj.put("BMIStatus", "" + tvBMI_Status.getText().toString());
            jobj.put("Stunted", "" + String.valueOf(spStunted.getSelectedItem()));
            jobj.put("Stunted_pos", "" + String.valueOf(spStunted.getSelectedItemPosition() - 1));
            jobj.put("ProblemIdentified", "" + String.valueOf(sp_ProblemIdentified.getSelectedItem()));
            jobj.put("ProblemIdentified_pos", "" + String.valueOf(sp_ProblemIdentified.getSelectedItemPosition() - 1));
            jobj.put("WhatProblemList", "" + whatProblem.toString());
            jobj.put("ProblemList", "" + problem.toString());
            jobj.put("PerformedBy", "" + String.valueOf(spPerformedBy.getSelectedItem()));
            jobj.put("PerformedBy_pos", "" + String.valueOf(spPerformedBy.getSelectedItemPosition() - 1));
            jobj.put("problemArray", "" + selectedItemsWithCategory.toString());
            jobj.put("AddedOn", "" + added_on);
            jobj.put("Datetime", "" + datetime);
            jobj.put("AddedBy", "" + login_useruid);
            Log.d("000333", "JSON Object: " + jobj.toString());

            String ans1 = "insert into SHS (bill_id,member_uid, bmi, problem_identified, what_problem,performed_by, metadata, record_date,added_by,is_synced,added_on,is_disable)" +
                    "values" +
                    "(" +
                    "'" + bill_id + "'," +
                    "'" + child_uid + "'," +
                    "'" + et_BMI.getText().toString() + "'," +
                    "'" + String.valueOf(sp_ProblemIdentified.getSelectedItemPosition() - 1) + "'," +
                    "'" + problem.toString() + "'," +
                    "'" + String.valueOf(spPerformedBy.getSelectedItemPosition() - 1) + "'," +
                    "'" + jobj + "'," +
                    "'" + TodayDate + "'," +
                    "'" + login_useruid + "'," +
                    "'0'," +
                    "'" + added_on + "'," +
                    "'0'" +
                    ")";

            Boolean res = ls.executeNonQuery(ans1);
           //Log.d("000333", "Query: " + ans1);
            Log.d("000333", "SHS Data Query: " + res.toString());


            if (res.toString().equalsIgnoreCase("true")) {
                final Snackbar snackbar = Snackbar.make(v, "Data saved successfully", Snackbar.LENGTH_SHORT);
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
                        // pbProgress_card.setVisibility(View.GONE);
                        Intent intent = new Intent(ctx, Child_SHSRecordList_Activity.class);
                        intent.putExtra("u_id", child_uid);
                        startActivity(intent);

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

        }
        catch (Exception e) {
            Log.d("000333", "SHS Err: " + e.getMessage());
        }
    }


    private void print_receipt() {
        final Dialog alertDialog = new Dialog(ctx);
        LayoutInflater layout = LayoutInflater.from(ctx);
        final View dialogView = layout.inflate(R.layout.dialog_receipt, null);
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        alertDialog.setContentView(dialogView);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setCancelable(false);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        alertDialog.show();

        //Relative Layout
        RelativeLayout rl_Print = dialogView.findViewById(R.id.rl_Print);
        RelativeLayout rl_Cancel = dialogView.findViewById(R.id.rl_Cancel);

        //TextView
        TextView tvBillingId = dialogView.findViewById(R.id.tvBillingId);
        TextView tvType = dialogView.findViewById(R.id.tvType);
        TextView tvServiceName = dialogView.findViewById(R.id.tvServiceName);
        TextView tvConductedBy = dialogView.findViewById(R.id.tvConductedBy);
        TextView tvTotalRate = dialogView.findViewById(R.id.tvTotalRate);
        TextView tvTotalDiscount = dialogView.findViewById(R.id.tvTotalDiscount);

        try {

            mData_billing = ls.executeReader("SELECT t0.bill_id,t0.type,t0.service_name,t0.performed_by,t0.total_amount,t0.metadata,t1.name,t1.mr_no,t1.dob,t0.service_rate from SERVICESPROVIDED t0 " +
                    " INNER JOIN REGISTRATION t1 ON t0.member_uid =t1.member_uid" +
                    " where t0.member_uid='" + child_uid + "' AND t0.bill_id ='" + bill_id + "'");
            Log.d("000256", "Length: " + mData_billing.length);

            jsonObject = new JSONObject(mData_billing[0][5]);
            selectedService = "";
            selectedRates = "";
            print_servicesNameAndRates = "";

            for (int i = 0; i < mData_billing.length; i++) {

                /*Log.d("000256", "bill_id: " + mData_billing[i][0]);
                Log.d("000256", "type: " + mData_billing[i][1]);
                Log.d("000256", "service_name: " + mData_billing[i][2]);
                Log.d("000256", "performed_by: " + mData_billing[i][3]);
                Log.d("000256", "total: " + mData_billing[i][4]);
                Log.d("000256", "NAME: " + mData_billing[0][6]);
                Log.d("000256", "MRNumber: " + mData_billing[0][7]);
                Log.d("000256", "DOB: " + mData_billing[0][8]);
                Log.d("000256", "Ser_Rates: " + mData_billing[i][9]);*/

                if (selectedService == "") {
                    selectedService = mData_billing[i][2];
                    selectedRates = mData_billing[i][9];
//                    print_servicesNameAndRates=  mData_billing[i][2]+"      "+" Rs " +mData_billing[i][9];

//                    if (mData_billing[i][])
                    print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "\n";

                    Log.d("000256", "selectedService IF: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate IF: " + print_servicesNameAndRates);

                } else {
                    selectedService += "\n" + mData_billing[i][2];
                    selectedRates += "\n" + mData_billing[i][9];
//                    print_servicesNameAndRates += "\n" + mData_billing[i][2]+"                 "+" Rs. " +mData_billing[i][9];
                    print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "\n";

                    Log.d("000256", "selectedService  ELSE: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate ELSE: " + print_servicesNameAndRates);
                }
            }

            tvBillingId.setText(mData_billing[0][0]);
            tvType.setText(mData_billing[0][1]);
            tvServiceName.setText(selectedService);
            tvConductedBy.setText(jsonObject.getString("ConductedBy"));
            tvTotalDiscount.setText(jsonObject.getString("Discount"));
            tvTotalRate.setText(mData_billing[0][4] + " Rs");

        } catch (Exception e) {
            Log.d("000369", "Err: " + e.getMessage());
            Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
        }

        rl_Cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        rl_Print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();

                generateReceipt();
                /*SimpleDateFormat dates = new SimpleDateFormat("dd-MM-yy");
                final Calendar c = Calendar.getInstance();
                String bill_date = dates.format(c.getTime());

                SimpleDateFormat time = new SimpleDateFormat("hh:mm aa");
                final Calendar cal = Calendar.getInstance();
                String bill_time = time.format(cal.getTime());

                try {

                    String dataToPrint =
                            //"$big$                                "+bill_datetime+"$intro$" +
                            "$big$" + bill_date + "                                " + bill_time + "$intro$" +
                                    "$bighw$      Outreach App$intro$" +
                                    "$intro$" +
                                    "$intro$" +
                                    "$big$Bill#" + bill_id + "$intro$" +
                                    "MR Number: " + mData_billing[0][7] + "$intro$" +
                                    "Patient Name: " + mData_billing[0][6] + "$intro$" +
                                    "DOB: " + mData_billing[0][8] + "$intro$$intro$" +
                                    "Type: School Health Screening$intro$$intro$" +
                                    "------------------------------------------------$intro$" +
                                    "Item                                       Price$intro$" +
                                    "------------------------------------------------$intro$" +
                                    //""+selectedService+"              Rs.   "+print_servicesRates+"" +
                                    "" + print_servicesNameAndRates + "               $intro$" +
                                    "------------------------------------------------$intro$" +
                                    padString("Subtotal", jsonObject.getString("Rate")) + "$intro$" +
//                            "Subtotal                               Rs.   "+jsonObject.getString("Rate")+"$intro$" +
//                            "Discount                               Rs.   "+jsonObject.getString("Discount")+"$intro$" +
                                    padString("Discount", jsonObject.getString("Discount")) + "$intro$" +
                                    "------------------------------------------------$intro$" +
                                    padString("Total", mData_billing[0][4]) + "$intro$" +
//                            "Total                                  Rs.   "+mData_billing[0][4]+"$intro$" +
                                    "------------------------------------------------$intro$" +
                                    "$intro$" +
                                    "$intro$" +
                                    "$intro$" +
                                    //  "              Thank You$intro$$intro$$cut$";
                                    "$bigh$                 Thank You$intro$$intro$$intro$$intro$$intro$$intro$$intro$$intro$$cut$";

                    //  Log.d("000256", "Print Data: " + dataToPrint);

                    Intent intentPrint = new Intent();
                    intentPrint.setAction(Intent.ACTION_SEND);
                    intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
                    intentPrint.setType("text/plain");

                    startActivity(intentPrint);

                } catch (Exception e) {
                    Log.d("000258", "Er: " + e.getMessage());
                }*/

            }
        });
    }


    public void generateReceipt() {
        try {
            // Get current date and time
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            Calendar calendar = Calendar.getInstance();

            String bill_date = dateFormat.format(calendar.getTime());
            String bill_time = timeFormat.format(calendar.getTime());

            String dataToPrint ="<BAF>" +
                    "Date: " + bill_date + "                    Time: " + bill_time + "\n\n" +
                    "               Outreach Application\n\n" +

                    // Bill Details
                    "Bill#: " + bill_id + "\n" +
                    "MR Number: " + mData_billing[0][7] + "\n" +
                    "Patient Name: " + mData_billing[0][6] + "\n" +
                    "DOB: " + mData_billing[0][8] + "\n\n" +
                    "Type: School Health Screening\n\n" +

                    "-----------------------------------------------\n" +
                    "Item                                  Price\n" +
                    "-----------------------------------------------\n" +

                    print_servicesNameAndRates +

                    "-----------------------------------------------\n" +
                    padddString("Subtotal", jsonObject.getString("Rate")) + "\n" +
                    padddString("Discount", jsonObject.getString("Discount")) + "\n" +

                    "-----------------------------------------------\n" +
                    padddString("Total", mData_billing[0][4]) + "\n" +

                    "-----------------------------------------------\n\n" +
                    "                    Thank You\n\n\n\n";

            // Print the receipt
            printWithBluetoothApp(dataToPrint);

        } catch (Exception e) {
            Log.d("ReceiptError", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something went wrong!", Toast.LENGTH_SHORT).show();
        }
    }

    public static String padddString(String item, String price) {
        int maxLineLength = 48; // Total line length allowed
        int priceLength = 10;  // Fixed length for the price column, including "Rs." prefix
        int itemMaxLength = maxLineLength - priceLength; // Maximum length for the item column

        StringBuilder result = new StringBuilder();

        // If the item length exceeds its maximum, split it into multiple lines
        if (item.length() > itemMaxLength) {
            String[] words = item.split(" ");
            StringBuilder line = new StringBuilder();

            for (String word : words) {
                if (line.length() + word.length() + 1 > itemMaxLength) {
                    result.append(line.toString().trim()).append("\n");
                    line.setLength(0); // Clear the line
                }
                line.append(word).append(" ");
            }
            result.append(line.toString().trim()); // Append the remaining text
        } else {
            result.append(item);
        }

        // Pad the last line with spaces and append the price
        String lastLine = result.toString().split("\n")[result.toString().split("\n").length - 1];
        int spaces = maxLineLength - (lastLine.length() + priceLength);
        for (int i = 0; i < spaces; i++) {
            result.append(" ");
        }
        result.append("Rs.").append(price.trim());

        return result.toString();
    }

    private void printWithBluetoothApp(String dataToPrint) {
        String packageName = "mate.bluetoothprint"; // App's package name

        if (isAppInstalled(packageName)) {
            // App is installed, proceed to print
            try {
                Intent intentPrint = new Intent();
                intentPrint.setAction(Intent.ACTION_SEND);
                intentPrint.setPackage(packageName); // Target the specific app
                intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
                intentPrint.setType("text/plain");
                ctx.startActivity(intentPrint);
            } catch (Exception e) {
                Log.d("PrintError", "Error: " + e.getMessage());
            }
        } else {
            // App is not installed, redirect to Play Store
            Toast.makeText(ctx, "aaa", Toast.LENGTH_SHORT).show();
            redirectToPlayStore(packageName);
        }
    }

    private boolean isAppInstalled(String packageName) {
        try {
            PackageManager pm = ctx.getPackageManager();
            pm.getPackageInfo(packageName, PackageManager.GET_META_DATA);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d("isAppInstalled", "App not found: " + packageName);
            return false;
        } catch (Exception e) {
            Log.d("isAppInstalled", "Error checking app: " + e.getMessage());
            return false;
        }
    }


    private void redirectToPlayStore(String packageName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("market://details?id=" + packageName));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Exception e) {
            // If Play Store is unavailable, open in a browser
            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(browserIntent);
        }
    }

    public static String padString(String item, String price) {

//        String[] x = item.split("[-]");
        int length = 48;
        String content = "";
        int sub = 0;
        if (item.length() > 39) {
            String[] t = item.split("-");
            sub = t[1].length();
            item = item.replace("-", "-$intro$");
        }
        content += item;
        String priceF = "Rs." + String.format("%5s", price);
        int spaces = length - (sub == 0 ? content.length() : sub);
        //Log.d("0002560", "Spaces: " + spaces);
        //Log.d("0002560", "content: " + content.length());
        //Log.d("0002560", "price: " + priceF.length());

        content += String.format("%" + String.valueOf(spaces) + "s", priceF);
        return content;


    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void calculateBMI() {
        Log.d("000333", "calculateBMI");

        if (et_Weight.getText().toString().length() > 0 && et_Height.getText().toString().length() > 0) {

            try {
                float heightValue = Float.parseFloat(et_Height.getText().toString()) / 100;
                Log.d("000333", " Height Value: " + heightValue);

                float weightValue = Float.parseFloat((et_Weight.getText().toString()));
                Log.d("000333", " Weight Value: " + weightValue);

                float bmi = weightValue / (heightValue * heightValue);
                et_BMI.setText(new DecimalFormat("##.##").format(bmi));
                String bmi_value = String.valueOf(bmi);
                Log.d("000333", "BMI VALUE: " + bmi_value);

                if (bmi < 18.5) {
                    tvBMI_Status.setText("Under Weight");
                    tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.light_blue_color));
                    et_BMI.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.light_blue_color));
                    et_BMI.setTextColor(ctx.getResources().getColor(R.color.color_white));

                    Log.d("000333", "IFFFFFFFFFFFF: ");
                } else if (bmi > 18.5 && bmi < 24.9) {
                    tvBMI_Status.setText("Normal Weight");
                    tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.green_color));
                    et_BMI.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.green_color));
                    et_BMI.setTextColor(ctx.getResources().getColor(R.color.color_white));
                    Log.d("000333", "ELSE IFFFFFFF 1 : ");
                } else if (bmi > 25 && bmi < 29.9) {
                    tvBMI_Status.setText("Over Weight");
                    tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.orange_color));
                    et_BMI.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.orange_color));
                    et_BMI.setTextColor(ctx.getResources().getColor(R.color.color_white));
                    Log.d("000333", "ELSE IFFFFFFF 2 : ");
                } else if (bmi > 30) {
                    tvBMI_Status.setText("Obesity");
                    tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));
                    et_BMI.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                    et_BMI.setTextColor(ctx.getResources().getColor(R.color.color_white));
                    Log.d("000333", "ELSE IFFFFFFF 3 : ");
                } else {
                    et_BMI.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                    et_BMI.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                    Log.d("000333", "ELSE  : ");
                }


            } catch (Exception e) {
                tvBMI_Status.setText("");
                et_BMI.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                et_BMI.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                Log.d("000333", "Err: " + e.getMessage());
            }

        } else {
            et_BMI.setText("--");
            et_BMI.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
            et_BMI.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
            tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.grey_color));
            tvBMI_Status.setText("");
        }

    }


    private void spinner_data() {

        ///////////////////////Select SpStunted  ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_referred = ArrayAdapter.createFromResource(this, R.array.array_stunted, android.R.layout.simple_spinner_item);
            adptr_referred.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spStunted.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_referred,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));


            spStunted.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
        } catch (Exception e) {
            Log.d("000333", "Error spStunted:  " + e.getMessage());
        }


        ///////////////////////Select ProblemIdentified  ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_referred = ArrayAdapter.createFromResource(this, R.array.array_problem_identified, android.R.layout.simple_spinner_item);
            adptr_referred.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            sp_ProblemIdentified.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_referred,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));


            sp_ProblemIdentified.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    if (sp_ProblemIdentified.getSelectedItemPosition() == 1) {
                        ll_WhatProblem.setVisibility(View.GONE);
                        selectedItemsWithCategory.clear();
                        selectedItemsAdapter.notifyDataSetChanged();
                    }


                    if (sp_ProblemIdentified.getSelectedItemPosition() == 2) {
                        ll_WhatProblem.setVisibility(View.VISIBLE);
                        //DialogWhatProblem();
                        whatProblemDialog();

                    } else {
                        ll_WhatProblem.setVisibility(View.GONE);
                        selectedItemsWithCategory.clear();
                        selectedItemsAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
        } catch (Exception e) {
            Log.d("000333", "Error sp_ProblemIdentified:  " + e.getMessage());
        }

  /*      //////////////////////Select sp_WhatProblem ////////////////////////////////////
        try {

            Utils.setSpinnerMorbidity(ctx, sp_WhatProblem);
            sp_WhatProblem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000333", "Error spFacilityName:  " + e.getMessage());
        }*/


//////////////////////Select spPerformedBy  ////////////////////////////////////
        try {

            Utils.setSpinnerPerformedBy(ctx, spPerformedBy);
            spPerformedBy.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("copd", "Error spPerformedBy:  " + e.getMessage());
        }
    }

    private void DialogWhatProblem() {
        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.dialog_what_problem, null);

        final AlertDialog alertD = new AlertDialog.Builder(this).create();
        alertD.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        alertD.setView(view);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();


      /*  arrayList_PreviewItems = new ArrayList<>();
        arrayList_ListItems = new ArrayList<>();
        arrayList_SpWhatProblem = new ArrayList<>();*/

        arrayList_PreviewItems.clear();
        arrayList_ListItems.clear();
        arrayList_SpWhatProblem.clear();

        //Spinner
        spWhatProblem = (Spinner) view.findViewById(R.id.spWhatProblem);

        //Listview
        lv = (ListView) view.findViewById(R.id.lv);
        lv.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        lv.setItemsCanFocus(false);

        //TextVIew
        tvDone = (TextView) view.findViewById(R.id.tvDone);
        tvCancel = (TextView) view.findViewById(R.id.tvCancel);
        tvRecord = (TextView) view.findViewById(R.id.tvRecord);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_multiple_choice, arrayList_ListItems);
        lv.setAdapter(adapter);

        for (int i = 0; i < lv.getCount(); i++) {
            String serviceName = (String) lv.getItemAtPosition(i);
            if (arrayList_PreviewItems.contains(serviceName)) {
                lv.setItemChecked(i, true); // Mark item as checked if it was selected before
            }
        }


        //////////////////// Spinner WhatProblem /////////////////////////
        Utils.setSpinnerWhatProblem(getApplicationContext(), spWhatProblem);

        spWhatProblem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {

                    arrayList_ListItems.clear();

                    lv.setAdapter(adapter);

                    String selProb = String.valueOf(spWhatProblem.getSelectedItem());
                    String[][] mData_problems = ls.executeReader("SELECT detail_name FROM DIC_ASSESSMENT WHERE assessment_name =  '" + selProb + "'");
                    for (int i = 0; i < mData_problems.length; i++) {
                        arrayList_ListItems.add(mData_problems[i][0]);
                        // Log.d("000222", "SpWhatProblem Data: " + mData_problems[i][0]);
                    }

                } catch (Exception ex) {
                    Log.d("000222", "Exception spWhatProblem:  " + ex.getMessage());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        // Log.d("000696", "Array Size 111: " + arrayList_PreviewItems.size());



       /* try {
            SparseBooleanArray checked = lv.getCheckedItemPositions();
            for (int i = 0; i < lv.getAdapter().getCount(); i++) {
                if (checked.get(i)) {
                    lv.setItemChecked(i, true);
                }
            }
        } catch (Exception e) {
            Log.d("000222", "ExceptionSSSSSSSSSS:  " + e.getMessage());
        }
*/
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {


                // selected item
                String selectedItem = ((TextView) view).getText().toString().split("@")[0];
                Log.d("000696", "Selected: " + selectedItem);

                try {
                    // if (arrayList_PreviewServices.contains(selectedItem)) {
                    if (arrayList_PreviewItems.toString().contains(selectedItem)) {
                        arrayList_PreviewItems.remove(selectedItem);     //remove deselected item from the list of selected items
                        arrayList_SpWhatProblem.remove(spWhatProblem.getSelectedItem());     //remove deselected item from the list of selected items


                        Log.d("000696", "IF ArrayList Selected Problem: " + arrayList_PreviewItems.toString());
                        Log.d("000696", "IF Selected Problem Size: " + arrayList_PreviewItems.size());

                        Log.d("000696", "IF ArrayList Category: " + arrayList_SpWhatProblem.toString());
                        Log.d("000696", "IF Array Category Size: " + arrayList_SpWhatProblem.size());

                    } else {

                        String[][] mData = ls.executeReader("SELECT detail_id FROM DIC_ASSESSMENT where assessment_name ='" + selectedItem + "' ");
                        arrayList_PreviewItems.add(selectedItem); //add selected item to the list of selected items
                        arrayList_SpWhatProblem.add(spWhatProblem.getSelectedItem().toString()); //add selected item to the list of selected items

                        adt_whatProblem = new Adt_WhatProblem(ctx, arrayList_PreviewItems, arrayList_SpWhatProblem);
                        lv_whatproblem.setAdapter(adt_whatProblem);

                        ListHelper.getListViewSize(lv_whatproblem);

                        Log.d("000696", "ELSE ArrayList Selected Problem: " + arrayList_PreviewItems.toString());
                        Log.d("000696", "ELSE Selected Problem Size: " + arrayList_PreviewItems.size());

                        Log.d("000696", "ELSE ArrayList Category: " + arrayList_SpWhatProblem.toString());
                        Log.d("000696", "ELSE Array Category Size: " + arrayList_SpWhatProblem.size());

                    }

                } catch (Exception e) {
                    Log.d("000696", "Exception :  " + e.getMessage());
                }
            }
        });

        tvDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                adt_whatProblem.notifyDataSetChanged();


                String selItems = "";
                for (String item : arrayList_PreviewItems) {
                    if (selItems == "") {
                        selItems = "- " + item;
                        problem = item;

                    } else {
                        selItems += "\n" + "- " + item;
                        problem += "," + item;
                    }
                }

                String selSpinner = "";
                for (String items : arrayList_SpWhatProblem) {
                    if (selSpinner == "") {
                        selSpinner = "- " + items;
                        whatProblem = items;

                    } else {
                        selSpinner += "\n" + "- " + items;
                        whatProblem += "," + items;
                    }
                }
                //   et_WhatProblem.setText(selItems);
                alertD.dismiss();
            }
        });

        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                alertD.dismiss();
            }
        });

    }

    private void whatProblemDialog() {
        // Create dialog
        android.app.AlertDialog alertD = new android.app.AlertDialog.Builder(Child_SHSForm_Activity.this).create();
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_what_problem, null);
        alertD.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        alertD.setView(dialogView);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();


        alertD.setView(dialogView);

        Spinner spinner = dialogView.findViewById(R.id.spWhatProblem);
        ListView listView = dialogView.findViewById(R.id.lv);
        TextView doneButton = dialogView.findViewById(R.id.tvDone);
        TextView cancelButton = dialogView.findViewById(R.id.tvCancel);

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(selectedItemsWithCategory.isEmpty()){
                   ll_WhatProblem.setVisibility(View.GONE);

                   sp_ProblemIdentified.setSelection(0);
                }


                alertD.dismiss();
            }
        });

        // Fetch categories from the database using the updated query
        final String[][] mData_service = ls.executeReader("SELECT assessment_name FROM DIC_ASSESSMENT GROUP BY UPPER(assessment_name)");

        // Prepare category names for the spinner
        ArrayList<String> categories = new ArrayList<>();
        for (int i = 0; i < mData_service.length; i++) {
            categories.add(mData_service[i][0]);  // mData_service[i][0] is 'assessment_name'
        }

        // Set Spinner Adapter
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        // Fetch initial items based on the first spinner selection
        updateListView(listView, categories.get(0));

        // Spinner item selected listener
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = categories.get(position);
                updateListView(listView, selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Done button click listener
        doneButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(selectedItemsWithCategory.isEmpty()){
                    Toast.makeText(Child_SHSForm_Activity.this, "Please select at least one item", Toast.LENGTH_SHORT).show();
                    return;
                }

                String selItems = "";
                for (String itemWithCategory : selectedItemsWithCategory) {
                    // Split the string at the " (" to separate item name and category
                    String[] parts = itemWithCategory.split(" \\(");  // e.g., ["External Ear", "Ears)"]

                    String item = parts[0];  // Item name (e.g., "External Ear")
                    String cat = parts[1].replace(")", "");  // Category (remove closing parenthesis, e.g., "Ears")

                    if (selItems.isEmpty()) {
                        selItems = "- " + itemWithCategory;  // Format for selItems (for display purposes)
                        problem = item;                      // First item added to problem string
                        whatProblem = cat;                      // First category added to category string
                    } else {
                        selItems += "\n- " + itemWithCategory;  // Add formatted item with category to selItems
                        problem += "," + item;                  // Concatenate item to problem string
                        whatProblem += "," + cat;                  // Concatenate category to category string
                    }
                }
                selectedItemsAdapter.notifyDataSetChanged();
                ListHelper.getListViewSize(lv_whatproblem);
                alertD.dismiss();
            }
        });

    }

    private void updateListView(ListView listView, String selectedCategory) {
        // Fetch items based on the selected category using the updated query
        final String[][] mData = ls.executeReader("SELECT detail_name FROM DIC_ASSESSMENT WHERE assessment_name = '" + selectedCategory + "'");

        // Prepare items for the ListView
        ArrayList<String> items = new ArrayList<>();
        for (int i = 0; i < mData.length; i++) {
            items.add(mData[i][0]);  // mData[i][0] is 'detail_name'
        }

        ArrayAdapter<String> listAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, items);
        listView.setAdapter(listAdapter);
        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        // Restore previous selections
        for (int i = 0; i < items.size(); i++) {
            String itemWithCategory = items.get(i) + " (" + selectedCategory + ")";
            if (selectedItemsWithCategory.contains(itemWithCategory)) {
                listView.setItemChecked(i, true);
            }
        }

        // ListView item click listener
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = items.get(position);
                String itemWithCategory = selectedItem + " (" + selectedCategory + ")";

                if (selectedItemsWithCategory.contains(itemWithCategory)) {
                    selectedItemsWithCategory.remove(itemWithCategory); // Remove item if unselected
                } else {
                    selectedItemsWithCategory.add(itemWithCategory); // Add item if selected
                }
            }
        });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (Integer.parseInt(android.os.Build.VERSION.SDK) > 5
                && keyCode == KeyEvent.KEYCODE_BACK
                && event.getRepeatCount() == 0) {
            Log.d("CDA", "onKeyDown Called");
            onBackPressed();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onResume() {
        super.onResume();

        ls = new Lister(ctx);
        ls.createAndOpenDB();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        android.app.AlertDialog.Builder dialogBuilder = new android.app.AlertDialog.Builder(ctx);
        dialogBuilder.setIcon(ctx.getResources().getDrawable(R.drawable.ic_exit_to_app_black_24dp));
        dialogBuilder.setMessage("Are you sure you want to delete this service?");
        dialogBuilder.setPositiveButton("Yes", null);
        dialogBuilder.setNegativeButton("No", null);

        final android.app.AlertDialog alertDialog = dialogBuilder.create();
        alertDialog.show();

        Button positiveButton = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
        // override the text color of positive button
        positiveButton.setTextColor(getResources().getColor(R.color.dark_blue_color));

        positiveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                try {
                    String delete = "DELETE from SERVICESPROVIDED where bill_id='" + bill_id + "'";
                    Boolean query = ls.executeNonQuery(delete);
                    Log.d("000444", "DELETED Query: " + query);

                    if (query == true) {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.child_shs), "Services deleted successfully", Snackbar.LENGTH_SHORT);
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
                                Intent intent = new Intent(ctx, Child_SHSRecordList_Activity.class);
                                intent.putExtra("u_id", child_uid);
                                startActivity(intent);

                            }
                        }, 1200);
                    } else {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.child_opd), "Something wrong", Snackbar.LENGTH_SHORT);
                        View mySbView = snackbar.getView();
                        mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                        mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                        TextView textView = mySbView.findViewById(com.google.android.material.R.id.snackbar_text);
                        textView.setTextColor(Color.WHITE);
                        textView.setTextSize(15);
                        textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_close_black_24dp, 0);
                        textView.setCompoundDrawablePadding(10);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            textView.setCompoundDrawableTintList(ctx.getResources().getColorStateList(R.color.dark_blue_color));
                        }
                        snackbar.setDuration(2000);
                        snackbar.show();
                    }
                } catch (Exception e) {
                    Log.d("000444", "DELETED Ser Err: " + e.getMessage());
                }
            }
        });

        Button negativeButton = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        // override the text color of negative button
        negativeButton.setTextColor(getResources().getColor(R.color.grey_color));
        // provides login_dialog_shape implementation to negative button click
        negativeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toast.makeText(getApplicationContext(),"Work ok Cancel",Toast.LENGTH_SHORT).show();
                alertDialog.dismiss();
            }
        });
    }

}
