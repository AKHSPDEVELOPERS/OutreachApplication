package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherOPDActivities;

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
import com.google.android.material.snackbar.Snackbar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.text.Editable;
import android.text.TextWatcher;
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
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;


public class Mother_OPDService_Activity extends AppCompatActivity {

    Context ctx = Mother_OPDService_Activity.this;

    EditText etServiceName, etRate,etDiscount,etTotalAmount;
    Spinner spDoctor;
    Button btn_submit;
    ImageView iv_home,iv_receipt,iv_delete;

    String mother_uid, TodayDate, login_useruid, member_age;

    /*double latitude;
    double longitude;
    ServiceLocation serviceLocation;*/

    ArrayList<String> arrayList_PreviewServices =  new ArrayList<>();
    ArrayList<String> arrayList_SelectedServices =  new ArrayList<>();
    ArrayList<String> arrayList_Rates =  new ArrayList<>();
    ArrayAdapter<String> adapter;
    int amount = 0;
    String service_name, service_rate, service_code;
    String mData[][];
    LinearLayout ll_discount;
    String selectedItem;
    String Billing_ID_2;
    String[][] mData_billing_print;
    String selectedService,selectedRates,print_servicesNameAndRates;
    JSONObject jsonObject;
    String form_code="0";
    Lister ls;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_OPDService_Activity.class));


        mother_uid = getIntent().getExtras().getString("u_id");
        member_age = getIntent().getExtras().getString("member_age");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            //Log.d("000333", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000333", "Shared Err:" + e.getMessage());
        }

      /*  try {
            serviceLocation = new ServiceLocation(ctx);
            serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocation.callAsynchronousTask();
        } catch (Exception e) {
            Log.d("000333", "GPS Service Err:  " + e.getMessage());
        }*/

        //ImageView
        iv_home = findViewById(R.id.iv_home);
        iv_receipt = findViewById(R.id.iv_receipt);
        iv_delete = findViewById(R.id.iv_delete);


        //EditText
        etRate = findViewById(R.id.et_Rate);
        etServiceName = findViewById(R.id.et_ServiceName);
        etDiscount = findViewById(R.id.et_Discount);
        etTotalAmount = findViewById(R.id.et_TotalAmount);



        //Spinner
        spDoctor = findViewById(R.id.sp_Doctor);

        //Button
        btn_submit = findViewById(R.id.btn_submit);

        //Linear Layout
        ll_discount = findViewById(R.id.ll_discount);

        spinner_data();


        ////////////// et_Discount //////////
        etDiscount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                try{
                    if (etDiscount.getText().toString().length() > 0 ) {
                        String total_amount = String.valueOf(Integer.parseInt(etRate.getText().toString()) - Integer.parseInt(etDiscount.getText().toString()));
                        etTotalAmount.setText(total_amount);
                    }
                    else{
                        etTotalAmount.setText(String.valueOf(amount));
                    }

                }
                catch (Exception e)
                {
                    Log.d("000654","Err: " + e.getMessage());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });

        etServiceName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogSelectServices();
            }
        });

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (etServiceName.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Service Name", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spDoctor.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Conducted By", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                if (etRate.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Amount", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (etDiscount.getText().toString().isEmpty())
                {

                }
                else {
                    if (Integer.parseInt(etDiscount.getText().toString()) > Integer.parseInt(etRate.getText().toString())) {
                        final Snackbar snackbar = Snackbar.make(v, "Your Discount Amount should be less than Total Amount", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(5000);
                        snackbar.show();
                        return;
                    }
                }


                boolean a = false, b = false, c = false;


                Log.d("000696", "SIZE: " + arrayList_PreviewServices.size());
                for (int i = 0; i < arrayList_PreviewServices.size(); i++) {

                    Log.d("000696", "DATA: "+ arrayList_PreviewServices.get(i));

                    final String[][] mno = ls.executeReader("SELECT form_code FROM DIC_SERVICERATES where name = '" + arrayList_PreviewServices.get(i)+ "'");
                    Log.d("000696", "FORM CODE : " + mno[0][0]);

                    switch (mno[0][0]) {
                        case "1":
                            a = true;
                            Log.d("000696", "OPD FORM OPEN ");
                            break;

                        case "4":
                            b = true;
                            Log.d("000696", "CBE FORM OPEN ");
                            break;

                        case "5":
                            c = true;
                            Log.d("000696", "Avail Services ");
                            break;
                        default:
                    }
                }

                if (a == true && b == true && c == true) {
                    Log.d("000696", "WRONG Services: ");
                    final Snackbar snackbar = Snackbar.make(v, "Please select correct services", Snackbar.LENGTH_SHORT);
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
                    snackbar.setDuration(3000);
                    snackbar.show();

                } else if (a == true && b == false && c == false) {
                    Log.d("000696", "OPD FORMs Servce ");

                    form_code="1";
                    insert_db(v);

                } else if (a == false && b == true && c == false) {
                    Log.d("000696", "OPD FORMs CBE  ");

                    form_code="4";
                    insert_db(v);

                } else if (a == false && b == false && c == true) {
                    Log.d("000696", "ONLY RATE FORMs  ");

                    form_code="5";
                    insert_db_2(v);
                } else {

                    final Snackbar snackbar = Snackbar.make(v, "Please select correct services", Snackbar.LENGTH_SHORT);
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
                    snackbar.setDuration(3000);
                    snackbar.show();


                    Log.d("000696", "ELSEEEEEEEEEE ");
                }

                //insert_db(v);


            }
        });
    }
    public void insert_db(View v) {

        final String added_on = String.valueOf(System.currentTimeMillis());

        Lister ls = new Lister(Mother_OPDService_Activity.this);
        ls.createAndOpenDB();
        String[][] mData_billID = ls.executeReader("SELECT substr('000' || (SELECT count(*)+1 FROM SERVICESPROVIDED), -3, 3)");
        Log.d("000333", "Bill ID:  " + mData_billID[0][0]);
        final String Billing_ID = TodayDate + "-" + mData_billID[0][0];


        if (etDiscount.getText().toString().isEmpty())
        {
            etDiscount.setText("0");
        }
        else{
        }

        for (int i = 0; i < arrayList_PreviewServices.size(); i++) {

            try {


                SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Calendar c = Calendar.getInstance();
                final String datetime = dates.format(c.getTime());


                JSONObject jobj = new JSONObject();
                jobj.put("lat", "" + "0.0");
                jobj.put("lng", "" + "0.0");
                jobj.put("ServiceName", "" + service_name.toString());
                jobj.put("ConductedBy", "" + String.valueOf(spDoctor.getSelectedItem()));
                jobj.put("ConductedBy_pos", "" + String.valueOf(spDoctor.getSelectedItemPosition() - 1));
                jobj.put("Rate", "" + etRate.getText().toString());
                jobj.put("Discount", "" + etDiscount.getText().toString());
                jobj.put("TotalAmount", "" + etTotalAmount.getText().toString());
                jobj.put("Datetime", "" + datetime);
                jobj.put("FormCode", "" + form_code);
                jobj.put("AddedOn", "" + added_on);
                jobj.put("AddedBy", "" + login_useruid);

                String ans1 = "insert into SERVICESPROVIDED (bill_id, member_uid,service_code,service_name,service_rate,type,performed_by,total_amount,metadata,record_date,added_on,added_by,is_disable)" +
                        "values" +
                        "(" +
//                        "('" + TodayDate + "' || '-' || substr('000' || (SELECT count(*)+1 FROM SERVICESPROVIDED WHERE bill_id LIKE '" + TodayDate + "%'), -3, 3)) ," +
                        "'" + Billing_ID + "'," +
                        "'" + mother_uid + "'," +
                        "'" + arrayList_Rates.get(i).split("@")[0] + "'," +
                        "'" + arrayList_PreviewServices.get(i).toString() + "'," +
                        "'" + arrayList_Rates.get(i).split("@")[1] + "'," +
                        "'OPD'," +
                        "'" + String.valueOf(spDoctor.getSelectedItemPosition() - 1) + "'," +
                        "'" + etTotalAmount.getText().toString() + "'," +
                        "'" + jobj + "'," +
                        "'" + TodayDate + "'," +
                        "'" + added_on + "'," +
                        "'" + login_useruid + "'," +
                        "'0'" +
                        ")";

                Boolean res = ls.executeNonQuery(ans1);
                Log.d("000333", "Query: " + ans1);
                Log.d("000333", "SerProv Data: " + res.toString());

                if (res.toString().equalsIgnoreCase("true")) {
                    if (i == arrayList_PreviewServices.size() - 1) {
                        final Snackbar snackbar = Snackbar.make(v, "Service added successfully", Snackbar.LENGTH_SHORT);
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
                                Intent intent = new Intent(ctx, Mother_OPDForm_Activity.class);
                                intent.putExtra("u_id", mother_uid);
                                intent.putExtra("member_age", member_age);
                                intent.putExtra("bill_id", Billing_ID);
                                startActivity(intent);
                             /*   if (arrayList_PreviewServices.size() == 1)
                                {
                                    if (arrayList_PreviewServices.contains("Cholesterol"))
                                    {
                                        Log.d("000696", "ARRAYLIST CONTAIN CHOLESTEROL !!!!!!!!!!!!!!!!!! ");
                                        finish();
                                    }
                                    else{
                                        Log.d("000696", "ARRAYLIST NOT CONTAIN CHOLESTEROL *****************: ");
                                        Intent intent = new Intent(ctx, Mother_OPDForm_Activity.class);
                                        intent.putExtra("u_id", mother_uid);
                                        intent.putExtra("member_age", member_age);
                                        intent.putExtra("bill_id", Billing_ID);
                                        startActivity(intent);
                                    }
                                }

                                else{

                                    Log.d("000696", "ARRAYLIST SIZE > 1 ---------------------");
                                    Intent intent = new Intent(ctx, Mother_OPDForm_Activity.class);
                                    intent.putExtra("u_id", mother_uid);
                                    intent.putExtra("member_age", member_age);
                                    intent.putExtra("bill_id", Billing_ID);
                                    startActivity(intent);
                                }*/

                            }
                        }, 1200);

                    } else {
                        Log.d("000333", "INSERT ELSEEE: ");
                    }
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

            } catch (Exception e) {
                Log.d("000333", "ServicePro Err: " + e.getMessage());
            }
        }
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
    private void DialogSelectServices() {


        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.dialog_select_service, null);

        final AlertDialog alertD = new AlertDialog.Builder(this).create();
        alertD.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        alertD.setView(view);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();


