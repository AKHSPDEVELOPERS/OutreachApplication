package com.akdndhrc.hayatpk_lhv.MotherDashboardActivities.MotherAHSActivities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Mother_AHSFormView_Activity extends AppCompatActivity {

    Context ctx = Mother_AHSFormView_Activity.this;

    EditText et_BMI, et_BP,et_BloodGlucoseLevel,et_CholesterolLevel,et_HBLevel;
    Spinner  spReferred, spFacilityName, spReferralReason;
    Button btn_submit;
    LinearLayout ll_FacilityName;


    ImageView iv_home;
    String mother_uid, TodayDate, login_useruid,added_on;
    double latitude;
    double longitude;

    String[][]mData_AHS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_ahs_form);


        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_AHSFormView_Activity.class));

        mother_uid = getIntent().getExtras().getString("u_id");
        added_on = getIntent().getExtras().getString("added_on");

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
        btn_submit.setVisibility(View.GONE);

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
    protected void onResume() {
        super.onResume();

        try {

            Lister ls = new Lister(Mother_AHSFormView_Activity.this);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));


                    mData_AHS= ls.executeReader("Select bmi,blood_pressure,blood_glucose_level,cholesterol_level, hb_level,referred,facility_name,referral_reason,record_date from AHS where member_uid = '" + mother_uid + "' and added_on = '" + added_on + "'");
            Log.d("000555", "Mother AHS Data LEN: " + String.valueOf(mData_AHS.length));
            Log.d("000555", "Mother AHS BMI: " + mData_AHS[0][0]);
            Log.d("000555", "Mother AHS BloodPressure: " + mData_AHS[0][1]);
            Log.d("000555", "Mother AHS BloodGlucoseLevel: " + mData_AHS[0][2]);
            Log.d("000555", "Mother AHS CholesterolLevel: " + mData_AHS[0][3]);
            Log.d("000555", "Mother AHS HBLevel: " + mData_AHS[0][4]);
            Log.d("000555", "Mother AHS referred: " + mData_AHS[0][5]);
            Log.d("000555", "Mother AHS facility_name: " + mData_AHS[0][6]);
            Log.d("000555", "Mother AHS referral_reason: " + mData_AHS[0][7]);


            et_BMI.setEnabled(false);
            et_BP.setEnabled(false);
            et_BloodGlucoseLevel.setEnabled(false);
            et_CholesterolLevel .setEnabled(false);
            et_HBLevel.setEnabled(false);
            spReferred.setEnabled(false);
            spFacilityName.setEnabled(false);
            spReferralReason.setEnabled(false);


            if (mData_AHS[0][0].isEmpty()) {
                et_BMI.setText("-");
            } else {
                et_BMI.setText(mData_AHS[0][0]);
            }


            if (mData_AHS[0][1].isEmpty()) {
                et_BP.setText("-");
            } else {
                et_BP.setText(mData_AHS[0][1]);
            }

            if (mData_AHS[0][2].isEmpty()) {
                et_BloodGlucoseLevel.setText("-");
            } else {
                et_BloodGlucoseLevel.setText(mData_AHS[0][2]);
            }

            if (mData_AHS[0][3].isEmpty()) {
                et_CholesterolLevel.setText("-");
            } else {
                et_CholesterolLevel.setText(mData_AHS[0][3]);
            }

            if (mData_AHS[0][4].isEmpty()) {
                et_HBLevel.setText("-");
            } else {
                et_HBLevel.setText(mData_AHS[0][4]);
            }

            spReferred.setSelection(Integer.parseInt(mData_AHS[0][5]) + 1);

            if (mData_AHS[0][5].equalsIgnoreCase("1")) {
                ll_FacilityName.setVisibility(View.VISIBLE);
                spFacilityName.setSelection(Integer.parseInt(mData_AHS[0][6]) + 1);
            } else {
                ll_FacilityName.setVisibility(View.GONE);
            }

            spReferralReason.setSelection(Integer.parseInt(mData_AHS[0][7]) + 1);

        } catch (Exception e) {
            Log.d("000555", "Error: " + e.getMessage());
            Toast.makeText(ctx, "No records", Toast.LENGTH_SHORT).show();

        }
    }



    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

}
