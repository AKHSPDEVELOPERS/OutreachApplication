package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildOPDActivities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Handler;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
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
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildSHSActivities.Child_SHSForm_Activity;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;


public class Child_OPDService_Activity extends AppCompatActivity {

    Context ctx = Child_OPDService_Activity.this;

    EditText etServiceName, etRate, etDiscount, etTotalAmount;
    Spinner spDoctor;
    Button btn_submit;
    ImageView iv_home;

    String child_uid, TodayDate, login_useruid;
   /* double latitude;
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


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_OPDService_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            Log.d("000333", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000333", "Shared Err:" + e.getMessage());
        }

       /* try {
            serviceLocation = new ServiceLocation(ctx);
            serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocation.callAsynchronousTask();
        } catch (Exception e) {
            Log.d("000333", "GPS Service Err:  " + e.getMessage());
        }*/

        //ImageView
        iv_home = findViewById(R.id.iv_home);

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
                try {
                    if (etDiscount.getText().toString().length() > 0) {
                        String total_amount = String.valueOf(Integer.parseInt(etRate.getText().toString()) - Integer.parseInt(etDiscount.getText().toString()));
                        etTotalAmount.setText(total_amount);
                    } else {
                        etTotalAmount.setText(String.valueOf(amount));
                    }

                } catch (Exception e) {
                    Log.d("000654", "Err: " + e.getMessage());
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

//                InputMethodManager inputMethodManager = (InputMethodManager) getApplicationContext().getSystemService(Activity.INPUT_METHOD_SERVICE);
//                inputMethodManager.hideSoftInputFromWindow(Child_OPDService_Activity.this.getCurrentFocus().getWindowToken(), 0);


                if (etServiceName.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Service Name.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spDoctor.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Conducted By.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                if (etRate.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Amount.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

              /*  if (serviceLocation.showCurrentLocation() == true) {
                    latitude = serviceLocation.getLatitude();
                    longitude = serviceLocation.getLongitude();
                    Log.d("000333", " latitude: " + latitude);
                    Log.d("000333", " longitude: " + longitude);
                } else {

                    serviceLocation.doAsynchronousTask.cancel();
                    try {
                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();

                        String[][] mData = ls.executeReader("SELECT max(added_on),metadata,count(*) from SERVICESPROVIDED");

                        if (Integer.parseInt(mData[0][2]) > 0) {
                            JSONObject jsonObject = new JSONObject(mData[0][1]);
                            Log.d("000333", "  Last Latitude: " + jsonObject.getString("lat"));
                            Log.d("000333", "  Last Longitude: " + jsonObject.getString("lng"));

                            latitude = Double.parseDouble(jsonObject.getString("lat"));
                            longitude = Double.parseDouble(jsonObject.getString("lng"));

                            Toast.makeText(ctx, "Data GPS", Toast.LENGTH_SHORT).show();
                        } else {
                            latitude = Double.parseDouble("0.0");
                            longitude = Double.parseDouble("0.0");
                            Toast.makeText(ctx, "Not Data GPS", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Log.d("000333", "Read SERVICESPROVIDED Error Catch: " + e.getMessage());
                    }
                }*/

                insert_db(v);

                //                try{
//
//                    Lister ls = new Lister(Child_OPDService_Activity.this);
//                    ls.createAndOpenDB();
//                    String[][] mData_billID = ls.executeReader("SELECT substr('000' || (SELECT count(*)+1 FROM SERVICESPROVIDED), -3, 3)");
//                    Log.d("000333", "Bill ID:  " + mData_billID[0][0]);
//                    final String Billing_ID = TodayDate + "-" + mData_billID[0][0];
//
//
//                    ////////////Save services data in shared pref
//                    SharedPreferences prefw = getApplicationContext().getSharedPreferences("Child_OPD", 0); // 0 - for private mode
//                    SharedPreferences.Editor editorw = prefw.edit();
//                    editorw.putString("service_name", userName);
//                    editorw.putString("login_userid", login_useruid);
//
//                    username = userName;
//                    //  editorw.putString("password", mData[0][2]);
//                    editorw.apply();
//                }
//                catch (Exception e)
//                {
//
//                }

            }
        });
    }


    public void insert_db(View v) {

        final String added_on = String.valueOf(System.currentTimeMillis());

        Lister ls = new Lister(Child_OPDService_Activity.this);
        ls.createAndOpenDB();
        String[][] mData_billID = ls.executeReader("SELECT substr('000' || (SELECT count(*)+1 FROM SERVICESPROVIDED), -3, 3)");
        Log.d("000333", "Bill ID:  " + mData_billID[0][0]);
        final String Billing_ID = TodayDate + "-" + mData_billID[0][0];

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


                String ans1 = "insert into SERVICESPROVIDED (bill_id, member_uid,service_code,service_name,service_rate,type,performed_by,total_amount,metadata,record_date,added_on)" +
                        "values" +
                        "(" +
//                        "('" + TodayDate + "' || '-' || substr('000' || (SELECT count(*)+1 FROM SERVICESPROVIDED WHERE bill_id LIKE '" + TodayDate + "%'), -3, 3)) ," +
                        "'" + Billing_ID + "'," +
                        "'" + child_uid + "'," +
                        "'" + arrayList_Rates.get(i).split("@")[0] + "'," +
                        "'" + arrayList_PreviewServices.get(i).toString() + "'," +
                        "'" + arrayList_Rates.get(i).split("@")[1] + "'," +
                        "'OPD'," +
                        "'" + String.valueOf(spDoctor.getSelectedItemPosition() - 1) + "'," +
                        "'" + etTotalAmount.getText().toString() + "'," +
                        "'" + jobj + "'," +
                        "'" + TodayDate + "'," +
                        "'" + added_on + "'" +
                        ")";

                Boolean res = ls.executeNonQuery(ans1);
                Log.d("000333", "Query: " + ans1);
                Log.d("000333", "SerProv Data: " + res.toString());

                if (res.toString().equalsIgnoreCase("true")) {
                    if (i == arrayList_PreviewServices.size() - 1) {
                        final Snackbar snackbar = Snackbar.make(v, "Service added successfully.", Snackbar.LENGTH_SHORT);
                        View mySbView = snackbar.getView();
                        mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                        mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                        TextView textView = mySbView.findViewById(android.support.design.R.id.snackbar_text);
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
                                Intent intent = new Intent(ctx, Child_OPDForm_Activity.class);
                                intent.putExtra("u_id", child_uid);
                                intent.putExtra("bill_id", Billing_ID);
                                startActivity(intent);

                            }
                        }, 1200);

                    } else {
                        Log.d("000333", "INSERT ELSEEE: ");
                    }
                } else {
                    final Snackbar snackbar = Snackbar.make(v, "Something wrong.", Snackbar.LENGTH_SHORT);
                    View mySbView = snackbar.getView();
                    mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                    mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                    TextView textView = mySbView.findViewById(android.support.design.R.id.snackbar_text);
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

        final Lister ls = new Lister(ctx);
        ls.createAndOpenDB();
        try {
            String[][] mData_service = ls.executeReader("SELECT name FROM DIC_SERVICERATES");
            Log.d("000696", "SerRate LEN:: " + mData_service.length);
            for (int i = 0; i < mData_service.length; i++) {
                arrayList_SelectedServices.add(mData_service[i][0]);
            }

            adapter.notifyDataSetChanged();

        } catch (Exception ex) {
            Log.d("000333", "Exception :  " + ex.getMessage());
        }
        Log.d("000696", "Initial ArraySize: " + arrayList_PreviewServices.size());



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
                Log.d("000696", "SSSSSSSSSSSSSSSSSSSSSSS: " + selectedItem);

                try {
                    // if (arrayList_PreviewServices.contains(selectedItem)) {
                    if (arrayList_PreviewServices.toString().contains(selectedItem)) {
                        arrayList_PreviewServices.remove(selectedItem);     //remove deselected item from the list of selected items
                        arrayList_Rates.remove(mData[0][0] + "@" + mData[0][1]);     //remove deselected item from the list of selected items

                        Log.d("000696", "ArrayList: " + arrayList_PreviewServices.toString());
                        Log.d("000696", "IF Array Size: " + arrayList_PreviewServices.size());

                        Log.d("000696", "IF ArrayList RATES: " + arrayList_Rates.toString());
                        Log.d("000696", "IF List Rate SIze: " + arrayList_Rates.size());
                    } else {
                        mData = ls.executeReader("SELECT uid,rate FROM DIC_SERVICERATES where name ='" + selectedItem + "' ");
                        arrayList_PreviewServices.add(selectedItem); //add selected item to the list of selected items
                        arrayList_Rates.add(mData[0][0] + "@" + mData[0][1]);
                        Log.d("000696", "ArrayList: " + arrayList_PreviewServices.toString());
                        Log.d("000696", "ELSE Array Size: " + arrayList_PreviewServices.size());
                        Log.d("000696", "ArrayList RATES: " + arrayList_Rates.toString());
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

                if (arrayList_PreviewServices.isEmpty()) {
                    Toast.makeText(ctx, "Please Select Service.", Toast.LENGTH_SHORT).show();
                    return;
                }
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

    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }
}