//        arrayList_PreviewServices.clear();
        arrayList_SelectedServices.clear();
        // arrayList_Rates.clear();


        amount = 0;

        //Listview
        ListView lv = (ListView) view.findViewById(R.id.lv);
        lv.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        //TextVIew
        final TextView tvDone = (TextView) view.findViewById(R.id.tvDone);
        final TextView tvCancel = (TextView) view.findViewById(R.id.tvCancel);
        TextView tvRecord = (TextView) view.findViewById(R.id.tvRecord);


        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_multiple_choice, arrayList_SelectedServices);
        lv.setAdapter(adapter);



        try {
            final String[][] mData_service = ls.executeReader("SELECT name,form_code FROM DIC_SERVICERATES where form_code IN  (1,4,5)  AND active = '1' ORDER by (form_code) ASC");
            //Log.d("000696", "SerRate LEN:: " + mData_service.length);

          /*  lv.setDivider(new ColorDrawable(ctx.getResources().getColor(R.color.green_color)));
            lv.setDivider(new ColorDrawable(view.getResources().getColor(R.color.dark_blue_color)));   //0xAARRGGBB
            lv.setDividerHeight(1);*/

            for (int i = 0; i < mData_service.length; i++) {
                arrayList_SelectedServices.add(mData_service[i][0]);
            }

            adapter.notifyDataSetChanged();

            for (int i = 0; i < lv.getCount(); i++) {
                String serviceName = (String) lv.getItemAtPosition(i);
                if (arrayList_PreviewServices.contains(serviceName)) {
                    lv.setItemChecked(i, true); // Mark item as checked if it was selected before
                }
            }


        } catch (Exception ex) {
            Log.d("000333", "Exception :  " + ex.getMessage());
        }
        //Log.d("000696", "Initial ArraySize: " + arrayList_PreviewServices.size());



     /*   Log.d("000222", " Selectedd  " +  arrayList_PreviewServices.toString());
        try {
            SparseBooleanArray checked = lv.getCheckedItemPositions();
            Log.d("000222", " lv.getAdapter().getCount():  " +  lv.getAdapter().getCount());
            for (int i = 0; i < lv.getAdapter().getCount(); i++) {

               if (checked.get(i)){
                    Log.d("000222", " Lv Loop:  " +  i);
                    lv.setItemChecked(i, true);
                }
                else{
                    Log.d("000222", "ELSE Lv Loop:  " +  i);
                    lv.setItemChecked(i, false);
                }
            }
        } catch (Exception e) {
            Log.d("000222", "ExceptionSSSSSSSSSS:  " + e.getMessage());
        }*/


        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                // selected item
                selectedItem = ((TextView) view).getText().toString().split("@")[0];
                Log.d("000696", "Selected Item: " + selectedItem);

                try {
                    // if (arrayList_PreviewServices.contains(selectedItem)) {
                    if (arrayList_PreviewServices.toString().contains(selectedItem)) {
                        arrayList_PreviewServices.remove(selectedItem);
                        mData = ls.executeReader("SELECT uid,rate FROM DIC_SERVICERATES where name ='" + selectedItem + "' ");
                        //remove deselected item from the list of selected items
                        arrayList_Rates.remove(mData[0][0] + "@" + mData[0][1]);     //remove deselected item from the list of selected items

                        /// Log.d("000696", "ArrayList: " + arrayList_PreviewServices.toString());
                        Log.d("000696", "IF Array Size: " + arrayList_PreviewServices.size());
                        Log.d("000696", "IF ArrayList RATES: " + arrayList_Rates.toString());
                        Log.d("000696", "IF List Rate SIze: " + arrayList_Rates.size());
                    } else {
                        mData = ls.executeReader("SELECT uid,rate FROM DIC_SERVICERATES where name ='" + selectedItem + "' ");
                        arrayList_PreviewServices.add(selectedItem); //add selected item to the list of selected items
                        arrayList_Rates.add(mData[0][0] + "@" + mData[0][1]);
                        // Log.d("000696", "ArrayList: " + arrayList_PreviewServices.toString());
                        Log.d("000696", "ELSE Array Size: " + arrayList_PreviewServices.size());
                        Log.d("000696", "ELSE ArrayList RATES: " + arrayList_Rates.toString());
                        Log.d("000696", "ELSE List Rate SIze: " + arrayList_Rates.size());
                    }

                } catch (Exception e) {
                    Log.d("000696", "Exception :  " + e.getMessage());
                }

            }
        });

        tvDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

              /*  if (arrayList_PreviewServices.isEmpty())
                {
                    Toast.makeText(ctx, "Please Select Service", Toast.LENGTH_SHORT).show();
                    return;
                }*/

                String selItems = "";
                for (String item : arrayList_PreviewServices) {
                    if (selItems == "") {
                        selItems = "- " + item;
                        service_name = item;

                    } else {
                        selItems += "\n" + "- " + item;
                        service_name += "," + item;

                    }
                }
                etServiceName.setText(selItems);

                for (int i = 0; i < arrayList_Rates.size(); i++) {
                    if (amount == 0) {
                        amount = Integer.parseInt(arrayList_Rates.get(i).split("@")[1]);
                        service_code = arrayList_Rates.get(i).split("@")[0];
                        service_rate = arrayList_Rates.get(i).split("@")[1];

                        Log.d("000696", "IF TOTAL RATEs:!!!!!!!!!! " + amount);
                    } else {
                        amount += Integer.parseInt(arrayList_Rates.get(i).split("@")[1]);
                        service_code += "," + arrayList_Rates.get(i).split("@")[0];
                        service_rate += "," + arrayList_Rates.get(i).split("@")[1];
                        Log.d("000696", "ELSE Total Rate: !!!!!!!! " + amount);
                    }
                }
                etRate.setText(String.valueOf(amount));
                ll_discount.setVisibility(View.VISIBLE);
                etTotalAmount.setText(String.valueOf(amount));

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
    public void insert_db_2(View v) {

        final String added_on = String.valueOf(System.currentTimeMillis());

        Lister ls = new Lister(Mother_OPDService_Activity.this);
        ls.createAndOpenDB();
        String[][] mData_billID = ls.executeReader("SELECT substr('000' || (SELECT count(*)+1 FROM SERVICESPROVIDED), -3, 3)");
        Log.d("000333", "Bill ID:  " + mData_billID[0][0]);
        Billing_ID_2 = TodayDate + "-" + mData_billID[0][0];

        if (etDiscount.getText().toString().isEmpty()) {
            etDiscount.setText("0");
        } else {

        }

        for (int i = 0; i < arrayList_PreviewServices.size(); i++) {

            try {


                SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Calendar c = Calendar.getInstance();
                final String datetime = dates.format(c.getTime());


                JSONObject jobj = new JSONObject();
                jobj.put("lat", "" + "0.0");
                jobj.put("lng", "" + "0.0");
                jobj.put("ServiceName", "" + service_name.toString());
                jobj.put("ConductedBy", "" + String.valueOf(spDoctor.getSelectedItem()));
                jobj.put("ConductedBy_pos", "" + String.valueOf(spDoctor.getSelectedItemPosition() - 1));
                jobj.put("Rate", "" + etRate.getText().toString());
                jobj.put("Discount", "" + etDiscount.getText().toString());
                jobj.put("TotalAmount", "" + etTotalAmount.getText().toString());
                jobj.put("Datetime", "" + datetime);
                jobj.put("FormCode", "" + "5");
                jobj.put("AddedOn", "" +  added_on);


                String ans1 = "insert into SERVICESPROVIDED (bill_id, member_uid,service_code,service_name,service_rate,type,performed_by,total_amount,metadata,record_date,added_on,added_by,is_disable)" +
                        "values" +
                        "(" +
//                        "('" + TodayDate + "' || '-' || substr('000' || (SELECT count(*)+1 FROM SERVICESPROVIDED WHERE bill_id LIKE '" + TodayDate + "%'), -3, 3)) ," +
                        "'" + Billing_ID_2 + "'," +
                        "'" + mother_uid + "'," +
                        "'" + arrayList_Rates.get(i).split("@")[0] + "'," +
                        "'" + arrayList_PreviewServices.get(i).toString() + "'," +
                        "'" + arrayList_Rates.get(i).split("@")[1] + "'," +
                        "'OPD'," +
                        "'" + String.valueOf(spDoctor.getSelectedItemPosition() - 1) + "'," +
                        "'" + etTotalAmount.getText().toString() + "'," +
                        "'" + jobj + "'," +
                        "'" + TodayDate + "'," +
                        "'" + added_on + "'," +
                        "'" + login_useruid + "'," +
                        "'0'" +
                        ")";

                Boolean res = ls.executeNonQuery(ans1);
                Log.d("000333", "Query: " + ans1);
                Log.d("000333", "SerProv Data: " + res.toString());

                if (res.toString().equalsIgnoreCase("true")) {
                    if (i == arrayList_PreviewServices.size() - 1) {
                        final Snackbar snackbar = Snackbar.make(v, "OPD Service added successfully", Snackbar.LENGTH_SHORT);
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

                                iv_home.setVisibility(View.GONE);
                                etServiceName.setEnabled(false);
                                etDiscount.setEnabled(false);
                                etRate.setEnabled(false);
                                etTotalAmount.setEnabled(false);
                                spDoctor.setEnabled(false);
                                btn_submit.setVisibility(View.GONE);
                                iv_receipt.setVisibility(View.VISIBLE);
                                iv_delete.setVisibility(View.VISIBLE);


                                iv_receipt.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        print_receipt();
                                    }
                                });

                                iv_delete.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        delete_services();
                                    }
                                });
                            }
                        }, 1200);

                    } else {
                        Log.d("000333", "INSERT ELSEEE: ");
                    }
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

            } catch (Exception e) {
                Log.d("000333", "ServicePro Err: " + e.getMessage());
            }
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

            mData_billing_print = ls.executeReader("SELECT t0.bill_id,t0.type,t0.service_name,t0.performed_by,t0.total_amount,t0.metadata,t1.name,t1.mr_no,t1.dob,t0.service_rate from SERVICESPROVIDED t0 " +
                    " INNER JOIN REGISTRATION t1 ON t0.member_uid =t1.member_uid" +
                    " where t0.member_uid='" + mother_uid + "' AND t0.bill_id ='"+Billing_ID_2+"'");
            Log.d("000256", "Length: " + mData_billing_print.length);


            jsonObject = new JSONObject(mData_billing_print[0][5]);
            selectedService = "";
            selectedRates = "";
            print_servicesNameAndRates = "";


            for (int i = 0; i < mData_billing_print.length; i++) {

             /*   Log.d("000256", "bill_id: " + mData_billing_print[i][0]);
                Log.d("000256", "type: " + mData_billing_print[i][1]);
                Log.d("000256", "service_name: " + mData_billing_print[i][2]);
                Log.d("000256", "performed_by: " + mData_billing_print[i][3]);
                Log.d("000256", "total: " + mData_billing_print[i][4]);
                Log.d("000256", "NAME: " + mData_billing_print[0][6]);
                Log.d("000256", "MRNumber: " + mData_billing_print[0][7]);
                Log.d("000256", "DOB: " + mData_billing_print[0][8]);
                Log.d("000256", "Ser_Rates: " + mData_billing_print[i][9]);*/

                if (selectedService == "") {
                    selectedService = mData_billing_print[i][2];
                    selectedRates = mData_billing_print[i][9];
//                    print_servicesNameAndRates=  mData_billing_print[i][2]+"      "+" Rs " +mData_billing_print[i][9];

//                    if (mData_billing_print[i][])
                    print_servicesNameAndRates +=  padddString(mData_billing_print[i][2], mData_billing_print[i][9])+ "\n";

                    Log.d("000256", "selectedService IF: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate IF: " + print_servicesNameAndRates);

                } else {
                    selectedService += "\n" + mData_billing_print[i][2];
                    selectedRates += "\n" + mData_billing_print[i][9];
//                    print_servicesNameAndRates += "\n" + mData_billing_print[i][2]+"                 "+" Rs. " +mData_billing_print[i][9];
                    print_servicesNameAndRates +=  padddString(mData_billing_print[i][2], mData_billing_print[i][9])+ "\n";

                    Log.d("000256", "selectedService  ELSE: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate ELSE: " + print_servicesNameAndRates);
                }
            }
            tvBillingId.setText(mData_billing_print[0][0]);
            tvType.setText(mData_billing_print[0][1]);
            tvServiceName.setText(selectedService);
            tvConductedBy.setText(jsonObject.getString("ConductedBy"));
            tvTotalDiscount.setText(jsonObject.getString("Discount"));
            tvTotalRate.setText(mData_billing_print[0][4] +" Rs");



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

              /*  SimpleDateFormat dates = new SimpleDateFormat("dd-MM-yy");
                final Calendar c = Calendar.getInstance();
                String bill_date= dates.format(c.getTime());

                SimpleDateFormat time = new SimpleDateFormat("hh:mm aa");
                final Calendar cal = Calendar.getInstance();
                String bill_time = time.format(cal.getTime());

                try {



                    String dataToPrint=
                            //"$big$                                "+bill_datetime+"$intro$" +
                            "$big$"+bill_date+"                                "+bill_time+"$intro$" +
                                    "$bighw$      Outreach App$intro$" +
                                    "$intro$" +
                                    "$intro$" +
                                    "$big$Bill#"+Billing_ID_2+"$intro$" +
                                    "MR Number: "+mData_billing_print[0][7]+"$intro$" +
                                    "Patient Name: "+mData_billing_print[0][6]+"$intro$" +
                                    "DOB: "+mData_billing_print[0][8]+"$intro$$intro$" +
                                    "Type: OutPatient Department$intro$$intro$" +
                                    "------------------------------------------------$intro$" +
                                    "Item                                       Price$intro$" +
                                    "------------------------------------------------$intro$" +
                                    //""+selectedService+"              Rs.   "+print_servicesRates+"" +
                                    ""+print_servicesNameAndRates+"               $intro$" +
                                    "------------------------------------------------$intro$" +
                                    padString("Subtotal", jsonObject.getString("Rate"))+"$intro$" +
//                            "Subtotal                               Rs.   "+jsonObject.getString("Rate")+"$intro$" +
//                            "Discount                               Rs.   "+jsonObject.getString("Discount")+"$intro$" +
                                    padString("Discount", jsonObject.getString("Discount"))+"$intro$" +
                                    "------------------------------------------------$intro$" +
                                    padString("Total", mData_billing_print[0][4])+"$intro$" +
//                            "Total                                  Rs.   "+mData_billing_print[0][4]+"$intro$" +
                                    "------------------------------------------------$intro$" +
                                    "$intro$" +
                                    "$intro$" +
                                    "$intro$" +
                                    //  "              Thank You$intro$$intro$$cut$";
                                    "$bigh$                 Thank You$intro$$intro$$intro$$intro$$intro$$intro$$intro$$intro$$cut$";

                    Log.d("000256", "Print Data: " +dataToPrint );

                    Intent intentPrint = new Intent();
                    intentPrint.setAction(Intent.ACTION_SEND);
                    intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
                    intentPrint.setType("text/plain");

                    startActivity(intentPrint);

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            finish();
                        }
                    },2000);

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
                    "Bill#: " + Billing_ID_2 + "\n" +
                    "MR Number: " + mData_billing_print[0][7] + "\n" +
                    "Patient Name: " + mData_billing_print[0][6] + "\n" +
                    "DOB: " + mData_billing_print[0][8] + "\n\n" +
                    "Type: OutPatient Department\n\n" +

                    "-----------------------------------------------\n" +
                    "Item                                  Price\n" +
                    "-----------------------------------------------\n" +

                    print_servicesNameAndRates +

                    "-----------------------------------------------\n" +
                    padddString("Subtotal", jsonObject.getString("Rate")) + "\n" +
                    padddString("Discount", jsonObject.getString("Discount")) + "\n" +

                    "-----------------------------------------------\n" +
                    padddString("Total", mData_billing_print[0][4]) + "\n" +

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

    public static String padString(String item,  String price) {

//        String[] x = item.split("[-]");
        int length = 48;
        String content = "";
        int sub = 0;
        if(item.length() > 39) {
            String[] t = item.split("-");
            sub = t[1].length();
            item = item.replace("-", "-$intro$");
        }
        content += item;
        String priceF = "Rs."+String.format("%5s", price);
        int spaces = length - (sub == 0 ? content.length() : sub);
        Log.d("0002560", "Spaces: " + spaces);
        Log.d("0002560", "content: " + content.length());
        Log.d("0002560", "price: " + priceF.length());

        content += String.format("%"+String.valueOf(spaces)+"s", priceF);
        return content;


    }
    private void delete_services() {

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
                    String delete = "DELETE from SERVICESPROVIDED where bill_id='" + Billing_ID_2 + "'";
                    Boolean query = ls.executeNonQuery(delete);
                    Log.d("000444", "DELETED Query: " + query);

                    if (query == true) {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.service_layout), "OPD Services deleted successfully", Snackbar.LENGTH_SHORT);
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
                                Intent intent = new Intent(ctx, Mother_OPDRecordList_Activity.class);
                                intent.putExtra("u_id", mother_uid);
                                startActivity(intent);
                            }
                        }, 1500);

                    } else {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.service_layout), "Something wrong", Snackbar.LENGTH_SHORT);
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
        negativeButton.setTextColor(getResources().getColor(R.color.dark_blue_color));
        // provides login_dialog_shape implementation to negative button click
        negativeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toast.makeText(getApplicationContext(),"Work ok Cancel",Toast.LENGTH_SHORT).show();
                alertDialog.dismiss();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        ls = new Lister(ctx);
        ls.createAndOpenDB();
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }
}

