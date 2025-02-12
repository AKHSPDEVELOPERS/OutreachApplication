package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherOPDActivities;

import android.app.Dialog;
import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Mother_OPDServiceFormView_Activity extends AppCompatActivity {

    Context ctx = Mother_OPDServiceFormView_Activity.this;


    EditText etServiceName, etRate, etDiscount, etTotalAmount;
    Spinner spDoctor;
    ImageView iv_home, iv_receipt;

    String mother_uid, added_on,bill_id;

    String[][] mData_billing;

    JSONObject jsonObject;


    Lister ls;

    String selectedService, selectedRates, print_servicesNameAndRates;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother__opdservice_form_view);

        mother_uid = getIntent().getExtras().getString("u_id");
        added_on = getIntent().getExtras().getString("added_on");
        bill_id = getIntent().getExtras().getString("bill_id");


        //EditText
        etRate = findViewById(R.id.et_Rate);
        etServiceName = findViewById(R.id.et_ServiceName);
        etDiscount = findViewById(R.id.et_Discount);
        etTotalAmount = findViewById(R.id.et_TotalAmount);


        //Spinner
        spDoctor = findViewById(R.id.sp_Doctor);
        iv_home = findViewById(R.id.iv_home);
        iv_receipt = findViewById(R.id.iv_receipt);

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });

        iv_receipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                print_receipt();
            }
        });
        spinner_data();

    }

    private void spinner_data() {

//////////////////////Select spPerformedBy  ////////////////////////////////////
        try {

            Utils.setSpinnerPerformedBy(ctx, spDoctor);
            spDoctor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000333", "Error spDoctor:  " + e.getMessage());
        }
    }


    @Override
    protected void onResume() {
        super.onResume();


        try {
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("SELECT service_name,performed_by, metadata,total_amount from SERVICESPROVIDED" +
                    " where member_uid='" + mother_uid + "' AND added_on = '" + added_on + "'");
            Log.d("000256", "Length: " + mData.length);

            etServiceName.setEnabled(false);
            etDiscount.setEnabled(false);
            etRate.setEnabled(false);
            etTotalAmount.setEnabled(false);
            spDoctor.setEnabled(false);


            String selectedService = "";

            for (int i = 0; i < mData.length; i++) {

                Log.d("000256", "SERVICES NAME: " + mData[i][0]);

                if (selectedService == "") {
                    selectedService = mData[i][0];
                    Log.d("000256", "selectedService IF: " + selectedService);
                } else {
                    selectedService += "\n" + mData[i][0];
                    Log.d("000256", "selectedService  ELSE: " + selectedService);
                }
            }
            String rate, discount;

            // Check if metadata (JSON) exists
            if (mData[0][2] != null) {
                try {
                    // Parse the JSON string from the metadata column
                    JSONObject metadataJson = new JSONObject(mData[0][2]);


                    rate = metadataJson.optString("Rate", "");
                    Log.d("000888", "Rate: " + rate);

                    discount = metadataJson.optString("Discount", "");
                    Log.d("000888", "Discount: " + discount);


                } catch (JSONException e) {
                    e.printStackTrace();
                    rate = null;
                    discount = null;
                }
            } else {
                rate = null;
                discount = null;
            }


            etServiceName.setText(selectedService);
            etRate.setText(rate);
            etDiscount.setText(discount);
            etTotalAmount.setText(mData[0][3]);
            spDoctor.setSelection(Integer.parseInt(mData[0][1]) + 1);

        } catch (Exception e) {
            Log.d("000369", "Err: " + e.getMessage());
            Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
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
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();
            mData_billing = ls.executeReader("SELECT t0.bill_id,t0.type,t0.service_name,t0.performed_by,t0.total_amount,t0.metadata,t1.name,t1.mr_no,t1.dob,t0.service_rate from SERVICESPROVIDED t0 " +
                    " INNER JOIN REGISTRATION t1 ON t0.member_uid =t1.member_uid" +
                    " where t0.member_uid='" + mother_uid + "' AND t0.bill_id ='" + bill_id + "'");
            Log.d("000256", "Length: " + mData_billing.length);

            jsonObject = new JSONObject(mData_billing[0][5]);
            selectedService = "";
            selectedRates = "";
            print_servicesNameAndRates = "";


            for (int i = 0; i < mData_billing.length; i++) {

                if (selectedService == "") {
                    selectedService = mData_billing[i][2];
                    selectedRates = mData_billing[i][9];
                    //print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "$intro$";
                    print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "\n";
                } else {
                    selectedService += "\n" + mData_billing[i][2];
                    selectedRates += "\n" + mData_billing[i][9];
                    // print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "$intro$";
                    print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "\n";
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


        rl_Print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                alertDialog.dismiss();

                generateReceipt();

            }
        });
        rl_Cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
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
                    "Type: OutPatient Department\n\n" +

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
}