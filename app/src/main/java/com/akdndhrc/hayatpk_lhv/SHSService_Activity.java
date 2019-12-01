package com.akdndhrc.hayatpk_lhv;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;

import com.akdndhrc.hayatpk_lhv.LHV_App.ChildDashboardActivities.ChildSHSActivities.Child_SHSForm_Activity;
import com.akdndhrc.hayatpk_lhv.LHV_App.HomePage_Activity;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class SHSService_Activity extends AppCompatActivity {

    Context ctx = SHSService_Activity.this;

    EditText etRate;
    Spinner spService, spDoctor;
    Button btn_submit;
    ImageView iv_home;

    String child_uid, TodayDate, login_useruid;
    double latitude;
    double longitude;
    ServiceLocation serviceLocation;
    

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, SHSService_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            Log.d("000321", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000321", "Shared Err:" + e.getMessage());
        }

        try {
            serviceLocation = new ServiceLocation(ctx);
            serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocation.callAsynchronousTask();
        } catch (Exception e) {
            Log.d("000321", "GPS Service Err:  " + e.getMessage());
        }

        //ImageView
        iv_home = findViewById(R.id.iv_home);

        //EditText
        etRate = findViewById(R.id.et_Rate);
      
        //Spinner
//        spService = findViewById(R.id.spService);
//        spDoctor = findViewById(R.id.spDoctor);
//
        //Button
        btn_submit = findViewById(R.id.btn_submit);


      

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

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

              

                if (spService.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Service Name.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spDoctor.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Doctor Name.", Snackbar.LENGTH_SHORT);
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

                Intent intent = new Intent(ctx, Child_SHSForm_Activity.class);
                intent.putExtra("u_id", child_uid);
                startActivity(intent);

  /*              if (serviceLocation.showCurrentLocation() == true) {
                    latitude = serviceLocation.getLatitude();
                    longitude = serviceLocation.getLongitude();
                    Log.d("000321", " latitude: " + latitude);
                    Log.d("000321", " longitude: " + longitude);
                } else {

                    serviceLocation.doAsynchronousTask.cancel();
                    try {
                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();

                        String[][] mData = ls.executeReader("SELECT max(added_on),metadata,count(*) from OPD");

                        if (Integer.parseInt(mData[0][2]) >  0 ) {
                            JSONObject jsonObject = new JSONObject(mData[0][1]);
                            Log.d("000321", "  Last Latitude: " + jsonObject.getString("lat"));
                            Log.d("000321", "  Last Longitude: " + jsonObject.getString("lng"));

                            latitude = Double.parseDouble(jsonObject.getString("lat"));
                            longitude = Double.parseDouble(jsonObject.getString("lng"));

                            Toast.makeText(ctx, "Data GPS", Toast.LENGTH_SHORT).show();
                        } else {
                            latitude = Double.parseDouble("0.0");
                            longitude = Double.parseDouble("0.0");
                            Toast.makeText(ctx, "Not Data GPS", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {

                        Log.d("000321", "Read OPD Error Catch: " + e.getMessage());
                    }
                }

                try {
                    Lister ls = new Lister(SHSService_Activity.this);
                    ls.createAndOpenDB();

                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());


                    JSONObject jobj = new JSONObject();
                    jobj.put("lat", "" + String.valueOf(latitude));
                    jobj.put("lng", "" + String.valueOf(longitude));
                    jobj.put("spService", "" + String.valueOf(spService.getSelectedItem()));
                    jobj.put("spService_pos", "" + String.valueOf(spService.getSelectedItemPosition() - 1));
                    jobj.put("spDoctor", "" + String.valueOf(spDoctor.getSelectedItem()));
                    jobj.put("spDoctor_pos", "" + String.valueOf(spDoctor.getSelectedItemPosition() - 1));

                    jobj.put("datetime", "" + datetime);

                    String added_on = String.valueOf(System.currentTimeMillis());


                    String ans1 = "insert into Billing (member_uid, patient_condition, treatment_given, morbidity, referred, facility_name, referral_reason, performed_by,metadata,record_date,added_by,is_synced,added_on)" +
                            "values" +
                            "(" +
                            "'" + child_uid + "'," +
                            "'" + String.valueOf(spService.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(spDoctor.getSelectedItemPosition() - 1) + "'," +
                            "'" + etRate.getText().toString() + "'," +
                            "service uid," +
                            "service rate," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + login_useruid + "'," +
                            "'0'," +
                            "'" + added_on + "'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000321", "Query: " + ans1);
                    Log.d("000321", "Billing Data: " + res.toString());

                    Toast.makeText(SHSService_Activity.this, "Data Saved Successfully..", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Log.d("000321", "Service Err: " + e.getMessage());
                } finally {
                    finish();
                }
*/
            }
        });
    }


    private void spinner_data() {


        //////////////////////Select Service Name  ////////////////////////////////////
        try {

            final Lister ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select name from SERVICERATES where type= 'OPD'");

            List a = new ArrayList();
            for(int i=0; i<mData.length; i++){
                a.add(mData[i][0]);
            }

            Log.d("000321", "SpFacility name: "+a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spService.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_custom,
                            ctx));

            spService.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    if (spService.getSelectedItemPosition() > 0)
                    {
                        String[][] mData_rate = ls.executeReader("Select rate from SERVICERATES where name= '"+spService.getSelectedItem().toString()+"'");
                        etRate.setText(mData_rate[0][0]);
                    }
                    else{
                    }

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000321", "Error spService:  " + e.getMessage());
        }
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
            Log.d("000321", "Error spDoctor:  " + e.getMessage());
        }
    }

    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }
}

