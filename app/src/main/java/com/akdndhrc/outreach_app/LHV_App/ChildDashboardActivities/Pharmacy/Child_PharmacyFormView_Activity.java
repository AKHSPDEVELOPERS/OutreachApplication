package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Pharmacy;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Child_PharmacyFormView_Activity extends AppCompatActivity {


    Context ctx = Child_PharmacyFormView_Activity.this;
    Button btn_submit;
    RelativeLayout rl_receipt;

    EditText etMedicinePrice, etSelectMedicine, etSelectDate;

    ImageView iv_home,iv_receipt;

    String child_uid, TodayDate, login_useruid,added_on;

    ArrayList<String> arrayList_SelectedMedicine = new ArrayList<>();

    ArrayList<String> arrayList_PreviewMedicine = new ArrayList<>();
    ArrayList<String> arrayList_Rates = new ArrayList<>();

    ArrayAdapter<String> adapter;
    int amount = 0;

    String mData[][];
    JSONObject jsonObject;

    Lister ls;

    ProgressDialog progressdialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_form_view);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_PharmacyFormView_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");
        added_on = getIntent().getExtras().getString("added_on");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;


        } catch (Exception e) {
            Log.d("000123", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_home = findViewById(R.id.iv_home);
        iv_receipt = findViewById(R.id.iv_receipt);


        etSelectDate = findViewById(R.id.etSelectDate);
        etMedicinePrice = findViewById(R.id.etMedicinePrice);
        etSelectMedicine = findViewById(R.id.etSelectMedicine);

        //Button
        btn_submit = findViewById(R.id.btn_submit);
        btn_submit.setVisibility(View.GONE);

        iv_receipt.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        generateReceipt();
                    }
                }
        );

    }

    void generateReceipt(){

        try {
            // Get current date and time
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            Calendar calendar = Calendar.getInstance();

            String bill_date = dateFormat.format(calendar.getTime());
            String bill_time = timeFormat.format(calendar.getTime());

            String mData_Profile[][] = ls.executeReader("Select mr_no, name, dob from REGISTRATION where member_uid='" + child_uid + "'");

            String dataToPrint ="<BAF>" +
                    "Date: " + bill_date + "                    Time: " + bill_time + "\n\n" +
                    "               Outreach Application\n\n" +

                    // Bill Details
                    "MR Number: " + mData_Profile[0][0] + "\n" +
                    "Patient Name: " + mData_Profile[0][1] + "\n" +
                    "DOB: " + mData_Profile[0][2] + "\n" +
                    "Type: Pharmacy\n\n" +

                    "-----------------------------------------------\n" +
                    "Item                                  \n" +
                    "-----------------------------------------------\n" +

                    etSelectMedicine.getText().toString() +

                    "\n-----------------------------------------------\n" +
                    "Total Amount:                      Rs. " + jsonObject.getString("TotalPrice") + "\n" +

                    "-----------------------------------------------\n\n" +
                    "                    Thank You\n\n\n\n";

            printWithBluetoothApp(dataToPrint);

        } catch (Exception e) {
            Log.d("000123", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something went wrong!", Toast.LENGTH_SHORT).show();
        }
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

    @Override
    protected void onResume() {
        super.onResume();

        try {

            ls = new Lister(ctx);
            ls.createAndOpenDB();

            mData = ls.executeReader("Select metadata,record_date from PHARMACY where member_uid = '" + child_uid + "' and added_on = '" + added_on + "'");

            etSelectDate.setEnabled(false);
            etSelectDate.setTextColor(ctx.getResources().getColor(R.color.grey_color));

            etMedicinePrice.setEnabled(false);
            etMedicinePrice.setTextColor(ctx.getResources().getColor(R.color.grey_color));

            etSelectMedicine.setEnabled(false);
            etSelectMedicine.setTextColor(ctx.getResources().getColor(R.color.grey_color));

            jsonObject = new JSONObject(mData[0][0]);

            etSelectDate.setText(jsonObject.getString("SelectedDate"));
            etSelectMedicine.setText(jsonObject.getString("NameWithQuantity"));
            etMedicinePrice.setText("Rs " + jsonObject.getString("TotalPrice"));



        } catch (Exception e) {
            Log.d("000100", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something Wrong !!!", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

}