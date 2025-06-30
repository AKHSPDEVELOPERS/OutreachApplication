package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring;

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
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildSHSActivities.Child_SHSRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;


public class Child_GrowthMonitorForm_Activity extends Activity {

    Context ctx = Child_GrowthMonitorForm_Activity.this;

    Spinner spExBreastFeeding, spStunted, spNutritional, spAssessmentOutcome;
    Button btn_submit;

    EditText et_Weight, et_Height;

    ImageView iv_home, iv_receipt;

    String child_uid, TodayDate, login_useruid, bill_id, dateOfBirth, gender ;

    Lister ls;

    String[][] mData_billing;

    String selectedService, selectedRates, print_servicesNameAndRates;

    JSONObject jsonObject;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_growth_monitor_form);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_GrowthMonitorForm_Activity.class));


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
            // Log.d("000666", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000666", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_home = findViewById(R.id.iv_home);
        iv_receipt = findViewById(R.id.iv_receipt);


        spExBreastFeeding = findViewById(R.id.spExBreastFeeding);
        et_Height = findViewById(R.id.et_Height);
        et_Weight = findViewById(R.id.et_Weight);

        //Button
        btn_submit = findViewById(R.id.btn_submit);


        spStunted = findViewById(R.id.spStunted);
        spNutritional = findViewById(R.id.spNutritional);
        spAssessmentOutcome = findViewById(R.id.spAssessmentOutcome);
        //spAssessmentOutcome.setEnabled(false);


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

        iv_receipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                print_receipt();
            }
        });


        et_Weight.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                triggerZScoreCalculation(); // safe method call
            }
        });

        et_Height.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                triggerZScoreCalculation(); // safe method call
            }
        });


        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {


                if (et_Height.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Height", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (et_Weight.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Weight", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (spExBreastFeeding.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Exclusive Breast Feeding", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (spStunted.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Stunted", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (spNutritional.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Nutritional Status", Snackbar.LENGTH_SHORT);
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
                    jobj.put("BillId", "" + bill_id);
                    jobj.put("Weight", "" + et_Weight.getText().toString());
                    jobj.put("Height", "" + et_Height.getText().toString());
                    jobj.put("AssessmentOutcome", "" + spAssessmentOutcome.getSelectedItem().toString());
                    jobj.put("AssessmentOutcome_pos", "" + String.valueOf(spAssessmentOutcome.getSelectedItemPosition() - 1));
                    jobj.put("ExclusiveBreastFeeding", "" + spExBreastFeeding.getSelectedItem().toString());
                    jobj.put("ExclusiveBreastFeeding_pos", "" + String.valueOf(spExBreastFeeding.getSelectedItemPosition() - 1));
                    jobj.put("Stunted", "" + spStunted.getSelectedItem().toString());
                    jobj.put("Stunted_pos", "" + String.valueOf(spStunted.getSelectedItemPosition() - 1));
                    jobj.put("Nutritional", "" + spNutritional.getSelectedItem().toString());
                    jobj.put("Nutritional_pos", "" + String.valueOf(spNutritional.getSelectedItemPosition() - 1));
                    jobj.put("AddedOn", "" + added_on);
                    jobj.put("Datetime", "" + datetime);
                    jobj.put("AddedBy", "" + login_useruid);

                    String ans1 = "insert into GROWTH_MONITORING (member_uid, bill_id, weight, height, exclusive_breast_feeding, metadata, record_date, added_on,is_synced,added_by,is_disable)" +
                            "values" +
                            "(" +
                            "'" + child_uid + "'," +
                            "'" + bill_id + "'," +
                            "'" + et_Weight.getText().toString() + "'," +
                            "'" + et_Height.getText().toString() + "'," +
                            "'" + String.valueOf(spExBreastFeeding.getSelectedItemPosition() - 1) + "'," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + added_on + "'," +
                            "'0'," +
                            "'" + login_useruid + "'," +
                            "'0'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000666", "Query: " + ans1);
                    //  Log.d("000666", "GM Data: " + res.toString());


                    if (res.toString().equalsIgnoreCase("true")) {
                        final Snackbar snackbar = Snackbar.make(v, "Growth Monitoring added successfully", Snackbar.LENGTH_SHORT);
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
                            // pbProgress_card.setVisibility(View.GONE);
                            Intent intent = new Intent(ctx, Child_GrowthMonitorRecordList_Activity.class);
                            intent.putExtra("u_id", child_uid);
                            startActivity(intent);

                        }
                    }, 1200);
                } catch (Exception e) {
                    //    pbProgress_card.setVisibility(View.GONE);
                    Log.d("000666", "Growth Monitoring Err: " + e.getMessage());
                    Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void triggerZScoreCalculation() {
        String height = et_Height.getText().toString().trim();
        String weight = et_Weight.getText().toString().trim();

        if (!height.isEmpty() && !weight.isEmpty()) {
            try {
                double h = Double.parseDouble(height);
                double w = Double.parseDouble(weight);

                // Only proceed if values are positive
                if (h > 0 && w > 0) {
                    calcLW(height, weight);
                }
            } catch (NumberFormatException e) {
                // Optionally handle invalid number format
            }
        }
    }
    public void calcLW(String heightInput, String weightInput) {

        try {
            Log.d("calcLW", "---------------> LENGTH TO WEIGHT <-------------------");

            // Step 1: Parse original yyyy-MM-dd format
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date dobDate = isoFormat.parse(dateOfBirth);
            Date todayDate = isoFormat.parse(TodayDate);

            // Step 2: Convert to dd-MM-yyyy (for display only if needed)
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            String formattedDob = displayFormat.format(dobDate);
            String formattedToday = displayFormat.format(todayDate);

            Log.d("calcLW", "DOB (dd-MM-yyyy): " + formattedDob);
            Log.d("calcLW", "Today (dd-MM-yyyy): " + formattedToday);

            // Step 3: Calculate difference in days
            long diffInMillis = todayDate.getTime() - dobDate.getTime();
            int days = (int) TimeUnit.MILLISECONDS.toDays(diffInMillis);
            Log.d("calcLW", "Days between DOB and Visit: " + days);

            int genderSelected = gender.equals("1") ? 1 : 2;
            Log.d("calcLW", "GENDER: " + genderSelected);

            String jsonString = loadJSONFromAsset("zScore_LW.json");
            JSONArray jsonArray = new JSONArray(jsonString);

            double height = Double.parseDouble(heightInput);
            double weight = Double.parseDouble(weightInput);

            String category = (days >= 0 && days <= 730) ? "WL" : "WH";

            if (category.equals("WL")) {
                Log.d("calcLW", "DAYS BETWEEN 0 TO 730  ITS RECUMBENT CHILD!!!!!!");
            } else {
                Log.d("calcLW", "ELSE DAYS GREATER THAN 730  ITS STANDARD CHILD!!!!!!");
            }

            double zScore = -1;
            boolean found = false;

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject entry = jsonArray.getJSONObject(i);

                if (entry.getString("cat").equals(category) &&
                        entry.getString("measure").equals(String.valueOf(height)) &&
                        entry.getInt("sex") == genderSelected) {

                    double l = entry.getDouble("l");
                    double m = entry.getDouble("m");
                    double s = entry.getDouble("s");

                    Log.d("calcLW", "l: " + l + ", m: " + m + ", s: " + s);

                    zScore = calZScore(weight, l, m, s);
                    Log.d("calcLW", "ZScore of LW ---- " + zScore);


                    if (zScore < -3) {
                        Log.d("calcLW", "SAM");
                        spAssessmentOutcome.setSelection(1);

                    } else if (zScore > -3 && zScore < -2) {
                        Log.d("calcLW", "MAM");
                        spAssessmentOutcome.setSelection(2);

                    } else {
                        Log.d("calcLW", "Normal Growth");
                        spAssessmentOutcome.setSelection(3);
                    }
                    found = true;
                    break;
                }
            }

            if (!found) {
                Log.d("calcLW", "Z-Score Data Not Found");
                spAssessmentOutcome.setSelection(0);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.d("calcLW", "Error in Calculation: " + e.getMessage());
        }
    }
    public double calZScore(double y, double l, double m, double s) {
        double zIndex = (Math.pow(y / m, l) - 1) / (s * l);
        double zScore;

        double sd3Pos = calSD(3, l, m, s);
        double sd3Neg = calSD(-3, l, m, s);
        double sd23Pos = sd3Pos - calSD(2, l, m, s);
        double sd23Neg = calSD(-2, l, m, s) - sd3Neg;

        if (zIndex >= -3 && zIndex <= 3) {
            zScore = zIndex;
        } else if (zIndex > 3) {
            zScore = 3 + ((y - sd3Pos) / sd23Pos);
        } else {
            zScore = -3 + ((y - sd3Neg) / sd23Neg);
        }

        return zScore;
    }
    public double calSD(int num, double l, double m, double s) {
        double step1 = 1 + (l * s * num);
        double step2;
        double sd;

        if (step1 < 0) {
            step2 = Math.pow(Math.abs(step1), 1.0 / l);
            sd = m * step2 * -1;
        } else {
            step2 = Math.pow(step1, 1.0 / l);
            sd = m * step2;
        }

        return sd;
    }
    public String loadJSONFromAsset(String fileName) {
        try (InputStream is = ctx.getAssets().open(fileName)) {
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            return new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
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

            String dataToPrint = "<BAF>" +
                    "Date: " + bill_date + "                    Time: " + bill_time + "\n\n" +
                    "               Outreach Application\n\n" +

                    // Bill Details
                    "Bill#: " + bill_id + "\n" +
                    "MR Number: " + mData_billing[0][7] + "\n" +
                    "Patient Name: " + mData_billing[0][6] + "\n" +
                    "DOB: " + mData_billing[0][8] + "\n\n" +
                    "Type: Growth Monitoring\n\n" +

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
    private void spinner_data() {


        //////////////////////Select spExclusive Breast Feeding  ////////////////////////////////////
        try {
            final ArrayAdapter<CharSequence> adptr_exbf = ArrayAdapter.createFromResource(this, R.array.array_exclusive_breast_feeding, android.R.layout.simple_spinner_item);
            adptr_exbf.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spExBreastFeeding.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_exbf,
                            R.layout.sp_title_referred,
                            this)
            );


            spExBreastFeeding.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000666", "Error spReferBy:  " + e.getMessage());
        }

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


        ///////////////////////Select SpNutritional  ////////////////////////////////////
        try {
            final ArrayAdapter<CharSequence> adptr_nutritional = ArrayAdapter.createFromResource(this, R.array.array_nutritional, android.R.layout.simple_spinner_item);
            adptr_nutritional.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spNutritional.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_nutritional,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));

            spNutritional.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } catch (Exception e) {
            Log.d("000333", "Error spNutritional:  " + e.getMessage());
        }

        ///////////////////////Select SpAssessment Outcome  ////////////////////////////////////
        try {
            final ArrayAdapter<CharSequence> adpt_assessment_outcome = ArrayAdapter.createFromResource(this, R.array.array_assessment_outcome, android.R.layout.simple_spinner_item);
            adpt_assessment_outcome.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spAssessmentOutcome.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adpt_assessment_outcome,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));

            spAssessmentOutcome.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } catch (Exception e) {
            Log.d("000333", "Error spNutritional:  " + e.getMessage());
        }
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

        String[][] mData = ls.executeReader("SELECT dob, gender from REGISTRATION" +
                " where member_uid='" + child_uid + "'");
        Log.d("000256", "Length: " + mData.length);

        if (mData.length > 0) {
            dateOfBirth = mData[0][0];
            gender = mData[0][1];

            Log.d("000256", "Date of Birth: " + dateOfBirth);
            Log.d("000256", "Gender: " + gender);
            Log.d("000256", "TodayDate: " + TodayDate);
        }

    }

    @Override
    public void onBackPressed() {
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
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.child_growth_monitor), "Services deleted successfully", Snackbar.LENGTH_SHORT);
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
                                Intent intent = new Intent(ctx, Child_GrowthMonitorRecordList_Activity.class);
                                intent.putExtra("u_id", child_uid);
                                startActivity(intent);

                            }
                        }, 1200);
                    } else {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.child_growth_monitor), "Something wrong", Snackbar.LENGTH_SHORT);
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
                    Log.d("000444", "DELETED Err: " + e.getMessage());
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
