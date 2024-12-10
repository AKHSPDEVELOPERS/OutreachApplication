package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherOPDActivities;

import android.app.Activity;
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
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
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
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.rey.material.widget.CheckBox;


import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Mother_OPDFormView_Activity extends Activity {

    Context ctx = Mother_OPDFormView_Activity.this;

    EditText et_PatientCondition, et_TreatmentGiven, et_Morbidity;
    Spinner spPerformedBy;
    Button btn_submit;
    LinearLayout ll_FacilityName;
    ImageView iv_editform, iv_receipt;


    String mother_uid, TodayDate, login_useruid, added_on;
    double latitude;
    double longitude;

    ListView lv;
    SearchView searchView;
    ArrayAdapter<String> adapter;
    ArrayList<String> arrayList_PreviewMorbidity;
    ArrayList<String> arrayList_SelectedMorbidity;
    String[][] mData_search, mData_OPD;
    TextView tvCancel, tvRecord;
    String morbidity="", print_servicesName, bill_id;
    String[][] mData_billing;
    ProgressBar pbProgress;
    JSONObject jsonObject;
    Dialog alertDialog;

    String selectedService, selectedRates, print_servicesNameAndRates;

    CheckBox cb_No, cb_Yes;
    RelativeLayout rl_CBE;
    EditText et_CBEReason;
    String cbe_status = "-1";

    LinearLayout ll_PatientComplain,ll_TreatmentGiven,ll_Morbidity;


    private ArrayList<String> selectedMorbidity_arrayList = new ArrayList<>();  // To store selected items

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_opd_form_view);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_OPDFormView_Activity.class));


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
            //Log.d("mopdfv", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("mopdfv", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_editform = findViewById(R.id.iv_editform);
        iv_receipt = findViewById(R.id.iv_receipt);


        //EditText
        et_PatientCondition = findViewById(R.id.et_PatientCondition);
        et_TreatmentGiven = findViewById(R.id.et_TreatmentGiven);
        et_Morbidity = findViewById(R.id.et_Morbidity);


        //Spinner
        spPerformedBy = findViewById(R.id.spPerformedBy);

        //Button
        btn_submit = findViewById(R.id.btn_submit);


        //pbProgress
        pbProgress = findViewById(R.id.pbProgress);

        //Relative Layout
        rl_CBE = findViewById(R.id.rl_CBE);



        //LinearLayout
        ll_PatientComplain = findViewById(R.id.ll_PatientComplain);
        ll_TreatmentGiven = findViewById(R.id.ll_TreatmentGiven);
        ll_Morbidity = findViewById(R.id.ll_Morbidity);


        //Edittext
        et_CBEReason = findViewById(R.id.et_CBEReason);

        //Checkbox
        cb_Yes = findViewById(R.id.cb_Yes);
        cb_No = findViewById(R.id.cb_No);


        spinner_data();


        //checkbox

        cb_Yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (cb_Yes.isChecked()) {
                    cbe_status = "1";
                  //  et_CBEReason.setVisibility(View.VISIBLE);
                    Log.d("000987", "IF ELSE: ");
                }
                cb_No.setChecked(false);

                Log.d("000987", "CBE Status: " + cbe_status);
            }
        });

        cb_No.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cb_No.isChecked()) {
                    cbe_status = "0";
                 //   et_CBEReason.setVisibility(View.GONE);
                }
                cb_Yes.setChecked(false);

                Log.d("000987", "CBE Status: " + cbe_status);
            }
        });


        iv_receipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                print_receipt();
            }
        });

        et_Morbidity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //DialogMorbidity();
                openMorbidityDialog();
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

                        et_PatientCondition.setEnabled(true);
                        et_TreatmentGiven.setEnabled(true);
                        et_Morbidity.setEnabled(true);

                        spPerformedBy.setEnabled(true);

                        try {

                            if (mData_OPD[0][6].equalsIgnoreCase("0")) {
                                Log.d("000444", "IF: ");

                                if ( jsonObject.getString("CBEStatus").equalsIgnoreCase("1"))
                                {
                                    cb_Yes.setEnabled(true);
                                    cb_No.setEnabled(true);
                                }
                                else    if ( jsonObject.getString("CBEStatus").equalsIgnoreCase("0"))
                                {
                                    cb_Yes.setEnabled(true);
                                    cb_No.setEnabled(true);
                                }
                              else {
                                    //et_CBEReason.setEnabled(false);
                                    cb_Yes.setEnabled(false);
                                    cb_No.setEnabled(false);
                                }

                            } else {
                                Log.d("000444", "ELSE: ");
                            }

                        } catch (Exception e) {
                            Log.d("000444", "CBE Err: " + e.getMessage());
                        }

                        btn_submit.setVisibility(View.VISIBLE);
                        pbProgress.setVisibility(View.GONE);
                        iv_editform.setVisibility(View.GONE);


                    }
                }, 1500);


            }
        });


        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//
