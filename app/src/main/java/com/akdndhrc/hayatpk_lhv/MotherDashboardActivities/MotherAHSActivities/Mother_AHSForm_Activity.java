package com.akdndhrc.hayatpk_lhv.MotherDashboardActivities.MotherAHSActivities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.DashboardActivities.HomePage_Activity;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.DefaultExceptionHandler;
import com.akdndhrc.hayatpk_lhv.NothingSelectedSpinnerAdapter;
import com.akdndhrc.hayatpk_lhv.R;
import com.akdndhrc.hayatpk_lhv.Utils;

import net.sqlcipher.database.SQLiteDatabase;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Mother_AHSForm_Activity extends AppCompatActivity {

    Context ctx = Mother_AHSForm_Activity.this;

    EditText et_BMI, et_BP,et_BloodGlucoseLevel,et_CholesterolLevel,et_HBLevel;
    Spinner  spReferred, spFacilityName, spReferralReason;
    Button btn_submit;
    LinearLayout ll_FacilityName;

    ImageView iv_home;

    String mother_uid, TodayDate, login_useruid;

    double latitude;
    double longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_ahs_form);


        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_AHSForm_Activity.class));


        mother_uid = getIntent().getExtras().getString("u_id");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            Log.d("000555", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000555", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_home = findViewById(R.id.iv_home);

        //EditText
        et_BMI = findViewById(R.id.et_BMI);
        et_BP = findViewById(R.id.et_BP);
        et_BloodGlucoseLevel = findViewById(R.id.et_BloodGlucoseLevel);
        et_CholesterolLevel = findViewById(R.id.et_CholesterolLevel);
        et_HBLevel = findViewById(R.id.et_HBLevel);

        //Spinner

        spReferred = findViewById(R.id.spReferred);
        spFacilityName = findViewById(R.id.spFacilityName);
        spReferralReason = findViewById(R.id.spReferralReason);

        //Button
        btn_submit = findViewById(R.id.btn_submit);

        //LinearLayout
        ll_FacilityName = findViewById(R.id.ll_FacilityName);

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });

        spinner_data();


        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (et_BMI.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Body Mass Index.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_BP.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter BP.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_BloodGlucoseLevel.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Blood Glucose Level.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_CholesterolLevel.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Cholesterol Level.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_HBLevel.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter HB Level.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                if (spReferred.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Referred.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spReferred.getSelectedItemPosition() == 2) {

                    if (spFacilityName.getSelectedItemPosition()==0)
                    {
                        final Snackbar snackbar = Snackbar.make(v, "Please Select Facility Name.", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    }
                    else{
                        Log.d("000999","ELSE SPFacility !!!!!!!!!!!!!");
                    }
                }
                else{
                    Log.d("000999","ELSE spReferred !!!!!!!!!!!!!!!");
                }

                if (spReferralReason.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Referral Reason.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                try {
                    Lister ls = new Lister(Mother_AHSForm_Activity.this);
                    SQLiteDatabase.loadLibs(ctx);
                    ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));


                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());


                    JSONObject jobj = new JSONObject();
                    jobj.put("lat", "" + String.valueOf(latitude));
                    jobj.put("lng", "" + String.valueOf(longitude));
                    jobj.put("spReferred", "" + String.valueOf(spReferred.getSelectedItem()));
                    jobj.put("spReferred_pos", "" + String.valueOf(spReferred.getSelectedItemPosition() - 1));
                    jobj.put("spFacilityName", "" + String.valueOf(spFacilityName.getSelectedItem()));
                    jobj.put("spFacilityName_pos", "" + String.valueOf(spFacilityName.getSelectedItemPosition() - 1));
                    jobj.put("spReferralReason", "" + String.valueOf(spReferralReason.getSelectedItem()));
                    jobj.put("spReferralReason_pos", "" + String.valueOf(spReferralReason.getSelectedItemPosition() - 1));
                    jobj.put("datetime", "" + datetime);

                    String added_on = String.valueOf(System.currentTimeMillis());
                    


                    String ans1 = "insert into AHS (member_uid, bmi, blood_pressure, blood_glucose_level,cholesterol_level, hb_level,referred, facility_name, referral_reason, metadata, record_date,added_by,is_synced,added_on)" +
                            "values" +
                            "(" +
                            "'" + mother_uid + "'," +
                            "'" + et_BMI.getText().toString() + "'," +
                            "'" + et_BP.getText().toString() + "'," +
                            "'" + et_BloodGlucoseLevel.getText().toString() + "'," +
                            "'" + et_CholesterolLevel.getText().toString() + "'," +
                            "'" + et_HBLevel.getText().toString() + "'," +
                            "'" + String.valueOf(spReferred.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(spFacilityName.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(spReferralReason.getSelectedItemPosition() - 1) + "'," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + login_useruid + "'," +
                            "'0'," +
                            "'" + added_on + "'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000999", "Query: " + ans1);
                    Log.d("000999", "AHS Data: " + res.toString());

                    Toast.makeText(Mother_AHSForm_Activity.this, "Data Saved..", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Log.d("000999", "AHS Err: " + e.getMessage());
                } finally {
                    finish();
                }

            }
        });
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
            Log.d("000999", "Error spReferred:  " + e.getMessage());
        }


        //////////////////////Select Facility Name  ////////////////////////////////////
        try {

            Utils.setSpinnerFacilityName(ctx, spFacilityName);
            spFacilityName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000999", "Error spFacilityName:  " + e.getMessage());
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
            Log.d("000999", "Error spReferralReason:  " + e.getMessage());
        }

    }



    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

}
