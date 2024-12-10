package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherAHSActivities;

import android.app.Dialog;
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

import com.google.android.material.snackbar.Snackbar;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;


import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Mother_AHSFormView_Activity extends AppCompatActivity {

    Context ctx = Mother_AHSFormView_Activity.this;

    EditText et_BMI, et_BP, et_BloodGlucoseLevel, et_CholesterolLevel, et_HBLevel, et_Weight, et_Height, et_Diastolic, et_Systolic;
    Spinner spPerformedBy, spBloodGlucose;
    Button btn_submit;


    ImageView iv_editform, iv_receipt;
    String mother_uid, TodayDate, login_useruid, added_on;


    String[][] mData_AHS;
    TextView tv_HBLStatus, tv_CLStatus, tv_BGLStatus, tvBMI_Status, tv_BPStatus;
    String print_servicesName, bill_id;
    String[][] mData_billing;

    ProgressBar pbProgress;
    JSONObject jsonObject;
    Dialog alertDialog;

    String selectedService, selectedRates, print_servicesNameAndRates;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_ahs_form_view);


        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_AHSFormView_Activity.class));

        mother_uid = getIntent().getExtras().getString("u_id");
        added_on = getIntent().getExtras().getString("added_on");
        bill_id = getIntent().getExtras().getString("bill_id");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());

        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;


        } catch (Exception e) {
            Log.d("mahsfv", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_editform = findViewById(R.id.iv_editform);
        iv_receipt = findViewById(R.id.iv_receipt);


        //EditText
        et_Weight = findViewById(R.id.et_Weight);
        et_Height = findViewById(R.id.et_Height);
        et_BMI = findViewById(R.id.et_BMI);
        et_BP = findViewById(R.id.et_BP);
        et_Systolic = findViewById(R.id.et_Systolic);
        et_Diastolic = findViewById(R.id.et_Diastolic);
        et_BloodGlucoseLevel = findViewById(R.id.et_BloodGlucoseLevel);
        et_CholesterolLevel = findViewById(R.id.et_CholesterolLevel);
        et_HBLevel = findViewById(R.id.et_HBLevel);


        //Spinner
        spBloodGlucose = findViewById(R.id.spBloodGlucose);
        spPerformedBy = findViewById(R.id.spPerformedBy);

        //TextView
        tv_HBLStatus = findViewById(R.id.tv_HBLStatus);
        tv_CLStatus = findViewById(R.id.tv_CLStatus);
        tv_BGLStatus = findViewById(R.id.tv_BGLStatus);
        tvBMI_Status = findViewById(R.id.tvBMI_Status);
        tv_BPStatus = findViewById(R.id.tv_BPStatus);


        //Button
        btn_submit = findViewById(R.id.btn_submit);


        //Progress
        pbProgress = findViewById(R.id.pbProgress);


        spinner_data();

        ////////////////////////BloodGlucoseLevel //////////////////
        et_BloodGlucoseLevel.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateBGL();
            }
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        //////////////////////// CholesterolLevel //////////////////
        et_CholesterolLevel.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateCholesLevel();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        //////////////////////// HB Level //////////////////
        et_HBLevel.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateHBLevel();
            }

            @Override
            public void afterTextChanged(Editable s) {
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

        ///////////////////////////////  Systolic  / ////////////////////////////////
        et_Systolic.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateBP();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ///////////////////////////////  Diastolic  / ////////////////////////////////
        et_Diastolic.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateBP();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


        iv_receipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                print_receipt();
            }
        });


        iv_editform.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pbProgress.setVisibility(View.VISIBLE);

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        et_Weight.setEnabled(true);
                        et_Height.setEnabled(true);
                        et_BMI.setEnabled(true);
                        et_Systolic.setEnabled(true);
                        et_Diastolic.setEnabled(true);
                        spBloodGlucose.setEnabled(true);
                        et_BloodGlucoseLevel.setEnabled(true);
                        et_CholesterolLevel.setEnabled(true);
                        et_HBLevel.setEnabled(true);
                        spPerformedBy.setEnabled(true);


                        btn_submit.setVisibility(View.VISIBLE);
                        pbProgress.setVisibility(View.GONE);
                        iv_editform.setVisibility(View.GONE);


                        et_Systolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                        et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));


                    }
                }, 1500);

            }
        });


        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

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

                if (et_Systolic.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Systolic Value", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (et_Diastolic.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Diastolic Value", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spBloodGlucose.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select  Blood Glucose Type", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (et_BloodGlucoseLevel.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Blood Glucose Level", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_CholesterolLevel.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Cholesterol Level", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_HBLevel.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter HB Level", Snackbar.LENGTH_SHORT);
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


                update_data(v);
            }
        });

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

             /*   Log.d("000256", "bill_id: " + mData_billing[i][0]);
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
//                Log.d("0002560", padString(print_servicesNameAndRates,""));
            }
        });

        rl_Print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();


                generateReceipt();

               /* SimpleDateFormat dates = new SimpleDateFormat("dd-MM-yy");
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
                                    "Type: Adult Health Screening$intro$$intro$" +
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

                   // Log.d("000256", "Print Data: " + dataToPrint);

                    Intent intentPrint = new Intent();
                    intentPrint.setAction(Intent.ACTION_SEND);
                    intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
                    intentPrint.setType("text/plain");

                    startActivity(intentPrint);

                } catch (Exception e) {
                    Log.d("000258", "Er: " + e.getMessage());
                }
*/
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
                    "Type: Adult Health Screening\n\n" +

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
        Log.d("0002560", "Spaces: " + spaces);
        Log.d("0002560", "content: " + content.length());
        Log.d("0002560", "price: " + priceF.length());

        content += String.format("%" + String.valueOf(spaces) + "s", priceF);
        return content;


    }


    public void update_data(final View v) {


        alertDialog = new Dialog(ctx);
        LayoutInflater layout = LayoutInflater.from(ctx);
        final View dialogView = layout.inflate(R.layout.loading_dialog_layout, null);

        alertDialog.setContentView(dialogView);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setCancelable(false);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        alertDialog.show();


        try {

            final String updated_added_on = String.valueOf(System.currentTimeMillis());

            SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Calendar c = Calendar.getInstance();
            final String updated_datetime = dates.format(c.getTime());

            if (jsonObject.has("lat")) {
                jsonObject.put("Weight", "" + et_Weight.getText().toString());
                jsonObject.put("Height", "" + et_Height.getText().toString());
                jsonObject.put("Systolic", "" + et_Systolic.getText().toString());
                jsonObject.put("Diastolic", "" + et_Diastolic.getText().toString());
                jsonObject.put("BMIStatus", "" + tvBMI_Status.getText().toString());
                jsonObject.put("BPStatus", "" + tv_BPStatus.getText().toString());
                jsonObject.put("BloodGlucose", "" + String.valueOf(spBloodGlucose.getSelectedItem()));
                jsonObject.put("BloodGlucose_pos", "" + String.valueOf(spBloodGlucose.getSelectedItemPosition() - 1));
                jsonObject.put("BloodGlucoseStatus", "" + tv_BGLStatus.getText().toString());
                jsonObject.put("CholesterolStatus", "" + tv_CLStatus.getText().toString());
                jsonObject.put("HBStatus", "" + tv_HBLStatus.getText().toString());
                jsonObject.put("PerformedBy", "" + String.valueOf(spPerformedBy.getSelectedItem()));
                jsonObject.put("PerformedBy_pos", "" + String.valueOf(spPerformedBy.getSelectedItemPosition() - 1));
                jsonObject.put("Updated_datetime", "" + updated_datetime);
                jsonObject.put("Updated_added_on", "" + updated_added_on);
                jsonObject.put("updated_addedBy", "" + login_useruid);

            }

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    try {

                        String mBp_reading = et_Systolic.getText().toString() + "/" + et_Diastolic.getText().toString();


                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();

                        String update_record = "UPDATE AHS SET " +
                                "bmi='" + et_BMI.getText().toString() + "'," +
                                "blood_pressure='" + mBp_reading + "'," +
                                "blood_glucose_level='" + et_BloodGlucoseLevel.getText().toString() + "'," +
                                "cholesterol_level='" + et_CholesterolLevel.getText().toString() + "'," +
                                "hb_level='" + et_HBLevel.getText().toString() + "'," +
                                "performed_by='" + String.valueOf(spPerformedBy.getSelectedItemPosition() - 1) + "'," +
                                "metadata='" + jsonObject.toString() + "'" +
                                "WHERE member_uid = '" + mother_uid + "' AND added_on = '" + added_on + "' AND bill_id = '" + bill_id + "'";
                        ls.executeNonQuery(update_record);

                        Boolean res = ls.executeNonQuery(update_record);
                        Log.d("000100", "Updated AHS DAta: " + update_record);
                        Log.d("000100", "Query: " + res.toString());

                        if (res == true) {
                            final Snackbar snackbar = Snackbar.make(v, "Data updated successfully", Snackbar.LENGTH_SHORT);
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
                                    alertDialog.dismiss();
                                    finish();


                                }
                            }, 1200);

                        } else {
                            alertDialog.dismiss();
                            final Snackbar snackbar = Snackbar.make(v, "Something wrong.", Snackbar.LENGTH_SHORT);
                            View mySbView = snackbar.getView();
                            mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                            mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                            TextView textView = mySbView.findViewById(com.google.android.material.R.id.snackbar_text);
                            textView.setTextColor(Color.WHITE);
                            textView.setTextSize(15);
                            textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_close_black_24dp, 0);
                            textView.setCompoundDrawablePadding(10);
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                textView.setCompoundDrawableTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                            }
                            snackbar.setDuration(2000);
                            snackbar.show();
                        }

                    } catch (Exception e) {
                        alertDialog.dismiss();
                        Log.d("000654", " Error" + e.getMessage());
                    }
                }
            }, 3000);

        } catch (Exception e) {
            alertDialog.dismiss();
            //  Toast.makeText(ctx, "Error", Toast.LENGTH_SHORT).show();
            Log.d("000654", " Error" + e.getMessage());
        }


    }

    public void spinner_data() {

        ///////////////////////Select spBloodGlucose  ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_referred = ArrayAdapter.createFromResource(this, R.array.array_blood_glucose, android.R.layout.simple_spinner_item);
            adptr_referred.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spBloodGlucose.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_referred,
                            R.layout.sp_title_glucose_type,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));


            spBloodGlucose.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                /*    if (spBloodGlucose.getSelectedItemPosition() > 0)
                    {
                        et_BloodGlucoseLevel.setEnabled(true);
                    }
                    else{
                        et_BloodGlucoseLevel.setEnabled(false);
                    }*/
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
        } catch (Exception e) {
            Log.d("000333", "Error spBloodGlucose:  " + e.getMessage());
        }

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
            Log.d("000200", "Error spPerformedBy:  " + e.getMessage());
        }

      /*  ///////////////////////Select spReferred  ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_referred = ArrayAdapter.createFromResource(this, R.array.array_referred, android.R.layout.simple_spinner_item);
            adptr_referred.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spReferred.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_referred,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));


            spReferred.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (spReferred.getSelectedItemPosition() == 2) {
                        ll_FacilityName.setVisibility(View.VISIBLE);
                    } else {
                        ll_FacilityName.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
        } catch (Exception e) {
            Log.d("mahsfv", "Error spReferred:  " + e.getMessage());
        }


    //////////////////////Select Facility Name  ////////////////////////////////////
        try {

            Utils.setSpinnerFacilityName(ctx, spFacilityName);
            spFacilityName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("mahsfv", "Error spFacilityName:  " + e.getMessage());
        }


        //////////////////////Select Facility Name  ////////////////////////////////////
        try {

            Utils.setSpinnerReferralReason(ctx, spReferralReason);
            spReferralReason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("mahsfv", "Error spReferralReason:  " + e.getMessage());
        }*/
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

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void calculateBP() {

        if (et_Systolic.getText().toString().length() > 0 && et_Diastolic.getText().toString().length() > 0) {

            int systolic = Integer.parseInt(et_Systolic.getText().toString());
            int diastolic = Integer.parseInt(et_Diastolic.getText().toString());

            try {
                if (systolic < 120 && diastolic < 80) {
                    tv_BPStatus.setText("Normal");
                    tv_BPStatus.setTextColor(ctx.getResources().getColor(R.color.green_color));
                    et_Systolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.green_color));
                    et_Diastolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.green_color));
                    et_Systolic.setTextColor(ctx.getResources().getColor(R.color.color_white));
                    et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.color_white));

                    Log.d("000666","IFFF");
                } else   if ((systolic >= 120 && systolic <= 129)&& diastolic < 80) {
                    tv_BPStatus.setText("Elevated");
                    tv_BPStatus.setTextColor(ctx.getResources().getColor(R.color.yellow_txt_color));
                    et_Systolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.yellow_color));
                    et_Diastolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.yellow_color));
                    et_Systolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                    et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));

                    Log.d("000666","ELSE 1");
                } else  if ((systolic >= 130 && systolic <= 139) || (diastolic >=80  && diastolic <=89)) {
                    tv_BPStatus.setText("High Blood Pressure (HTN Stage 1)");
                    tv_BPStatus.setTextColor(ctx.getResources().getColor(R.color.orange_color));

                    et_Systolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.orange_color));
                    et_Diastolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.orange_color));
                    et_Systolic.setTextColor(ctx.getResources().getColor(R.color.color_white));
                    et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.color_white));

                    Log.d("000666","ELSE 2");
                }
                else    if ((systolic >= 140 && systolic <= 179) || (diastolic >=90  && diastolic <=119)) {
                    tv_BPStatus.setText("High Blood Pressure (HTN Stage 2)");
                    tv_BPStatus.setTextColor(ctx.getResources().getColor(R.color.light_red_color));

                    et_Systolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.light_red_color));
                    et_Diastolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.light_red_color));
                    et_Systolic.setTextColor(ctx.getResources().getColor(R.color.color_white));
                    et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.color_white));


                    Log.d("000666","ELSE 3");
                }

                else    if (systolic >= 180  && diastolic >=120) {
                    tv_BPStatus.setText("Hypertension Crisis");
                    tv_BPStatus.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));
                    et_Systolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                    et_Diastolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                    et_Systolic.setTextColor(ctx.getResources().getColor(R.color.color_white));
                    et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.color_white));

                    Log.d("000666","ELSE 4");
                }
                else {
                    tv_BPStatus.setText("");
                    et_Systolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                    et_Diastolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                    et_Systolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                    et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));

                }
            } catch (Exception e) {
                tv_BPStatus.setText("");
                et_Systolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                et_Diastolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                et_Systolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                Log.d("000666", "BP  Error: " + e.getMessage());
            }

        }else{
            tv_BPStatus.setText("");
            et_Systolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
            et_Diastolic.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
            et_Systolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
            et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void calculateBGL() {

        try {
            float bgl = Float.valueOf(et_BloodGlucoseLevel.getText().toString());
            if (spBloodGlucose.getSelectedItemPosition() == 1) {
                if (bgl >= 80 && bgl <= 99) {
                    tv_BGLStatus.setText("Non-Diabetic");
                    tv_BGLStatus.setTextColor(ctx.getResources().getColor(R.color.green_color));

                    et_BloodGlucoseLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.green_color));
                    et_BloodGlucoseLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));

                } else if (bgl >= 80 && bgl <= 130) {
                    tv_BGLStatus.setText("Type 1 & Type 2 Adult");
                    tv_BGLStatus.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));

                    et_BloodGlucoseLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                    et_BloodGlucoseLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));
                }
            } else if (spBloodGlucose.getSelectedItemPosition() == 2) {
                if (bgl >= 80 && bgl <= 99) {
                    tv_BGLStatus.setText("Non-Diabetic");
                    tv_BGLStatus.setTextColor(ctx.getResources().getColor(R.color.green_color));
                    et_BloodGlucoseLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.green_color));
                    et_BloodGlucoseLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));

                } else if (bgl >= 80 && bgl <= 130) {
                    tv_BGLStatus.setText("Type 1 & Type 2 Adult");
                    tv_BGLStatus.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));

                    et_BloodGlucoseLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                    et_BloodGlucoseLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));

                }
            } else if (spBloodGlucose.getSelectedItemPosition() == 3) {
                if (bgl >= 80 && bgl <= 140) {
                    tv_BGLStatus.setText("Non-Diabetic");
                    tv_BGLStatus.setTextColor(ctx.getResources().getColor(R.color.green_color));

                    et_BloodGlucoseLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.green_color));
                    et_BloodGlucoseLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));
                } else if (bgl >= 80 && bgl <= 180) {
                    tv_BGLStatus.setText("Type 1 & Type 2 Adult");
                    tv_BGLStatus.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));

                    et_BloodGlucoseLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                    et_BloodGlucoseLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));
                }
            } else {
                tv_BGLStatus.setText("");
                et_BloodGlucoseLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                et_BloodGlucoseLevel.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
            }
        } catch (Exception e) {
            tv_BGLStatus.setText("");
            et_BloodGlucoseLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
            et_BloodGlucoseLevel.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
            Log.d("000333", "BG Error: " + e.getMessage());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void calculateCholesLevel() {
        try {
            if (Integer.parseInt(et_CholesterolLevel.getText().toString()) < 200) {
                tv_CLStatus.setText("Normal");
                tv_CLStatus.setTextColor(ctx.getResources().getColor(R.color.green_color));
                et_CholesterolLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.green_color));
                et_CholesterolLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));

            } else if (Integer.parseInt(et_CholesterolLevel.getText().toString()) >= 200 && Integer.parseInt(et_CholesterolLevel.getText().toString()) <= 239) {
                tv_CLStatus.setText("Borderline");
                tv_CLStatus.setTextColor(ctx.getResources().getColor(R.color.orange_color));

                et_CholesterolLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.orange_color));
                et_CholesterolLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));


            } else if (Integer.parseInt(et_CholesterolLevel.getText().toString()) >= 240) {
                tv_CLStatus.setText("High");
                tv_CLStatus.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));

                et_CholesterolLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                et_CholesterolLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));

            } else {
                tv_CLStatus.setText("");
                et_CholesterolLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                et_CholesterolLevel.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
            }
        } catch (Exception e) {
            tv_CLStatus.setText("");
            et_CholesterolLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
            et_CholesterolLevel.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
            Log.d("000333", "Choles Lev Error: " + e.getMessage());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void calculateHBLevel() {
        try {
            float hbLevel = Float.parseFloat(et_HBLevel.getText().toString());
            if (hbLevel >= 11.1 && hbLevel <= 14.5) {
                tv_HBLStatus.setText("Normal");
                tv_HBLStatus.setTextColor(ctx.getResources().getColor(R.color.green_color));

                et_HBLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.green_color));
                et_HBLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));

            } else if (hbLevel < 11.1) {
                tv_HBLStatus.setText("Abnormal");
                tv_HBLStatus.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));

                et_HBLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                et_HBLevel.setTextColor(ctx.getResources().getColor(R.color.color_white));

            } else {
                tv_HBLStatus.setText("");
                et_HBLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
                et_HBLevel.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
            }
        } catch (Exception e) {
            tv_HBLStatus.setText("");

            et_HBLevel.setBackgroundTintList(ctx.getResources().getColorStateList(R.color.edittext_background_color));
            et_HBLevel.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
            Log.d("000333", "HB Lev Error: " + e.getMessage());
        }
    }


    @Override
    protected void onResume() {
        super.onResume();

        try {

            Lister ls = new Lister(Mother_AHSFormView_Activity.this);
            ls.createAndOpenDB();

            mData_AHS = ls.executeReader("Select bmi,blood_pressure,blood_glucose_level,cholesterol_level, hb_level,performed_by,metadata,record_date from AHS where member_uid = '" + mother_uid + "' and added_on = '" + added_on + "'");
            Log.d("000200", "Mother AHS Data LEN: " + String.valueOf(mData_AHS.length));
            Log.d("000200", "Mother AHS BMI: " + mData_AHS[0][0]);
            Log.d("000200", "Mother AHS BloodPressure: " + mData_AHS[0][1]);
            Log.d("000200", "Mother AHS BloodGlucoseLevel: " + mData_AHS[0][2]);
            Log.d("000200", "Mother AHS CholesterolLevel: " + mData_AHS[0][3]);
            Log.d("000200", "Mother AHS HBLevel: " + mData_AHS[0][4]);
            Log.d("000200", "Mother AHS performed_by: " + mData_AHS[0][5]);


            if (mData_AHS[0][7].equalsIgnoreCase(TodayDate)) {
            } else {
                Toast.makeText(ctx, "Form edit date has been expired.", Toast.LENGTH_SHORT).show();
                iv_editform.setVisibility(View.GONE);
            }


            jsonObject = new JSONObject(mData_AHS[0][6]);


            et_Height.setEnabled(false);
            et_Weight.setEnabled(false);
            et_BMI.setEnabled(false);
            et_BP.setEnabled(false);
            et_Systolic.setEnabled(false);
            et_Diastolic.setEnabled(false);
            et_BloodGlucoseLevel.setEnabled(false);
            et_CholesterolLevel.setEnabled(false);
            et_HBLevel.setEnabled(false);

            spBloodGlucose.setEnabled(false);
            spPerformedBy.setEnabled(false);

            et_Weight.setHintTextColor(ctx.getResources().getColor(R.color.grey_color));
            et_Height.setHintTextColor(ctx.getResources().getColor(R.color.grey_color));
            et_Systolic.setTextColor(ctx.getResources().getColor(R.color.grey_color));
            et_Diastolic.setTextColor(ctx.getResources().getColor(R.color.grey_color));

            if (mData_AHS[0][0].isEmpty()) {
                et_BMI.setText("-");
            } else {
                et_Weight.setText(jsonObject.getString("Weight"));
                et_Height.setText(jsonObject.getString("Height"));
                et_BMI.setText(mData_AHS[0][0]);
            }

            /*try {
                if (jsonObject.has("BMIStatus"))
                    if (jsonObject.getString("BMIStatus").equalsIgnoreCase("Under Weight")) {
                        tvBMI_Status.setText(jsonObject.getString("BMIStatus"));
                        tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.light_blue_color));
                        et_BMI.setTextColor(ctx.getResources().getColor(R.color.light_blue_color));
                        Log.d("000333", "IFFFFFFFFFFFF: ");
                    } else if (jsonObject.getString("BMIStatus").equalsIgnoreCase("Normal Weight")) {
                        tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.green_color));
                        et_BMI.setTextColor(ctx.getResources().getColor(R.color.green_color));
                        tvBMI_Status.setText(jsonObject.getString("BMIStatus"));
                        Log.d("000333", "ELSE IFFFFFFF 1 : ");
                    } else if (jsonObject.getString("BMIStatus").equalsIgnoreCase("Over Weight")) {

                        tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.orange_color));
                        et_BMI.setTextColor(ctx.getResources().getColor(R.color.orange_color));
                        tvBMI_Status.setText(jsonObject.getString("BMIStatus"));
                        Log.d("000333", "ELSE IFFFFFFF 2 : ");
                    } else if (jsonObject.getString("BMIStatus").equalsIgnoreCase("Obesity")) {

                        tvBMI_Status.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));
                        et_BMI.setTextColor(ctx.getResources().getColor(R.color.graph_red_color));
                        tvBMI_Status.setText(jsonObject.getString("BMIStatus"));
                        Log.d("000333", "ELSE IFFFFFFF 3 : ");
                    } else {
                        et_BMI.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                        Log.d("000333", "ELSE  : ");
                    }
            } catch (Exception e) {
            }*/

            et_Systolic.setText(jsonObject.getString("Systolic"));
            et_Diastolic.setText(jsonObject.getString("Diastolic"));


            try {
                if (jsonObject.has("BloodGlucoseStatus")) {
                    tv_BGLStatus.setText(jsonObject.getString("BloodGlucoseStatus"));
                    tv_CLStatus.setText(jsonObject.getString("CholesterolStatus"));
                    tv_HBLStatus.setText(jsonObject.getString("HBStatus"));
                } else {
                }

            } catch (Exception e) {
            }


            if (jsonObject.has("BPStatus")) {
                tv_BPStatus.setText(jsonObject.getString("BPStatus"));
            }
            if (jsonObject.has("BloodGlucose")) {
                spBloodGlucose.setSelection(Integer.parseInt(jsonObject.getString("BloodGlucose_pos")) + 1);
            }
            if (mData_AHS[0][2].isEmpty()) {
                et_BloodGlucoseLevel.setText("-");
            } else {
                et_BloodGlucoseLevel.setText(mData_AHS[0][2]);
            }

            if (mData_AHS[0][3].isEmpty()) {
                et_CholesterolLevel.setText("-");
            } else {
                et_CholesterolLevel.setText(mData_AHS[0][3]);
            }

            if (mData_AHS[0][4].isEmpty()) {
                et_HBLevel.setText("-");
            } else {
                et_HBLevel.setText(mData_AHS[0][4]);
            }


            try {
                spPerformedBy.setSelection(Integer.parseInt(mData_AHS[0][5]) + 1);
            }catch (Exception e)
            {}
        /*    ////////////////////////////////////// spPerformedBy ////////////////
            try {
                int mPos = 0;
                for (int i = 0; i < Utils.performedBy.length; i++) {
                    Log.d("000100", "LLOOOOOOOOOOOP: " + i);
                    Log.d("000100", "ArrayPerformBy: " + Utils.performedBy[i]);
                    if (Utils.performedBy[i].trim().equals(mData_AHS[0][5].trim())) {
                        Log.d("000100", Utils.performedBy[i] + "   ====   " + mData_AHS[0][5]);
                        Log.d("000100", "loop value: " + i);

                        mPos = i;
                        spPerformedBy.setSelection(mPos + 1);
                    } else {
                        Log.d("000100", "PerformedBy NOT Match !!!: ");
                    }
                }

            } catch (Exception e) {
                Log.d("000100", "PerformedBy Err: " + e.getMessage());
            }*/

        } catch (Exception e) {
            Log.d("000222", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

}
