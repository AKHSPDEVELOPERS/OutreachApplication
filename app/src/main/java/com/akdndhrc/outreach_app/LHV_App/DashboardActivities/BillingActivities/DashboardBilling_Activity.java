package com.akdndhrc.outreach_app.LHV_App.DashboardActivities.BillingActivities;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.Adapter.Adt_BillingRecordList;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.R;

import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class DashboardBilling_Activity extends AppCompatActivity {

    Context ctx = DashboardBilling_Activity.this;


    ListView lv;

    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    Adt_BillingRecordList adt;

    ImageView iv_receipt, iv_home;
    EditText etRecordDate;
    String[][] mData;

    private int mYear, mMonth, mDay;
    String selected_month, selected_day, selected_year = "null";
    String TodayDate, member_uid;
    TextView tvTotalAmount, tv_record;
    LinearLayout ll_listview, ll_pbProgress;
    JSONObject jsonObject, jsonObject_1;

    String[][] mData_billing;
    String selectedService, selectedRates, print_servicesNameAndRates, dataToPrint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_billing_dashboard);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, DashboardBilling_Activity.class));

        member_uid = getIntent().getExtras().getString("u_id");


        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //ListView
        lv = findViewById(R.id.lv);

        //TextView
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tv_record = findViewById(R.id.tv_record);


        //Linear Layout
        ll_listview = findViewById(R.id.ll_listview);
        ll_pbProgress = findViewById(R.id.ll_pbProgress);


        //EditText
        etRecordDate = findViewById(R.id.etRecordDate);

        //ImageView
        iv_receipt = findViewById(R.id.iv_receipt);
        iv_receipt.setVisibility(View.GONE);
        iv_home = findViewById(R.id.iv_home);


        iv_receipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                print_overall_receipt();
            }
        });

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
              /*  Bitmap bitmap = takeScreenshot();
                saveBitmap(bitmap);*/
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);


            }
        });

        etRecordDate.setText(TodayDate);
        etRecordDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Dialog_RecordDate();
            }
        });


        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {

                String category = hashMapArrayList.get(position).get("category");
                if (category.equals("Services")) {
                    print_receipt(position);

                } else {
                    Toast.makeText(ctx, "No Print Preview !!", Toast.LENGTH_SHORT).show();
                }


            }
        });

    }

    private void print_overall_receipt() {
        try {
            String billing_query = "Select t0.bill_id, t0.record_date, t0.type, t0.performed_by, t1.rate, t0.service_name,t0.metadata,t2.name,t2.mr_no,t2.dob,t0.service_rate,t0.total_amount " +
                    " FROM SERVICESPROVIDED t0 " +
                    " INNER JOIN DIC_SERVICERATES t1 ON t1.uid = t0.service_code " +
                    " INNER JOIN REGISTRATION t2 ON t2.member_uid =t0.member_uid " +
                    " WHERE t0.member_uid='" + member_uid + "' AND t0.record_date = '" + etRecordDate.getText().toString() + "'";
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] billData = ls.executeReader(billing_query);

            SimpleDateFormat dates = new SimpleDateFormat("dd-MM-yy");
            final Calendar c = Calendar.getInstance();
            String bill_date = dates.format(c.getTime());

            SimpleDateFormat time = new SimpleDateFormat("hh:mm aa");
            final Calendar cal = Calendar.getInstance();
            String bill_time = time.format(cal.getTime());
            int subtotal = 0;
            int discount = 0;
            String content = "$big$" + padString(bill_date, bill_time, false) + "$intro$";
            content += "$bighw$      Outreach App$intro$$intro$$intro$";
            content += "$big$Bill Date: " + etRecordDate.getText().toString() + "$intro$";
            content += "MR Number: " + billData[0][8] + "$intro$";
            content += "Patient Name: " + billData[0][7] + "$intro$";
            content += "DOB: " + billData[0][9] + "$intro$" + "$intro$";
            content +=
                    "------------------------------------------------$intro$" +
                            "Item                                       Price$intro$";
            String billId = null;
            for (int i = 0; i < billData.length; i++) {
                if (billId == null || !billId.equals(billData[i][0])) {
                    if (i != 0) {
                        JSONObject jsonObject1 = new JSONObject(billData[i - 1][6]);
                        content += padString("Discount", jsonObject1.getString("Discount"), true);
                        discount += Integer.parseInt(jsonObject1.getString("Discount"));
                    }
                    Log.d("ABC123", "1:" + (billId == null ? "null" : billId));
                    Log.d("ABC123", "2:" + billData[i][0].toString());
                    content += "------------------------------------------------$intro$";
                    content += padString("Bill#" + billData[i][0], "Type: " + billData[i][2], false) + "$intro$$intro$";
//                    content += "------------------------------------------------$intro$";
                    billId = billData[i][0];
                } else {
                    Log.d("ABC123", "ELSEEE:" + billData[i][0].toString());
                }
                content += padString(billData[i][5], billData[i][4], true) + "$intro$$intro$";
                subtotal += Integer.parseInt(billData[i][4]);
                if (i == billData.length - 1) {
                    JSONObject jsonObject1 = new JSONObject(billData[i][6]);
                    content += padString("Discount", jsonObject1.getString("Discount"), true);
                    discount += Integer.parseInt(jsonObject1.getString("Discount"));
                }
            }
            content += "------------------------------------------------$intro$" +
                    padString("Subtotal", String.valueOf(subtotal), true) + "$intro$" +
                    padString("Discount", String.valueOf(discount), true) + "$intro$" +
                    "------------------------------------------------$intro$" +
                    padString("Total", String.valueOf(subtotal - discount), true) + "$intro$" +
                    "------------------------------------------------$intro$" +
                    "$intro$" +
                    "$intro$" +
                    "$intro$" +
                    "$bigh$                 Thank You$intro$$intro$$intro$$intro$$intro$$intro$$intro$$intro$$cut$";

            dataToPrint = content;
            // Log.d("000256", "Print Data: " + dataToPrint);

            Intent intentPrint = new Intent();
            intentPrint.setAction(Intent.ACTION_SEND);
            intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
            intentPrint.setType("text/plain");

            startActivity(intentPrint);
        } catch (Exception e) {
            Log.d("000532", "Err: " + e.getMessage());
        }
    }

    private void print_receipt(final int position) {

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
            mData_billing = ls.executeReader("SELECT service_name,service_rate,type from SERVICESPROVIDED where bill_id='" + mData[position][0] + "'");

            selectedService = "";
            selectedRates = "";
            print_servicesNameAndRates = "";
            for (int j = 0; j < mData_billing.length; j++) {

                if (selectedService == "") {
                    selectedService = mData_billing[j][0];
                    selectedRates = mData_billing[j][1];

                    print_servicesNameAndRates += padddString(mData_billing[j][0], mData_billing[j][1]) + "\n";

                    Log.d("000256", "selectedService IF: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate IF: " + print_servicesNameAndRates);
                } else {
                    selectedService += "\n" + mData_billing[j][0];
                    selectedRates += "\n" + mData_billing[j][1];
                    print_servicesNameAndRates += padddString(mData_billing[j][0], mData_billing[j][1]) + "\n";

                    Log.d("000256", "selectedService  ELSE: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate ELSE: " + print_servicesNameAndRates);
                }
            }

            jsonObject_1 = new JSONObject(mData[position][8]);
            tvBillingId.setText(mData[position][0]);
            tvType.setText(mData[0][2]);
            tvServiceName.setText(hashMapArrayList.get(position).get("service_name"));
            tvConductedBy.setText(jsonObject_1.getString("ConductedBy"));
            tvTotalDiscount.setText(jsonObject_1.getString("Discount"));
            tvTotalRate.setText(mData[position][6] + " Rs");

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

                generateReceipt(position);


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
                                    "$big$Bill#" + mData[position][0] + "$intro$" +
                                    "MR Number: " + mData[position][10] + "$intro$" +
                                    "Patient Name: " + mData[position][9] + "$intro$" +
                                    "DOB: " + mData[position][11] + "$intro$$intro$" +
                                    "Type: " + mData_billing[0][2] + "$intro$$intro$" +
                                    "------------------------------------------------$intro$" +
                                    "Item                                       Price$intro$" +
                                    "------------------------------------------------$intro$" +
                                    //""+selectedService+"              Rs.   "+print_servicesRates+"" +
                                    "" + print_servicesNameAndRates + "               $intro$" +
                                    "------------------------------------------------$intro$" +
                                    padString("Subtotal", jsonObject_1.getString("Rate"), true) + "$intro$" +
//                            "Subtotal                               Rs.   "+jsonObject.getString("Rate")+"$intro$" +
//                            "Discount                               Rs.   "+jsonObject.getString("Discount")+"$intro$" +
                                    padString("Discount", jsonObject_1.getString("Discount"), true) + "$intro$" +
                                    "------------------------------------------------$intro$" +
                                    padString("Total", mData[position][6], true) + "$intro$" +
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

    public void generateReceipt(int position) {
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
                    "Bill#: " + mData[position][0] + "\n" +
                    "MR Number: " + mData[position][10] + "\n" +
                    "Patient Name: " + mData[position][9] + "\n" +
                    "DOB: " + mData[position][11] + "\n\n" +
                    "Type: " + mData_billing[0][2] + "\n\n" +

                    "-----------------------------------------------\n" +
                    "Item                                  Price\n" +
                    "-----------------------------------------------\n" +

                    print_servicesNameAndRates +

                    "-----------------------------------------------\n" +
                    padddString("Subtotal", jsonObject_1.getString("Rate")) + "\n" +
                    padddString("Discount", jsonObject_1.getString("Discount")) + "\n" +

                    "-----------------------------------------------\n" +
                    padddString("Total", mData[position][6]) + "\n" +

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

    public static String padString(String item, String price, boolean isPrice) {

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
        String priceF = "";
        if (isPrice) {
            priceF = "Rs." + String.format("%5s", price);
        } else {
            priceF = price;
        }
        int spaces = length - (sub == 0 ? content.length() : sub);
        Log.d("0002560", "Spaces: " + spaces);
        Log.d("0002560", "content: " + content.length());
        Log.d("0002560", "price: " + priceF.length());

        content += String.format("%" + String.valueOf(spaces) + "s", priceF);
        return content;


    }

    public Bitmap takeScreenshot() {
        View rootView = findViewById(android.R.id.content).getRootView();
        rootView.setDrawingCacheEnabled(true);
        return rootView.getDrawingCache();
    }

    public void saveBitmap(Bitmap bitmap) {
        File imagePath = new File(Environment.getExternalStorageDirectory() + "/screenshot.png");
        FileOutputStream fos;
        try {
            fos = new FileOutputStream(imagePath);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
        } catch (FileNotFoundException e) {
            Log.e("GREC", e.getMessage(), e);
        } catch (IOException e) {
            Log.e("GREC", e.getMessage(), e);
        }
    }

    public void Dialog_RecordDate() {

        final Calendar c = Calendar.getInstance();
        mYear = c.get(Calendar.YEAR);
        mMonth = c.get(Calendar.MONTH);
        mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(DashboardBilling_Activity.this, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {

                        if (monthOfYear <= 8) {

                            selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("000147", "IF Selected Month: " + selected_month);

                        } else {
                            selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("000147", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                            selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("000147", "IF Selected Day: " + selected_day);

                        } else {
                            selected_day = String.valueOf(dayOfMonth);
                            Log.d("000", "ELSE Selected Day: " + selected_day);
                        }
                        selected_year = String.valueOf(year);
                        Log.d("000147", "Selected Year: " + selected_year);

                        etRecordDate.setText(selected_year + "-" + selected_month + "-" + selected_day);
                        Log.d("000147", "Record Date: " + etRecordDate.getText().toString());

                        tvTotalAmount.setVisibility(View.GONE);
                        tv_record.setVisibility(View.GONE);
                        ll_listview.setVisibility(View.GONE);
                        ll_pbProgress.setVisibility(View.VISIBLE);
                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                ll_pbProgress.setVisibility(View.GONE);
                                ll_listview.setVisibility(View.VISIBLE);

                                prepareListData();

                            }
                        }, 2000);


                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();


    }

    @Override
    protected void onResume() {

        ll_listview.setVisibility(View.GONE);
        tvTotalAmount.setVisibility(View.GONE);
        ll_pbProgress.setVisibility(View.VISIBLE);
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                ll_pbProgress.setVisibility(View.GONE);
                ll_listview.setVisibility(View.VISIBLE);

                prepareListData();

            }
        }, 2000);

        super.onResume();
    }

    private void prepareListData() {

        hashMapArrayList.clear();

        try {
            Lister ls = new Lister(DashboardBilling_Activity.this);
            ls.createAndOpenDB();

            // Query to fetch data from SERVICESPROVIDED
            String billing_query = "SELECT t0.bill_id, t0.record_date, t0.type, t0.performed_by, t1.rate, " +
                    "COUNT(*) provided, SUM(t1.rate) as total, t0.service_name, t0.metadata, " +
                    "t2.name, t2.mr_no, t2.dob, t0.service_rate, t0.total_amount " +
                    "FROM SERVICESPROVIDED t0 " +
                    "INNER JOIN DIC_SERVICERATES t1 ON t1.uid = t0.service_code " +
                    "INNER JOIN REGISTRATION t2 ON t2.member_uid = t0.member_uid " +
                    "WHERE t0.member_uid = ? AND t0.record_date = ? " +
                    "GROUP BY t0.bill_id ORDER BY t0.added_on DESC";

            mData = ls.executeReader(billing_query, new String[]{member_uid, etRecordDate.getText().toString()});

            // Query to fetch data from PHARMACY
            String pharmacyQuery = "SELECT medicine_name, medicine_price FROM PHARMACY WHERE member_uid = ? AND record_date = ?";
            String[][] pharmacyData = ls.executeReader(pharmacyQuery, new String[]{member_uid, etRecordDate.getText().toString()});

            // Check if both queries returned no data
            if ((mData == null || mData.length == 0) && (pharmacyData == null || pharmacyData.length == 0)) {
                tv_record.setText("No record found for " + etRecordDate.getText().toString());
                tv_record.setVisibility(View.VISIBLE);
                iv_receipt.setVisibility(View.GONE);
                return;
            }

            tvTotalAmount.setVisibility(View.VISIBLE);
            int amount = 0;
            DecimalFormat decimalFormat = new DecimalFormat("0.##");
            hashMapArrayList.clear();

            // Process SERVICESPROVIDED data
            if (mData != null) {
                for (int i = 0; i < mData.length; i++) {
                    HashMap<String, String> map = new HashMap<>();
                    jsonObject = new JSONObject(mData[i][8]);
                    map.put("record_date", "" + mData[i][1]);
                    map.put("type", "" + mData[i][2]);
                    map.put("provided_by", "" + jsonObject.getString("ConductedBy"));
                    map.put("discount", "" + jsonObject.getString("Discount"));
                    map.put("rate", "" + mData[i][4]);
                    map.put("quantity", "" + mData[i][5]);
                    map.put("sub_total", "" + mData[i][6]);
                    map.put("total", "" + mData[i][13]);
                    map.put("category", "Services");


                    amount += Double.parseDouble(mData[i][13]);
                    Log.d("000147", "TOTAL: " + amount);


                    String selectedServiceName = "";
                    if (Integer.parseInt(mData[i][5]) > 1) {
                        Log.d("000147", "IFFFFFFFF: !!!!!!!!!!!!!!!!!! ");

                        String[][] mData_serviceName = ls.executeReader("SELECT service_name  from SERVICESPROVIDED where bill_id='" + mData[i][0] + "'");
                        for (int j = 0; j < mData_serviceName.length; j++) {
                            if (selectedServiceName == "") {
                                selectedServiceName = mData_serviceName[j][0];

                            } else {
                                selectedServiceName += "," + mData_serviceName[j][0];
                            }
                            // selectedServiceName += "," + mData_serviceName[j][0];
                        }
                        map.put("service_name", "" + selectedServiceName);
                    } else {
                        Log.d("000147", "ELSEEEEEEEEEE !!!!!!!!!!!!!!!!!!!!: ");
                        map.put("service_name", "" + mData[i][7]);
                    }

                    hashMapArrayList.add(map);
                }
            }

            // Process PHARMACY data
            if (pharmacyData != null) {
                for (String[] pharmacy : pharmacyData) {
                    HashMap<String, String> maps = new HashMap<>();
                    maps.put("category", "Pharmacy");
                    maps.put("medicine_name", pharmacy[0]);

                    double price = Double.parseDouble(pharmacy[1]);
                    String formattedPrice = decimalFormat.format(price);
                    maps.put("medicine_price", formattedPrice);

                    amount += price;
                    hashMapArrayList.add(maps);
                }
            }

            adt = new Adt_BillingRecordList(ctx, hashMapArrayList);
            adt.notifyDataSetChanged();
            lv.setAdapter(adt);

            tvTotalAmount.setText("Total Amount= " + decimalFormat.format(amount));
            iv_receipt.setVisibility(View.GONE);

        } catch (Exception e) {
            Log.d("000147", "Error: " + e.getMessage());
            tv_record.setText("An error occurred while fetching records.");
            tv_record.setVisibility(View.VISIBLE);
            iv_receipt.setVisibility(View.GONE);
        }


        /*try {

            Lister ls = new Lister(DashboardBilling_Activity.this);
            ls.createAndOpenDB();

          *//*  String billing_query = "Select record_date, type, performed_by, rate, count(*) provided, (rate * count(*)) as total, service_name " +
                    "FROM SERVICESPROVIDED  " +
                    "INNER JOIN DIC_SERVICERATES ON uid = service_code " +
                    "WHERE member_uid='"+member_uid+"' AND record_date = '" + etRecordDate.getText().toString() + "' " +
            "GROUP BY service_code, performed_by, record_date";*//*

            String billing_query = "Select t0.bill_id, t0.record_date, t0.type, t0.performed_by, t1.rate, count(*) provided, sum(t1.rate) as total, t0.service_name,t0.metadata,t2.name,t2.mr_no,t2.dob,t0.service_rate,t0.total_amount " +
                    " FROM SERVICESPROVIDED t0 " +
                    " INNER JOIN DIC_SERVICERATES t1 ON t1.uid = t0.service_code " +
                    " INNER JOIN REGISTRATION t2 ON t2.member_uid =t0.member_uid " +
                    " WHERE t0.member_uid='" + member_uid + "' AND t0.record_date = '" + etRecordDate.getText().toString() + "' " +
                    " GROUP BY t0.bill_id ORDER BY t0.added_on DESC";


            mData = ls.executeReader(billing_query);

            Log.d("000147", "Billing Data LEN: " + String.valueOf(mData.length));

            tvTotalAmount.setVisibility(View.VISIBLE);


            int amount = 0;


            HashMap<String, String> map;
            for (int i = 0; i < mData.length; i++) {
                map = new HashMap<>();

                *//*Log.d("000147", "bill_id: " + mData[i][0]);
                Log.d("000147", "record_date: " + mData[i][1]);
                Log.d("000147", "type: " + mData[i][2]);
                Log.d("000147", "performed_by: " + mData[i][3]);
                Log.d("000147", "rate: " + mData[i][4]);
                Log.d("000147", "quantiity: " + mData[i][5]);
                Log.d("000147", "total: " + mData[i][6]);
                Log.d("000147", "service_name: " + mData[i][7]);
                Log.d("000147", "metadata: " + mData[i][8]);
                Log.d("000147", "NAME: " + mData[0][9]);
                Log.d("000147", "MRNumber: " + mData[0][10]);
                Log.d("000147", "DOB: " + mData[0][11]);
                Log.d("000147", "Service Rate: " + mData[i][12]);
                Log.d("000147", "Total Amount: " + mData[i][13]);*//*


                jsonObject = new JSONObject(mData[i][8]);
                map.put("record_date", "" + mData[i][1]);
                map.put("type", "" + mData[i][2]);
                map.put("provided_by", "" + jsonObject.getString("ConductedBy"));
                map.put("discount", "" + jsonObject.getString("Discount"));
                map.put("rate", "" + mData[i][4]);
                map.put("quantity", "" + mData[i][5]);
                map.put("sub_total", "" + mData[i][6]);
                map.put("total", "" + mData[i][13]);
                map.put("category", "Services");


                amount += Double.parseDouble(mData[i][13]);
                Log.d("000147", "TOTAL: " + amount);


                String selectedServiceName = "";
                if (Integer.parseInt(mData[i][5]) > 1) {
                    Log.d("000147", "IFFFFFFFF: !!!!!!!!!!!!!!!!!! ");

                    String[][] mData_serviceName = ls.executeReader("SELECT service_name  from SERVICESPROVIDED where bill_id='" + mData[i][0] + "'");
                    for (int j = 0; j < mData_serviceName.length; j++) {
                        if (selectedServiceName == "") {
                            selectedServiceName = mData_serviceName[j][0];

                        } else {
                            selectedServiceName += "," + mData_serviceName[j][0];
                        }
                        // selectedServiceName += "," + mData_serviceName[j][0];
                    }
                    map.put("service_name", "" + selectedServiceName);
                } else {
                    Log.d("000147", "ELSEEEEEEEEEE !!!!!!!!!!!!!!!!!!!!: ");
                    map.put("service_name", "" + mData[i][7]);
                }

                hashMapArrayList.add(map);
            }

            // Query to fetch data from PHARMACY
            String pharmacyQuery = "SELECT medicine_name, medicine_price FROM PHARMACY WHERE member_uid = ? and record_date = ?";
            String[][] pharmacyData = ls.executeReader(pharmacyQuery, new String[]{member_uid, etRecordDate.getText().toString()});
            Log.d("000123", pharmacyData[0][0]);

            DecimalFormat decimalFormat = new DecimalFormat("0.##");

            // Process PHARMACY data
            for (String[] pharmacy : pharmacyData) {
                HashMap<String, String> maps = new HashMap<>();
                maps.put("category", "Pharmacy");
                maps.put("medicine_name", pharmacy[0]);

                double price = Double.parseDouble(pharmacy[1]);
                String formattedPrice = decimalFormat.format(price);
                maps.put("medicine_price", formattedPrice);

                amount += Double.parseDouble(pharmacy[1]);
                Log.d("000147", "TOTAL: " + amount);

                hashMapArrayList.add(maps);
            }

            // Check if both queries returned no data
            if ((mData == null || mData.length == 0) && (pharmacyData == null || pharmacyData.length == 0)) {
                tv_record.setText("No record found for " + etRecordDate.getText().toString());
                tv_record.setVisibility(View.VISIBLE);
                iv_receipt.setVisibility(View.GONE);
                return;
            }

            tvTotalAmount.setVisibility(View.VISIBLE);


            adt = new Adt_BillingRecordList(ctx, hashMapArrayList);
            adt.notifyDataSetChanged();
            lv.setAdapter(adt);

            // tvTotalAmount.setText("Total Amount= " + amount);
            tvTotalAmount.setText("Total Amount= " + decimalFormat.format(amount));
            iv_receipt.setVisibility(View.GONE);

        } catch (Exception e) {
            Log.d("000147", "Error: " + e.getMessage());
            tv_record.setText("No record found for " + etRecordDate.getText().toString());
            tv_record.setVisibility(View.VISIBLE);
            iv_receipt.setVisibility(View.GONE);

        }*/

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
