package com.akdndhrc.hayatpk_lhv.LHV_App.DashboardActivities.BillingActivities;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.Adapter.Adt_BillingRecordList;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.DefaultExceptionHandler;
import com.akdndhrc.hayatpk_lhv.LHV_App.HomePage_Activity;
import com.akdndhrc.hayatpk_lhv.R;

import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class OverallBilling_Activity extends AppCompatActivity {

    Context ctx = OverallBilling_Activity.this;


    ListView lv;

    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    Adt_BillingRecordList adt;

    ImageView iv_navigation_drawer, iv_home;
    EditText etRecordDate;
    String[][] mData;

    private int mYear, mMonth, mDay;
    String selected_month, selected_day, selected_year = "null";
    String TodayDate,member_uid;
    TextView tvTotalAmount, tv_record;
    LinearLayout ll_listview, ll_pbProgress;
    String temp_var = "null";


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
        ll_listview = findViewById(R.id.ll_listview);
        ll_pbProgress = findViewById(R.id.ll_pbProgress);


        //EditText
        etRecordDate = findViewById(R.id.etRecordDate);

        //ImageView
        iv_navigation_drawer = findViewById(R.id.iv_navigation_drawer);
        iv_home = findViewById(R.id.iv_home);
        iv_navigation_drawer.setVisibility(View.GONE);


        iv_navigation_drawer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ctx, "Navigation", Toast.LENGTH_SHORT).show();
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

            Lister ls = new Lister(OverallBilling_Activity.this);
            ls.createAndOpenDB();

            String billing_query = "Select bill_id, record_date, type, performed_by, rate, count(*) provided, sum(rate) as total, service_name,metadata  " +
                    "FROM SERVICESPROVIDED  " +
                    "INNER JOIN DIC_SERVICERATES ON uid = service_code " +
                    "WHERE record_date = '" + etRecordDate.getText().toString() + "' " +
                    "GROUP BY bill_id";

            mData = ls.executeReader(billing_query);
//            Boolean res = ls.executeNonQuery(billing_query);
//            Log.d("000147", "Query: " + billing_query);
//            Log.d("000147", "Billing Data: " + res.toString());

            Log.d("000147", "Billing Data LEN: " + String.valueOf(mData.length));

            tvTotalAmount.setVisibility(View.VISIBLE);

            int amount = 0;
            HashMap<String, String> map;
            for (int i = 0; i < mData.length; i++) {
                map = new HashMap<>();

                Log.d("000147", "bill_id: " + mData[i][0]);
                Log.d("000147", "record_date: " + mData[i][1]);
                Log.d("000147", "type: " + mData[i][2]);
                Log.d("000147", "provided_by: " + mData[i][3]);
                Log.d("000147", "rate: " + mData[i][4]);
                Log.d("000147", "quantiity: " + mData[i][5]);
                Log.d("000147", "total: " + mData[i][6]);
                Log.d("000147", "service_name: " + mData[i][7]);


                JSONObject jsonObject = new JSONObject(mData[i][8]);
                map.put("record_date", "" + mData[i][1]);
                map.put("type", "" + mData[i][2]);
                map.put("provided_by", "" + jsonObject.getString("ConductedBy"));
                map.put("rate", "" + mData[i][4]);
                map.put("quantity", "" + mData[i][5]);
                map.put("total", "" + mData[i][6]);

                amount += Integer.parseInt(mData[i][6]);
                Log.d("000147", "TOTAL: " + amount);


                String selectedServiceName = "";
                if (Integer.parseInt(mData[i][5]) > 1)
                {
                    Log.d("000147", "IFFFFFFFF: !!!!!!!!!!!!!!!!!! ");

                    String[][] mData_serviceName= ls.executeReader("SELECT service_name from SERVICESPROVIDED where  bill_id='"+mData[i][0]+"'");
                    for (int j = 0; j < mData_serviceName.length; j++) {
                        if (selectedServiceName == "") {
                            selectedServiceName = mData_serviceName[j][0];

                        } else {
                            selectedServiceName += "," + mData_serviceName[j][0];
                        }
                        // selectedServiceName += "," + mData_serviceName[j][0];
                    }
                    map.put("service_name", "" + selectedServiceName);
                }
                else{
                    Log.d("000147", "ELSEEEEEEEEEE !!!!!!!!!!!!!!!!!!!!: ");
                    map.put("service_name", "" + mData[i][7]);
                }



                hashMapArrayList.add(map);
            }

            adt = new Adt_BillingRecordList(ctx, hashMapArrayList);
            adt.notifyDataSetChanged();
            lv.setAdapter(adt);

            tvTotalAmount.setText("Total Amount= " + amount);

        } catch (Exception e) {
            Log.d("000147", "Error: " + e.getMessage());
            tv_record.setText("No record found for " + etRecordDate.getText().toString());
            tv_record.setVisibility(View.VISIBLE);

        }

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
