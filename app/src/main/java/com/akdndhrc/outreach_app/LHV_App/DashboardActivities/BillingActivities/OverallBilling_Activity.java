package com.akdndhrc.outreach_app.LHV_App.DashboardActivities.BillingActivities;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.Adapter.Adt_BillingRecordList;
import com.akdndhrc.outreach_app.Adapter.Adt_OverallBillingRecordList;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.R;

import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class OverallBilling_Activity extends AppCompatActivity {

    Context ctx = OverallBilling_Activity.this;


    ListView lv;

    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    Adt_OverallBillingRecordList adt;

    ImageView iv_receipt, iv_home;
    EditText etRecordDate;
    String[][] mData;

    private int mYear, mMonth, mDay;
    String selected_month, selected_day, selected_year = "null";
    String TodayDate, member_uid;
    TextView tvTotalAmount, tv_record;
    LinearLayout ll_listview, ll_pbProgress;
    RelativeLayout rl_listview;
    String temp_var = "null";
    JSONObject jsonObject;
    TextView tv_OPDQuantity, tv_OPDTotal, tv_SHSQuantity, tv_SHSTotal, tv_AHSQuantity, tv_AHSTotal, tv_RefOPDQuantity, tv_RefAHSQuantity, tv_RefSHSQuantity, tv_RefQuantity,
            tvOverallTotalAmount, tv_AHSDiscount, tv_OPDDiscount, tv_SHSDiscount, tv_TotalRefQuantity, tv_TotalAmount, tv_TotalDiscount,tv_TotalRefQuantity2;

    TextView tv_GMQuantity,tv_GMTotal,tv_GMDiscount,tv_VacDiscount,tv_VacTotal,tv_VacQuantity;
    int total_quantity,total_quantity2, total_amount_without_discount, total_amount_with_discount, total_final_received_amount;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_billing_overall);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, OverallBilling_Activity.class));


        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //ListView
        lv = findViewById(R.id.lv);

        //TextView
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tv_record = findViewById(R.id.tv_record);


        //Linear Layout
        // ll_listview = findViewById(R.id.ll_listview);
        ll_pbProgress = findViewById(R.id.ll_pbProgress);
        rl_listview = findViewById(R.id.rl_listview);


        //EditText
        etRecordDate = findViewById(R.id.etRecordDate);

        //ImageView
        iv_receipt = findViewById(R.id.iv_receipt);
        iv_receipt.setVisibility(View.GONE);
        iv_home = findViewById(R.id.iv_home);


        //TextView
        tv_OPDQuantity = findViewById(R.id.tv_OPDQuantity);
        tv_SHSQuantity = findViewById(R.id.tv_SHSQuantity);
        tv_AHSQuantity = findViewById(R.id.tv_AHSQuantity);
        tv_RefOPDQuantity = findViewById(R.id.tv_RefOPDQuantity);
        tv_RefSHSQuantity = findViewById(R.id.tv_RefSHSQuantity);
        tv_RefAHSQuantity = findViewById(R.id.tv_RefAHSQuantity);

        tv_OPDTotal = findViewById(R.id.tv_OPDTotal);
        tv_SHSTotal = findViewById(R.id.tv_SHSTotal);
        tv_AHSTotal = findViewById(R.id.tv_AHSTotal);


        tv_OPDDiscount = findViewById(R.id.tv_OPDDiscount);
        tv_SHSDiscount = findViewById(R.id.tv_SHSDiscount);
        tv_AHSDiscount = findViewById(R.id.tv_AHSDiscount);


        tv_TotalRefQuantity = findViewById(R.id.tv_TotalRefQuantity);
        tv_TotalRefQuantity2 = findViewById(R.id.tv_TotalRefQuantity2);
        tv_TotalAmount = findViewById(R.id.tv_TotalAmount);
        tv_TotalDiscount = findViewById(R.id.tv_TotalDiscount);

        tvOverallTotalAmount = findViewById(R.id.tvOverallTotalAmount);


        tv_GMQuantity = findViewById(R.id.tv_GMQuantity);
        tv_GMTotal = findViewById(R.id.tv_GMTotal);
        tv_GMDiscount = findViewById(R.id.tv_GMDiscount);
        tv_VacQuantity = findViewById(R.id.tv_VacQuantity);
        tv_VacTotal = findViewById(R.id.tv_VacTotal);
        tv_VacDiscount = findViewById(R.id.tv_VacDiscount);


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


        DatePickerDialog datePickerDialog = new DatePickerDialog(OverallBilling_Activity.this, R.style.DatePickerDialog,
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
                        rl_listview.setVisibility(View.GONE);
                        ll_pbProgress.setVisibility(View.VISIBLE);
                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                ll_pbProgress.setVisibility(View.GONE);
                                rl_listview.setVisibility(View.VISIBLE);

                                prepareListData();

                            }
                        }, 2000);


                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();


    }

    private void print_receipt() {
        try {
            String billing_query = "Select t0.bill_id, t0.record_date, t0.type, t0.performed_by, t1.rate, t0.service_name,t0.metadata,t2.name,t2.mr_no,t2.dob,t0.service_rate,t0.total_amount " +
                    " FROM SERVICESPROVIDED t0 " +
                    " INNER JOIN DIC_SERVICERATES t1 ON t1.uid = t0.service_code " +
                    " INNER JOIN REGISTRATION t2 ON t2.member_uid =t0.member_uid " +
                    " where t0.record_date = '" + etRecordDate.getText().toString() + "'";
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
            content += "$bighw$        Outreach App$intro$$intro$$intro$";
            content += "$big$Bill Date: " + etRecordDate.getText().toString() + "$intro$$intro$";
//            content += "MR Number: "+billData[0][8]+"$intro$";
//            content += "Patient Name: "+billData[0][7]+"$intro$";
//            content += "DOB: "+billData[0][9]+"$intro$"+"$intro$";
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
                    content += padString("MR Number" + billData[i][8], "Name: " + billData[i][7], false) + "$intro$";
                    content += padString("Bill#" + billData[i][0], "Type: " + billData[i][2], false) + "$intro$$intro$";
//                    content += "------------------------------------------------$intro$";
                    billId = billData[i][0];
                } else {
                    Log.d("ABC123", "ELSEEE:" + billData[i][0].toString());
                }
                content += padString(billData[i][5], billData[i][4], true) + "$intro$";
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

            String dataToPrint = content;
            Log.d("000256", "Print Data: " + dataToPrint);

            Intent intentPrint = new Intent();
            intentPrint.setAction(Intent.ACTION_SEND);
            intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
            intentPrint.setType("text/plain");

            startActivity(intentPrint);
        } catch (Exception e) {
            Log.d("000532", "Err: " + e.getMessage());
        }
    }

    private void print_overall_receipt() {
        try {

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            Calendar calendar = Calendar.getInstance();

            String bill_date = dateFormat.format(calendar.getTime());
            String bill_time = timeFormat.format(calendar.getTime());

           // String content = "" + padString(bill_date, bill_time, false) + "";
            String content = "<BAF>";
            content += "Date: " + bill_date + "                    Time: " + bill_time + "\n\n";
            content += "               Outreach Application\n\n";
//            content += "Bill Date: " + etRecordDate.getText().toString() + "";
            content +=
                    "-----------------------------------------------\n" +
                            "                    Quantity   Amount   Discount$intro$";
            content +=  "-----------------------------------------------\n" ;

            /*content += "AHS Consultation       "+ tv_AHSQuantity.getText().toString() +"        "+tv_AHSTotal.getText().toString() + "         " + tv_AHSDiscount.getText().toString() +"$intro$";
            content += "OPD Consultation       "+ tv_OPDQuantity.getText().toString() +"        "+tv_OPDTotal.getText().toString() + "         " + tv_OPDDiscount.getText().toString() +"$intro$";
            content += "SHS Consultation       "+ tv_SHSQuantity.getText().toString() +"        "+tv_SHSTotal.getText().toString() + "         " + tv_SHSDiscount.getText().toString() +"$intro$";
*/
            content += padString("AHS Screening          " + tv_AHSQuantity.getText().toString() + "        " + tv_AHSTotal.getText().toString() + "  ", tv_AHSDiscount.getText().toString(), false) + "$intro$";
            content += padString("OPD Consultation       " + tv_OPDQuantity.getText().toString() + "        " + tv_OPDTotal.getText().toString() + "  ", tv_OPDDiscount.getText().toString(), false) + "$intro$";
            content += padString("SHS Screening          " + tv_SHSQuantity.getText().toString() + "        " + tv_SHSTotal.getText().toString() + "  ", tv_SHSDiscount.getText().toString(), false) + "$intro$";


                    content +=  "-----------------------------------------------\n" +
                    padString("Total                  " + tv_TotalRefQuantity.getText().toString() + "        " + tv_TotalAmount.getText().toString() + "  ", tv_TotalDiscount.getText().toString(), false) + "$intro$";

            content += "------------------------------------------------$intro$" ;
            content += padString("Referred (AHS)         " + tv_RefAHSQuantity.getText().toString(), " ", false) + "$intro$";
            content += padString("Referred (OPD)         " + tv_RefOPDQuantity.getText().toString(), " ", false) + "$intro$";
            content += padString("Referred (SHS)         " + tv_RefSHSQuantity.getText().toString(), " ", false) + "$intro$";

            content +=  "-----------------------------------------------\n"  ;
                    content += padString("Total Referred         " + tv_TotalRefQuantity2.getText().toString(), " ", false) + "$intro$";
                   // padString("Total Referred         " + tv_TotalRefQuantity2.getText().toString() + "        " + tv_TotalAmount.getText().toString() + "  ", tv_TotalDiscount.getText().toString(), false) + "$intro$";

            content +=  "-----------------------------------------------\n" +
                    padString("Total Amount", String.valueOf(total_final_received_amount), true) + "$intro$" +
                    "-----------------------------------------------\n\n" +
                    "                    Thank You\n\n\n\n";

            content = content.replace("$intro$", "\n");
            String dataToPrint = content;
           // Log.d("000256", "Print Data: " + dataToPrint);


            printWithBluetoothApp(dataToPrint);
        } catch (Exception e) {
            Log.d("000532", "Err: " + e.getMessage());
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


    public static String padString(String item, String price, boolean isPrice) {

//        String[] x = item.split("[-]");
        int length = 48;
        String content = "";
        int sub = 0;
        if (item.length() > 39) {
            String[] t = item.split("-");
            sub = t[1].length();
            item = item.replace("-", "-\n");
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


    @Override
    protected void onResume() {

        rl_listview.setVisibility(View.GONE);
        tvTotalAmount.setVisibility(View.GONE);
        tv_record.setVisibility(View.GONE);
        ll_pbProgress.setVisibility(View.VISIBLE);
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                ll_pbProgress.setVisibility(View.GONE);
                rl_listview.setVisibility(View.VISIBLE);

                prepareListData();

            }
        }, 2000);

        super.onResume();
    }

    private void prepareListData() {

        try {

            final Lister ls = new Lister(OverallBilling_Activity.this);
            ls.createAndOpenDB();


            String query = "SELECT type, sum(total_quan) , sum(actual_rate) ,sum(total_amt_with_dis) FROM (" +
                    " SELECT t0.type, COUNT(*) as total_quan, SUM(t0.service_rate) as actual_rate, MAX(t0.total_amount) as total_amt_with_dis" +
                    " FROM SERVICESPROVIDED t0" +
                    " where t0.record_date ='" + etRecordDate.getText().toString() + "'" +
                    " GROUP BY type,bill_id" +
                    " ) x " +
                    " GROUP BY type";


            String[][] mData_ = ls.executeReader(query);

            total_amount_without_discount = 0;
            total_amount_with_discount = 0;
            total_quantity = 0;
            total_quantity2 = 0;
            total_final_received_amount = 0;

            if (mData_ != null) {
                Log.d("000147", "Length: " + mData_.length);

                iv_receipt.setVisibility(View.VISIBLE);
                for (int i = 0; i < mData_.length; i++) {

                    if (mData_[i][0].equalsIgnoreCase("AHS")) {
                        Log.d("000147", "Type Name : " + mData_[i][0]);
                        Log.d("000147", "AHS Quan: " + mData_[i][1]);
                        Log.d("000147", "AHS Actual Amt: " + mData_[i][2]);
                        Log.d("000147", "AHS Amt Discount: " + mData_[i][3]);

                        tv_AHSQuantity.setText(mData_[i][1]);
                        tv_AHSTotal.setText(mData_[i][2]);

                        int ahs_discount = Integer.parseInt(mData_[i][2]) - Integer.parseInt(mData_[i][3]);
                        tv_AHSDiscount.setText(Integer.toString(ahs_discount));

                        total_amount_with_discount += ahs_discount;

                        total_quantity += Integer.parseInt(mData_[i][1]);
                        total_amount_without_discount += Integer.parseInt(mData_[i][2]);
                        total_final_received_amount += Integer.parseInt(mData_[i][3]);
                        // total_amount_with_discount += Integer.parseInt(mData_[i][3]);
                        Log.d("000147", " DISCOUNT AHS !!!!!!!!!: " + ahs_discount);


                    }
                    else if (mData_[i][0].equalsIgnoreCase("OPD")) {
                        Log.d("000147", "Type Name : " + mData_[i][0]);
                        Log.d("000147", "OPD Quan: " + mData_[i][1]);
                        Log.d("000147", "OPD Actual Amt: " + mData_[i][2]);
                        Log.d("000147", "OPD Amt Discount: " + mData_[i][3]);

                        tv_OPDQuantity.setText(mData_[i][1]);
                        tv_OPDTotal.setText(mData_[i][2]);


                        int opd_discount = Integer.parseInt(mData_[i][2]) - Integer.parseInt(mData_[i][3]);
                        total_amount_with_discount += opd_discount;

                        tv_OPDDiscount.setText(Integer.toString(opd_discount));

                        Log.d("000147", " DISCOUNT OPD !!!!!!!!!: " + opd_discount);

                        total_quantity += Integer.parseInt(mData_[i][1]);
                        total_amount_without_discount += Integer.parseInt(mData_[i][2]);
                        total_final_received_amount += Integer.parseInt(mData_[i][3]);


                    }
                    else if (mData_[i][0].equalsIgnoreCase("SHS")) {
                        Log.d("000147", "Type Name : " + mData_[i][0]);
                        Log.d("000147", "SHS Quan: " + mData_[i][1]);
                        Log.d("000147", "SHS Actual Amt: " + mData_[i][2]);
                        Log.d("000147", "SHS Amt Discount: " + mData_[i][3]);

                        tv_SHSQuantity.setText(mData_[i][1]);
                        tv_SHSTotal.setText(mData_[i][2]);

                        int shs_discount = Integer.parseInt(mData_[i][2]) - Integer.parseInt(mData_[i][3]);
                        total_amount_with_discount += shs_discount;
                        tv_SHSDiscount.setText(Integer.toString(shs_discount));

                        Log.d("000147", " DISCOUNT SHS !!!!!!!!!: " + shs_discount);


                        total_quantity += Integer.parseInt(mData_[i][1]);
                        total_amount_without_discount += Integer.parseInt(mData_[i][2]);


                        total_final_received_amount += Integer.parseInt(mData_[i][3]);

                    }
                    else if (mData_[i][0].equalsIgnoreCase("Growth Monitoring")) {
                        Log.d("000147", "Type Name : " + mData_[i][0]);
                        Log.d("000147", "GM Quan: " + mData_[i][1]);
                        Log.d("000147", "GM Actual Amt: " + mData_[i][2]);
                        Log.d("000147", "GM Amt Discount: " + mData_[i][3]);

                        tv_GMQuantity.setText(mData_[i][1]);
                        tv_GMTotal.setText(mData_[i][2]);

                        int gm_discount = Integer.parseInt(mData_[i][2]) - Integer.parseInt(mData_[i][3]);
                        total_amount_with_discount += gm_discount;
                        tv_GMDiscount.setText(Integer.toString(gm_discount));

                        Log.d("000147", " DISCOUNT GM !!!!!!!!!: " + gm_discount);


                        total_quantity += Integer.parseInt(mData_[i][1]);
                        total_amount_without_discount += Integer.parseInt(mData_[i][2]);


                        total_final_received_amount += Integer.parseInt(mData_[i][3]);

                    }
                    else if (mData_[i][0].equalsIgnoreCase("Vaccination")) {
                        Log.d("000147", "Type Name : " + mData_[i][0]);
                        Log.d("000147", "VAc Quan: " + mData_[i][1]);
                        Log.d("000147", "VAc Actual Amt: " + mData_[i][2]);
                        Log.d("000147", "VAc Amt Discount: " + mData_[i][3]);

                        tv_VacQuantity.setText(mData_[i][1]);
                        tv_VacTotal.setText(mData_[i][2]);

                        int vac_discount = Integer.parseInt(mData_[i][2]) - Integer.parseInt(mData_[i][3]);
                        total_amount_with_discount += vac_discount;
                        tv_GMDiscount.setText(Integer.toString(vac_discount));

                        Log.d("000147", " DISCOUNT Vac !!!!!!!!!: " + vac_discount);


                        total_quantity += Integer.parseInt(mData_[i][1]);
                        total_amount_without_discount += Integer.parseInt(mData_[i][2]);


                        total_final_received_amount += Integer.parseInt(mData_[i][3]);

                    }

                    else {
                        Log.d("000147", "ELSEEE: ");
                    }
                }


                String query_referral = "SELECT SUM(bill_id like '%AHS%') AS 'Total ahs_ref'" +
                        " ,SUM(bill_id like '%OPD%') AS 'Total opd_ref'" +
                        " ,SUM(bill_id like '%SHS%') AS 'Total shs_ref'" +
                        " FROM REFERRAL" +
                        " where record_date ='" + etRecordDate.getText().toString() + "'" +
                        " GROUP BY record_date";

                String[][] mData_referral = ls.executeReader(query_referral);
                if (mData_referral != null) {

                    Log.d("000147", "AHS Ref: " + mData_referral[0][0]);
                    Log.d("000147", "OPD Ref: " + mData_referral[0][1]);
                    Log.d("000147", "SHS Ref: " + mData_referral[0][2]);


                    tv_RefAHSQuantity.setText(mData_referral[0][0]);
                    total_quantity2 += Integer.parseInt(mData_referral[0][0]);

                    tv_RefOPDQuantity.setText(mData_referral[0][1]);
                    total_quantity2 += Integer.parseInt(mData_referral[0][1]);

                    tv_RefSHSQuantity.setText(mData_referral[0][2]);
                    total_quantity2 += Integer.parseInt(mData_referral[0][2]);

                } else {
                    Log.d("000147", "Overall Referral Null");
                    tv_RefAHSQuantity.setText("0");
                    tv_RefOPDQuantity.setText("0");
                    tv_RefSHSQuantity.setText("0");

                }


                Log.d("000147", " Total Quantity !!!!!!!!!: " + total_quantity);
                tv_TotalRefQuantity.setText(Integer.toString(total_quantity));
                tv_TotalRefQuantity2.setText(Integer.toString(total_quantity2));


                Log.d("000147", " Total AMOUNT !!!: " + total_amount_without_discount);
                tv_TotalAmount.setText(Integer.toString(total_amount_without_discount));

                Log.d("000147", " Total AMOUNT With Dis !!!: " + total_amount_with_discount);
                tv_TotalDiscount.setText(Integer.toString(total_amount_with_discount));

                Log.d("000147", " Total Final RECEIVED AMOUNT !!!  !!!: " + total_final_received_amount);
                tvOverallTotalAmount.setText("Rs. " + Integer.toString(total_final_received_amount));

            } else {
                Log.d("000147", "Overall Data Null !!!!!: ");
                tv_record.setText("No record found for " + etRecordDate.getText().toString());
                tv_record.setVisibility(View.VISIBLE);
                iv_receipt.setVisibility(View.GONE);
                rl_listview.setVisibility(View.GONE);
            }


            //   String overall_total = String.valueOf(total_opd_amount + total_shs_amount + total_ahs_amount);
            //  String overall_total = String.valueOf(total_opd_amount);
            // tvOverallTotalAmount.setText( total_amount);

        } catch (Exception e) {
            Log.d("000147", "Error: " + e.getMessage());
            tv_record.setText("No record found for " + etRecordDate.getText().toString());
            tv_record.setVisibility(View.VISIBLE);
            iv_receipt.setVisibility(View.GONE);
            rl_listview.setVisibility(View.GONE);

        }

    }

   /* private void prepareListData() {

        hashMapArrayList.clear();

        try {

            Lister ls = new Lister(OverallBilling_Activity.this);
            ls.createAndOpenDB();

            String billing_query = "SELECT t0.type, COUNT(*) ,SUM(t0.total_amount)" +
                    " FROM SERVICESPROVIDED t0" +
                    " where t0.record_date = '" + etRecordDate.getText().toString() + "' " +
                    " GROUP BY t0.type";


            mData = ls.executeReader(billing_query);

            Log.d("000147", "Billing Data LEN: " + String.valueOf(mData.length));

            tvTotalAmount.setVisibility(View.VISIBLE);


            int amount = 0;

            HashMap<String, String> map = new HashMap<>();

            for (int i = 0; i < mData.length; i++) {

                Log.d("000147", "type: " + mData[i][0]);
                Log.d("000147", "count_type: " + mData[i][1]);
                Log.d("000147", "total_sum: " + mData[i][2]);

                map.put("type", "" + mData[i][0]);
                map.put("count_type", "" + mData[i][1]);
                map.put("total_amount", "" + mData[i][2]);


                amount += Integer.parseInt(mData[i][2]);
                Log.d("000147", "TOTAL: " + amount);



            }
            hashMapArrayList.add(map);

            adt = new Adt_OverallBillingRecordList(ctx, hashMapArrayList);
            adt.notifyDataSetChanged();
            lv.setAdapter(adt);

            tvTotalAmount.setText("Total Amount= " + amount);

        } catch (Exception e) {
            Log.d("000147", "Error: " + e.getMessage());
            tv_record.setText("No record found for " + etRecordDate.getText().toString());
            tv_record.setVisibility(View.VISIBLE);
            iv_receipt.setVisibility(View.GONE);

        }

    }*/

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