//                InputMethodManager inputMethodManager = (InputMethodManager) getApplicationContext().getSystemService(Activity.INPUT_METHOD_SERVICE);
//                inputMethodManager.hideSoftInputFromWindow(Mother_OPDFormView_Activity.this.getCurrentFocus().getWindowToken(), 0);


                try {
                    if (mData_OPD[0][6].equalsIgnoreCase("0") && (jsonObject.getString("CBEStatus").equalsIgnoreCase("1") || jsonObject.getString("CBEStatus").equalsIgnoreCase("0")))
                    {
                        if (!cb_Yes.isChecked() && !cb_No.isChecked()) {
                            final Snackbar snackbar = Snackbar.make(v, "Please select the CBE checkbox", Snackbar.LENGTH_SHORT);
                            snackbar.setDuration(2000);
                            snackbar.show();
                            return;
                        }
                    }
                    else{
                        if (et_PatientCondition.getText().toString().isEmpty()) {
                            final Snackbar snackbar = Snackbar.make(v, "Please Enter Patient Complain", Snackbar.LENGTH_SHORT);
                            snackbar.setDuration(2000);
                            snackbar.show();
                            return;
                        }

                        if (et_TreatmentGiven.getText().toString().isEmpty()) {
                            final Snackbar snackbar = Snackbar.make(v, "Please Enter Treatment Given", Snackbar.LENGTH_SHORT);
                            snackbar.setDuration(2000);
                            snackbar.show();
                            return;
                        }

                        if (et_Morbidity.getText().toString().isEmpty()) {
                            final Snackbar snackbar = Snackbar.make(v, "Please Select Morbidity", Snackbar.LENGTH_SHORT);
                            snackbar.setDuration(2000);
                            snackbar.show();
                            return;
                        }

                    }
                } catch (JSONException e) {
                    e.printStackTrace();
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

              /*  Log.d("000256", "bill_id: " + mData_billing[i][0]);
                Log.d("000256", "type: " + mData_billing[i][1]);
                Log.d("000256", "service_name: " + mData_billing[i][2]);
                Log.d("000256", "performed_by: " + mData_billing[i][3]);
                Log.d("000256", "total: " + mData_billing[i][4]);
                Log.d("000256", "NAME: " + mData_billing[0][6]);
                Log.d("000256", "MRNumber: " + mData_billing[0][7]);
                Log.d("000256", "DOB: " + mData_billing[0][8]);
                Log.d("000256", "Ser_Rates: " + mData_billing[i][9]);
*/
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
                                    "Type: Patient Visit$intro$$intro$" +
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

                    //Log.d("000256", "Print Data: " + dataToPrint);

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
                    "Type: Patient Visit\n\n" +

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
                jsonObject.put("Morbidity", "" + morbidity.toString());
                jsonObject.put("MorbidityList", "" + selectedMorbidity_arrayList.toString());
                jsonObject.put("CBEStatus", "" + cbe_status);
               // jsonObject.put("CBEReason", "" + et_CBEReason.getText().toString());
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
                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();

                        String update_record = "UPDATE OPD SET " +
                                "patient_condition='" + et_PatientCondition.getText().toString() + "'," +
                                "treatment_given='" + et_TreatmentGiven.getText().toString() + "'," +
                                "morbidity='" + morbidity.toString() + "'," +
                                "performed_by='" + String.valueOf(spPerformedBy.getSelectedItemPosition() - 1) + "'," +
                                "metadata='" + jsonObject.toString() + "'" +
                                "WHERE member_uid = '" + mother_uid + "' AND added_on = '" + added_on + "' AND bill_id = '" + bill_id + "'";
                        ls.executeNonQuery(update_record);

                        Boolean res = ls.executeNonQuery(update_record);
                        Log.d("000654", "Updated OPD DAta: " + update_record);
                       // Log.d("000654", "Query: " + res.toString());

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


    private void spinner_data() {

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
            Log.d("000444", "Error spPerformedBy:  " + e.getMessage());
        }

    }

    private void DialogMorbidity() {

       /* dialog = new Dialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_morbidity, null);*/

        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.dialog_morbidity, null);

         AlertDialog alertD = new AlertDialog.Builder(this).create();
        alertD.setView(view);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();

        lv = (ListView) view.findViewById(R.id.lv);
        lv.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        searchView = (SearchView) view.findViewById(R.id.ivSerach);

        TextView tvDone = (TextView) view.findViewById(R.id.tvDone);
        tvCancel = (TextView) view.findViewById(R.id.tvCancel);
        tvRecord = (TextView) view.findViewById(R.id.tvRecord);

        // searchView.onActionViewExpanded();
        searchView.setQueryHint("Search Morbidity Name");


        arrayList_PreviewMorbidity = new ArrayList<>();
        arrayList_SelectedMorbidity = new ArrayList<>();

        arrayList_PreviewMorbidity.clear();
        arrayList_SelectedMorbidity.clear();

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_multiple_choice, arrayList_SelectedMorbidity);
        lv.setAdapter(adapter);


        try {
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            mData_search = ls.executeReader("Select name,type from DIC_DISEASES ORDER BY UPPER(name)");
            Log.d("000444", "Morbidity Data LEN: " + mData_search.length);

            for (int i = 0; i < mData_search.length; i++) {

                arrayList_SelectedMorbidity.add(mData_search[i][0] + " - " + mData_search[i][1]);
                Log.d("000444", "Morbidity Data: " + mData_search[i][0]);
            }

            adapter.notifyDataSetChanged();

            /*String[] morbidty = (String[]) arrayList.toArray(new String[0]);
            adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, morbidty);
            lv.setAdapter(adapter);*/


        } catch (Exception e) {
            Log.d("000444", "Exception spMorbidity:  " + e.getMessage());
        }

        Log.d("000897", "ArrayList: " + arrayList_PreviewMorbidity.toString());
        Log.d("000897", "Array Size: " + arrayList_PreviewMorbidity.size());


        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // selected item
                String selectedItem = ((TextView) view).getText().toString().split("@")[0];
                Log.d("000897", "Seletcd: " + selectedItem);

                try {
                    // if (arrayList_PreviewServices.contains(selectedItem)) {
                    if (arrayList_PreviewMorbidity.toString().contains(selectedItem)) {
                        arrayList_PreviewMorbidity.remove(selectedItem);     //remove deselected item from the list of selected items
                        Log.d("000897", "ArrayList: " + arrayList_PreviewMorbidity.toString());
                        Log.d("000897", "IF Array Size: " + arrayList_PreviewMorbidity.size());

                    } else {

                        arrayList_PreviewMorbidity.add(selectedItem); //add selected item to the list of selected items

                        Log.d("000897", "ArrayList: " + arrayList_PreviewMorbidity.toString());
                        Log.d("000897", "ELSE Array Size: " + arrayList_PreviewMorbidity.size());
                    }

                } catch (Exception e) {
                    Log.d("000897", "Exception :  " + e.getMessage());
                }
            }
        });

        tvDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (arrayList_PreviewMorbidity.isEmpty()) {
                    Toast.makeText(ctx, "Please Select Morbidity.", Toast.LENGTH_SHORT).show();
                    return;
                }
                String selItems = morbidity;
                for (String item : arrayList_PreviewMorbidity) {

                    selItems += "\n" + "- " + item;
                    morbidity += "," + item;
                  /*  if (selItems == "") {
                        selItems = "- " + item;
                        morbidity = item;

                    } else {
                        selItems += "\n" + "- " + item;
                        morbidity += "," + item;

                    }*/
                }
                et_Morbidity.setText(selItems);
                alertD.dismiss();

            }
        });

        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertD.dismiss();
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {

                return false;
            }

            @Override
            public boolean onQueryTextChange(String query) {
                globalSearchQuery(query);

             /*   if (arrayList.contains(query)) {
                    adapter.getFilter().filter(query);
                    Log.d("000444", "IF :  " + query);
                } else {
                    Log.d("000444", "ELSE :  ");
                    // Toast.makeText(Child_OPDForm_Activity.this, "No Match found", Toast.LENGTH_LONG).show();
                }*/
                return false;
            }
        });

    }

    private void globalSearchQuery(String query) {

        arrayList_SelectedMorbidity.clear();

        try {

            Lister ls = new Lister(this);
            ls.createAndOpenDB();
            mData_search = ls.executeReader("Select name,type from DIC_DISEASES where  name LIKE  '%" + query.toString() + "%' ORDER BY UPPER(name)");

            Log.d("000444", "Srch Query DATA LEN: " + String.valueOf(mData_search.length));

            if (mData_search != null) {
                tvRecord.setVisibility(View.GONE);

                for (int i = 0; i < mData_search.length; i++) {

                    arrayList_SelectedMorbidity.add(mData_search[i][0] + " - " + mData_search[i][1]);
                    Log.d("000444", "Srch Mor Data: " + mData_search[i][0]);
                }
                adapter.notifyDataSetChanged();

              /*  String[] morbidty = (String[]) arrayList.toArray(new String[0]);
                adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, morbidty);
                lv.setAdapter(adapter);*/

            } else {
                adapter.notifyDataSetChanged();
                Log.d("000444", "ELSE :  ");
                //Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            adapter.notifyDataSetChanged();
            tvRecord.setVisibility(View.VISIBLE);
            tvRecord.setText(Html.fromHtml("No record found for " + "&ldquo; " + query.toString() + " &rdquo;"));
            Log.d("000444", "Search Exception" + e.getMessage());
        }

    }


    @Override
    protected void onResume() {
        super.onResume();

        try {

            Lister ls = new Lister(Mother_OPDFormView_Activity.this);
            ls.createAndOpenDB();
            mData_OPD = ls.executeReader("Select t0.patient_condition,t0.treatment_given,t0.morbidity,t0.performed_by,t0.metadata,t0.record_date,t1.gender from OPD t0" +
                    " INNER JOIN REGISTRATION t1 ON t0.member_uid =t1.member_uid" +
                    " where t0.member_uid = '" + mother_uid + "' and t0.added_on = '" + added_on + "'");

         /*   Log.d("000222", "Above OPD Data LEN: " + String.valueOf(mData_OPD.length));
            Log.d("000222", "Above OPD patient_condition: " + mData_OPD[0][0]);
            Log.d("000222", "Above OPD treatment_given: " + mData_OPD[0][1]);
            Log.d("000222", "Above OPD morbidity: " + mData_OPD[0][2]);
            Log.d("000222", "Above OPD performed_by: " + mData_OPD[0][3]);
            Log.d("000222", "Above OPD metadata: " + mData_OPD[0][4]);
            Log.d("000222", "Above OPD Gender: " + mData_OPD[0][6]);
*/

            jsonObject = new JSONObject(mData_OPD[0][4]);
            et_PatientCondition.setEnabled(false);
            et_TreatmentGiven.setEnabled(false);
            et_Morbidity.setEnabled(false);
            spPerformedBy.setEnabled(false);


            if (mData_OPD[0][5].equalsIgnoreCase(TodayDate)) {
            } else {
                Toast.makeText(ctx, "Form edit date has been expired.", Toast.LENGTH_SHORT).show();
                iv_editform.setVisibility(View.GONE);
            }


//            if (mData_OPD[0][5].equalsIgnoreCase(TodayDate)) {
//            } else {
//                Toast.makeText(ctx, "Form edit date has been expired.", Toast.LENGTH_SHORT).show();
//                iv_editform.setVisibility(View.GONE);
//            }

            Log.d("000255", "LEN: " + mData_OPD[0][2].split(",").length);

            if (mData_OPD[0][0].isEmpty()) {
                et_PatientCondition.setText("-");
            } else {
                et_PatientCondition.setText(mData_OPD[0][0]);
            }

            if (mData_OPD[0][1].isEmpty()) {
                et_TreatmentGiven.setText("-");
            } else {
                et_TreatmentGiven.setText(mData_OPD[0][1]);
            }
            if (mData_OPD[0][1].isEmpty()) {
                et_Morbidity.setText("-");
            } else {

                String selItems = "";
                String[] mor = mData_OPD[0][2].split("[,]");
                for (int i = 0; i < mData_OPD[0][2].split(",").length; i++) {

                    if (selItems == "") {
                        selItems = "- " + mor[i];
                        morbidity = mor[i];

                    } else {
                        selItems += "\n" + "- " + mor[i];
                        morbidity += "," + mor[i];
                    }
                    Log.d("000255", "morbidity: " + morbidity);
                }
                selectedMorbidity_arrayList.add(morbidity);
                et_Morbidity.setText(selItems);
                //Log.d("000255", "morbidity array: " + selectedMorbidity_arrayList.toString());
            }


            try {

                if (mData_OPD[0][6].equalsIgnoreCase("0")) {
                    Log.d("000444", "IF: ");

                    if (jsonObject.has("CBEStatus")) {

                        if (jsonObject.getString("CBEStatus").equalsIgnoreCase("1")) {

                            rl_CBE.setVisibility(View.VISIBLE);

                            ll_PatientComplain.setVisibility(View.GONE);
                            ll_TreatmentGiven.setVisibility(View.GONE);
                            ll_Morbidity.setVisibility(View.GONE);

                            //et_CBEReason.setEnabled(false);
                            cb_Yes.setEnabled(false);
                            cb_No.setEnabled(false);


                            cb_Yes.setChecked(true);
                            cb_No.setChecked(false);
                           // et_CBEReason.setVisibility(View.VISIBLE);
                        //    et_CBEReason.setText(jsonObject.getString("CBEReason"));
                            cbe_status="1";
                        }


                        else if (jsonObject.getString("CBEStatus").equalsIgnoreCase("0")) {

                            rl_CBE.setVisibility(View.VISIBLE);

                            ll_PatientComplain.setVisibility(View.GONE);
                            ll_TreatmentGiven.setVisibility(View.GONE);
                            ll_Morbidity.setVisibility(View.GONE);

                            //et_CBEReason.setEnabled(false);
                            cb_Yes.setEnabled(false);
                            cb_No.setEnabled(false);


                            cb_Yes.setChecked(false);
                            cb_No.setChecked(true);

                            cbe_status="0";
                        }

                        else {
                            rl_CBE.setVisibility(View.GONE);
                            ll_PatientComplain.setVisibility(View.VISIBLE);
                            ll_TreatmentGiven.setVisibility(View.VISIBLE);
                            ll_Morbidity.setVisibility(View.VISIBLE);
                        }
                    } else {
                        rl_CBE.setVisibility(View.GONE);
                        ll_PatientComplain.setVisibility(View.VISIBLE);
                        ll_TreatmentGiven.setVisibility(View.VISIBLE);
                        ll_Morbidity.setVisibility(View.VISIBLE);
                    }

                } else {
                    Log.d("000444", "ELSE: ");
                    rl_CBE.setVisibility(View.GONE);
                }

            } catch (Exception e) {
                Log.d("000444", "CBE Err: " + e.getMessage());
            }

            spPerformedBy.setSelection(Integer.parseInt(mData_OPD[0][3]) + 1);

        /*    ////////////////////////////////////// spPerformedBy ////////////////
            try {
                int mPos = 0;
                for (int i = 0; i < Utils.performedBy.length; i++) {
                    Log.d("000255", "LLOOOOOOOOOOOP: " +i);
                    Log.d("000222", "ArrayPerformBy: " +Utils.performedBy[i]);
                    if (Utils.performedBy[i].trim().equals(mData_OPD[0][3].trim())) {
                        Log.d("000222", Utils.performedBy[i] + "   ====   " + mData_OPD[0][3]);
                        Log.d("000222", "loop value: " + i);

                        mPos = i;
                        spPerformedBy.setSelection(mPos +1);
                    }
                    else{
                        Log.d("000222", "PerformedBy NOT Match !!!: ");
                    }
                }

            } catch (Exception e) {
                Log.d("000222", "PerformedBy Err: " + e.getMessage());
            }*/


        } catch (Exception e) {
            Log.d("000222", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();

        }
    }


    private void openMorbidityDialog() {
        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.dialog_morbidity, null);

        // Create the AlertDialog
        AlertDialog alertD = new AlertDialog.Builder(this).create();
        alertD.setView(view);
        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);

        // Show the dialog
        alertD.show();

        SearchView searchView = view.findViewById(R.id.ivSerach);
        ListView listView = view.findViewById(R.id.lv);
        TextView tvDone = view.findViewById(R.id.tvDone);
        TextView tvCancel = view.findViewById(R.id.tvCancel);

        // Execute the query to fetch name and type
        Lister ls = new Lister(ctx);
        ls.createAndOpenDB();
        String[][] mData_search = ls.executeReader("Select name, type from DIC_DISEASES ORDER BY UPPER(name)");

        // Prepare the list to display the names concatenated with types
        final ArrayList<String> diseaseList = new ArrayList<>();

        // Store the results (e.g., name + type) into the ArrayList
        for (int i = 0; i < mData_search.length; i++) {
            String diseaseWithType = mData_search[i][0] + " - " + mData_search[i][1];  // Concatenate name and type
            diseaseList.add(diseaseWithType);  // Add to the list
        }

        // Create an ArrayAdapter for the ListView
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, diseaseList);
        listView.setAdapter(adapter);
        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        // Restore previously selected items if any
        for (int i = 0; i < diseaseList.size(); i++) {
            if (selectedMorbidity_arrayList.toString().contains(diseaseList.get(i))) {
                listView.setItemChecked(i, true);
            }
        }

        // Implement search filter functionality
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);  // Filter the adapter's data
                return false;
            }
        });

        // Handle Done button click to store selected items
        tvDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedMorbidity_arrayList.clear();  // Clear previous selections
                for (int i = 0; i < listView.getCount(); i++) {
                    if (listView.isItemChecked(i)) {
                        selectedMorbidity_arrayList.add(adapter.getItem(i));  // Add checked items to selectedMorbidity_arrayList
                    }
                }
                Log.d("000", "Saved items: " + selectedMorbidity_arrayList.toString());

                String selItems = "";
                morbidity = "";  // This will store the concatenated morbidity items

                // Concatenate selected items into selItems and morbidity
                for (String item : selectedMorbidity_arrayList) {
                    if (selItems.equals("")) {
                        selItems = "- " + item;
                        morbidity = item;
                    } else {
                        selItems += "\n" + "- " + item;
                        morbidity += "," + item;
                    }
                }

                // Assuming et_Morbidity is your EditText where you want to display selected items
                et_Morbidity.setText(selItems);  // Set the formatted list in the EditText

                // Close the dialog
                alertD.dismiss();
            }
        });

        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertD.dismiss();  // Close the dialog
            }
        });

        alertD.show();
    }
    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }
}


