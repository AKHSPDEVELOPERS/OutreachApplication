package com.akdndhrc.hayatpk_lhv.LHV_App.DashboardActivities.BillingActivities;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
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

import com.akdndhrc.hayatpk_lhv.Adapter.Adt_BillingRecordList;
import com.akdndhrc.hayatpk_lhv.LHV_App.HomePage_Activity;

import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.DefaultExceptionHandler;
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
    String TodayDate,member_uid;
    TextView tvTotalAmount, tv_record;
    LinearLayout ll_listview, ll_pbProgress;
    String print_servicesName;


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
        iv_home = findViewById(R.id.iv_home);
        iv_receipt.setVisibility(View.GONE);


        iv_receipt.setOnClickListener(new View.OnClickListener() {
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


        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {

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

                String selectedService = "";

                try {

                    JSONObject jsonObject = new JSONObject(mData[position][8]);
                    tvBillingId.setText(mData[position][0]);
                    tvType.setText(mData[0][2]);
                  tvServiceName.setText(mData[position][7]);
                    tvConductedBy.setText(jsonObject.getString("ConductedBy"));
                    tvTotalRate.setText(mData[position][6] + " Rs");


                   /* String[] mor = mData[position][7].split("[,]");
                    for (int i = 0; i < mData[position][7].split(",").length; i++) {

                        if (selectedService == "") {
                            selectedService = "- " + mor[i];
                            //morbidity = mor[i];

                        } else {
                            selectedService += "\n" + "- " + mor[i];
                            //morbidity += "," + mor[i];
                        }
                        Log.d("000255", "selectedService: " + selectedService);
                    }


                    tvServiceName.setText(selectedService);*/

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

                        try {

                            String dataToPrint = "$bighw$Hayat LHV$intro$" +
                                    "$big$Bill#" + mData[position][0] + "$intro$" +
                                    "$intro$MR Number: " +  mData[position][10] + "$intro$" +
                                    "Patient Name: " +  mData[position][9]+ "$intro$" +
                                    "DOB: " +  mData[position][11] + "$intro$$intro$" +
                                    "-------------------------------$intro$Item                                      Rate$intro$" +
                                    "-------------------------------$intro$" +  mData[position][7] + "            100$intro$" +
                                    "OPD/LHV                               100$intro$-------------------------------$intro$" +
                                    "Total                                      " +  mData[position][6] + "$intro$-------------------------------$intro$$intro$" +
                                    "$bigh$Thank You$intro$$intro$$intro$$intro$$intro$$intro$$intro$$intro$$cut$";

                            Log.d("000256", "TRY: " + dataToPrint);

                            Intent intentPrint = new Intent();
                            intentPrint.setAction(Intent.ACTION_SEND);
                            intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
                            intentPrint.setType("text/plain");

                            startActivity(intentPrint);

                        } catch (Exception e) {
                            Log.d("000258", "Er: " + e.getMessage());
                        }

                    }
                });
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

          /*  String billing_query = "Select record_date, type, performed_by, rate, count(*) provided, (rate * count(*)) as total, service_name " +
                    "FROM SERVICESPROVIDED  " +
                    "INNER JOIN DIC_SERVICERATES ON uid = service_code " +
                    "WHERE member_uid='"+member_uid+"' AND record_date = '" + etRecordDate.getText().toString() + "' " +
            "GROUP BY service_code, performed_by, record_date";*/

            String billing_query = "Select t0.bill_id, t0.record_date, t0.type, t0.performed_by, t1.rate, count(*) provided, sum(t1.rate) as total, t0.service_name,t0.metadata,t2.name,t2.mr_no,t2.dob  " +
                    " FROM SERVICESPROVIDED t0 " +
                    " INNER JOIN DIC_SERVICERATES t1 ON t1.uid = t0.service_code " +
                    " INNER JOIN REGISTRATION t2 ON t2.member_uid =t0.member_uid " +
                    " WHERE t0.member_uid='"+member_uid+"' AND t0.record_date = '" + etRecordDate.getText().toString() + "' " +
                    " GROUP BY t0.bill_id";


            mData = ls.executeReader(billing_query);
//            Boolean res = ls.executeNonQuery(billing_query);
//            Log.d("000147", "Query: " + billing_query);
//            Log.d("000147", "Billing Data: " + res.toString());

            Log.d("000147", "Billing Data LEN: " + String.valueOf(mData.length));

            tvTotalAmount.setVisibility(View.VISIBLE);


            int amount = 0;
            String selectedService = "";

            HashMap<String, String> map;
            for (int i = 0; i < mData.length; i++) {
                map = new HashMap<>();

                Log.d("000147", "bill_id: " + mData[i][0]);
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



                map.put("record_date", "" + mData[i][1]);
                map.put("type", "" + mData[i][2]);

                map.put("rate", "" + mData[i][4]);
                map.put("quantity", "" + mData[i][5]);
                map.put("total", "" + mData[i][6]);

                if (Integer.parseInt(mData[i][5]) > 1)
                {

                  /*  if (selectedService == "") {
                    selectedService = mData[i][7];
                    print_servicesName = selectedService;
                    Log.d("000256", "selectedService: " + print_servicesName);

                } else {
                    selectedService += "\n" + mData[i][7];
                    print_servicesName += "\n" + mData[i][7];
                    Log.d("000256", "selectedService 2: " + print_servicesName);
                }*/

                    map.put("service_name", "" + "Multiple services");
                }
                else{
                    map.put("service_name", "" +  mData[i][7]);
                }


                JSONObject jsonObject = new JSONObject(mData[i][8]);
                map.put("provided_by", "" + jsonObject.getString("ConductedBy"));

                amount += Integer.parseInt(mData[i][6]);
                Log.d("000147", "TOTAL: " + amount);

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
