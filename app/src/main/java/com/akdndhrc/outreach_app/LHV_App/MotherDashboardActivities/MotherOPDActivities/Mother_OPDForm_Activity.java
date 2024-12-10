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

import android.text.Html;
import android.util.Log;
import android.view.KeyEvent;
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
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.rey.material.widget.CheckBox;


import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Mother_OPDForm_Activity extends Activity {

    Context ctx = Mother_OPDForm_Activity.this;

    EditText et_PatientCondition, et_TreatmentGiven, et_Morbidity;
    Spinner spReferred, spFacilityName, spReferralReason, spPerformedBy;
    Button btn_submit;
    LinearLayout ll_FacilityName;
    ImageView iv_home, iv_receipt;
    TextView tvCancel, tvRecord;

    String mother_uid, TodayDate, login_useruid, bill_id;
   /* double latitude;
    double longitude;
    ServiceLocation serviceLocation;*/

    ListView lv;
    SearchView searchView;
    ArrayAdapter<String> adapter;
    ArrayList<String> arrayList_PreviewMorbidity;
    ArrayList<String> arrayList_SelectedMorbidity;
    String[][] mData_search;
    String morbidity="", print_servicesName;
    String[][] mData_billing;
    String selectedService, selectedRates, print_servicesNameAndRates;
    JSONObject jsonObject;

    CheckBox cb_No, cb_Yes;
    RelativeLayout rl_CBE;
    EditText et_CBEReason;
    String[][] mData_CBE;
    String cbe_status="-1";

    LinearLayout ll_PatientComplain,ll_TreatmentGiven,ll_Morbidity;

    private ArrayList<String> selectedMorbidity_arrayList = new ArrayList<>();  // To store selected items


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_opd_activity);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_OPDForm_Activity.class));


        mother_uid = getIntent().getExtras().getString("u_id");
        bill_id = getIntent().getExtras().getString("bill_id");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
         //   Log.d("000444", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000444", "Shared Err:" + e.getMessage());
        }

        /*try {
            serviceLocation = new ServiceLocation(ctx);
            serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocation.callAsynchronousTask();
        } catch (Exception e) {
            Log.d("000444", "GPS Service Err:  " + e.getMessage());
        }*/

        //ImageView
        iv_home = findViewById(R.id.iv_home);
        iv_receipt = findViewById(R.id.iv_receipt);
        iv_home.setVisibility(View.GONE);

        //EditText
        et_PatientCondition = findViewById(R.id.et_PatientCondition);
        et_TreatmentGiven = findViewById(R.id.et_TreatmentGiven);
        et_Morbidity = findViewById(R.id.et_Morbidity);


        //Spinner
        spReferred = findViewById(R.id.spReferred);
        //spFacilityName = findViewById(R.id.spFacilityName);
        spReferralReason = findViewById(R.id.spReferralReason);
        spPerformedBy = findViewById(R.id.spPerformedBy);

        //Button
        btn_submit = findViewById(R.id.btn_submit);


        //LinearLayout
      // ll_FacilityName = findViewById(R.id.ll_FacilityName);
        ll_PatientComplain = findViewById(R.id.ll_PatientComplain);
        ll_TreatmentGiven = findViewById(R.id.ll_TreatmentGiven);
        ll_Morbidity = findViewById(R.id.ll_Morbidity);


        //Relative Layout
        rl_CBE = findViewById(R.id.rl_CBE);


        //Edittext
        et_CBEReason = findViewById(R.id.et_CBEReason);

        //Checkbox
        cb_Yes = findViewById(R.id.cb_Yes);
        cb_No = findViewById(R.id.cb_No);


        et_Morbidity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openMorbidityDialog();
                //DialogMorbidity();
            }
        });



        spinner_data();

        check_CBE_Status();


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


        //checkbox

        cb_Yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (cb_Yes.isChecked()) {
                    cbe_status="1";
                  //  et_CBEReason.setVisibility(View.VISIBLE);
                    Log.d("000987","IF ELSE: " );
                }

                cb_No.setChecked(false);

                Log.d("000987","CBE Status: " +cbe_status);
            }
        });

        cb_No.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cb_No.isChecked()) {
                    cbe_status="0";
                  //  et_CBEReason.setVisibility(View.GONE);
                }
                cb_Yes.setChecked(false);

                Log.d("000987","CBE Status: " +cbe_status);
            }
        });

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {

//                InputMethodManager inputMethodManager = (InputMethodManager) getApplicationContext().getSystemService(Activity.INPUT_METHOD_SERVICE);
//                inputMethodManager.hideSoftInputFromWindow(Mother_OPDForm_Activity.this.getCurrentFocus().getWindowToken(), 0);


                if (mData_CBE != null && mData_CBE[0][1].equalsIgnoreCase("0"))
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
                if (spPerformedBy.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Performed By", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                //pbProgress_card.setVisibility(View.VISIBLE);

             /*   if (serviceLocation.showCurrentLocation() == true) {
                    latitude = serviceLocation.getLatitude();
                    longitude = serviceLocation.getLongitude();
                    Log.d("000444", " latitude: " + latitude);
                    Log.d("000444", " longitude: " + longitude);
                } else {

                    serviceLocation.doAsynchronousTask.cancel();
                    try {
                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();

                        String[][] mData = ls.executeReader("SELECT max(added_on),metadata,count(*) from OPD");

                        if (Integer.parseInt(mData[0][2]) > 0) {
                            JSONObject jsonObject = new JSONObject(mData[0][1]);
                            Log.d("000444", "  Last Latitude: " + jsonObject.getString("lat"));
                            Log.d("000444", "  Last Longitude: " + jsonObject.getString("lng"));

                            latitude = Double.parseDouble(jsonObject.getString("lat"));
                            longitude = Double.parseDouble(jsonObject.getString("lng"));

                            Toast.makeText(ctx, "Data GPS !!!", Toast.LENGTH_SHORT).show();
                        } else {
                            latitude = Double.parseDouble("0.0");
                            longitude = Double.parseDouble("0.0");
                            Toast.makeText(ctx, "Not Data GPS !!!", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {

                        Log.d("000444", "Read OPD Error Catch: " + e.getMessage());
                    }
                }*/


                try {
                    Lister ls = new Lister(Mother_OPDForm_Activity.this);
                    ls.createAndOpenDB();

                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());

                    String added_on = String.valueOf(System.currentTimeMillis());

                    JSONObject jobj = new JSONObject();
                    jobj.put("lat", "" + "0.0");
                    jobj.put("lng", "" + "0.0");
                    jobj.put("Morbidity", "" + morbidity.toString());
                    jobj.put("CBEStatus", "" + cbe_status);
                   // jobj.put("CBEReason", "" + et_CBEReason.getText().toString());
                    jobj.put("PerformedBy", "" + String.valueOf(spPerformedBy.getSelectedItem()));
                    jobj.put("PerformedBy_pos", "" + String.valueOf(spPerformedBy.getSelectedItemPosition() - 1));
                    jobj.put("Datetime", "" + datetime);
                    jobj.put("AddedOn", "" + added_on);
                    jobj.put("MorbidityList", "" + selectedMorbidity_arrayList.toString());
                    jobj.put("AddedBy", "" + login_useruid);


                    String ans1 = "insert into OPD (bill_id, member_uid, patient_condition, treatment_given, morbidity, performed_by, metadata, record_date, added_by, is_synced, added_on,is_disable)" +
                            "values" +
                            "(" +
                            "'" + bill_id + "'," +
                            "'" + mother_uid + "'," +
                            "'" + et_PatientCondition.getText().toString() + "'," +
                            "'" + et_TreatmentGiven.getText().toString() + "'," +
                            "'" + morbidity.toString() + "'," +
                            "'" + String.valueOf(spPerformedBy.getSelectedItemPosition() - 1) + "'," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + login_useruid + "'," +
                            "'0'," +
                            "'" + added_on + "'," +
                            "'0'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000444", "Query: " + ans1);
                    Log.d("000444", "MOther OPD Data: " + res.toString());


                    if (res.toString().equalsIgnoreCase("true")) {
                        final Snackbar snackbar = Snackbar.make(v, "Data saved successfully", Snackbar.LENGTH_SHORT);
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


                } catch (Exception e) {
                    //    pbProgress_card.setVisibility(View.GONE);
                    Log.d("000444", "OPD Err: " + e.getMessage());
                    Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
                } finally {
                }

            }
        });
    }

    private void check_CBE_Status() {

        try{
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();
            mData_CBE = ls.executeReader("SELECT t0.service_name,t1.gender from SERVICESPROVIDED t0 " +
                    " INNER JOIN REGISTRATION t1 ON t0.member_uid =t1.member_uid" +
                    " where t0.member_uid='" + mother_uid + "' AND t0.bill_id ='" + bill_id + "' AND t0.service_code ='111' ");

            if (mData_CBE != null)
            {
                if (mData_CBE[0][1].equalsIgnoreCase("0"))
                {
                    Log.d("000444", "IF: ") ;
                    ll_PatientComplain.setVisibility(View.GONE);
                    ll_TreatmentGiven.setVisibility(View.GONE);
                    ll_Morbidity.setVisibility(View.GONE);
                    rl_CBE.setVisibility(View.VISIBLE);
                }
                else{
                    Log.d("000444", "ELSE: ") ;
                    rl_CBE.setVisibility(View.GONE);
                }

            }
            else{

            }
        }
        catch (Exception e)
        {
            Log.d("000444", "CBE Err: " + e.getMessage());
        }

    }

    private void spinner_data() {


        ///////////////////////Select spReferred  ////////////////////////////////////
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
            Log.d("000444", "Error spReferred:  " + e.getMessage());
        }


       /* //////////////////////Select Facility Name  ////////////////////////////////////
        try {

            Utils.setSpinnerFacilityName(ctx, spFacilityName);
            spFacilityName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    Log.d("000444", "==position== " + position);

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000444", "Error spFacilityName:  " + e.getMessage());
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
            Log.d("000444", "Error spReferralReason:  " + e.getMessage());
        }*/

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

              /*  SimpleDateFormat dates = new SimpleDateFormat("dd-MM-yy");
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

                  //  Log.d("000256", "Print Data: " + dataToPrint);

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
                String selItems = "";
                for (String item : arrayList_PreviewMorbidity) {
                    if (selItems == "") {
                        selItems = "- " + item;
                        morbidity = item;

                    } else {
                        selItems += "\n" + "- " + item;
                        morbidity += "," + item;

                    }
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
                    Lister ls = new Lister(ctx);
                    ls.createAndOpenDB();
                    String delete = "DELETE from SERVICESPROVIDED where bill_id='" + bill_id + "'";
                    Boolean query = ls.executeNonQuery(delete);
                    Log.d("000444", "DELETED Query: " + query);

                    if (query == true) {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.mother_opd), "Services deleted successfully", Snackbar.LENGTH_SHORT);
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
                        }, 1200);
                    } else {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.child_opd), "Something wrong", Snackbar.LENGTH_SHORT);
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
            if (selectedMorbidity_arrayList.contains(diseaseList.get(i))) {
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
                Log.d("000", "onClick: " + selectedMorbidity_arrayList.toString());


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
}


