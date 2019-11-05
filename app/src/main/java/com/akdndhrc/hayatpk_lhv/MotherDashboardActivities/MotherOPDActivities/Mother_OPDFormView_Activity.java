package com.akdndhrc.hayatpk_lhv.MotherDashboardActivities.MotherOPDActivities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Mother_OPDFormView_Activity extends Activity {

    Context ctx = Mother_OPDFormView_Activity.this;

    EditText et_PatientCondition, et_TreatmentGiven;
    Spinner spMorbidity, spReferred, spFacilityName, spReferralReason;
    Button btn_submit;
    LinearLayout ll_FacilityName;
    ImageView iv_home;

    String mother_uid, TodayDate, login_useruid, added_on;
    double latitude;
    double longitude;
    String[][] mData_OPD;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_opd_activity);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_OPDFormView_Activity.class));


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
        et_PatientCondition = findViewById(R.id.et_PatientCondition);
        et_TreatmentGiven = findViewById(R.id.et_TreatmentGiven);

        //Spinner
        spMorbidity = findViewById(R.id.spMorbidity);
        spReferred = findViewById(R.id.spReferred);
        spFacilityName = findViewById(R.id.spFacilityName);
        spReferralReason = findViewById(R.id.spReferralReason);

        //Button
        btn_submit = findViewById(R.id.btn_submit);
        btn_submit.setVisibility(View.GONE);

        //LinearLayout
        ll_FacilityName = findViewById(R.id.ll_FacilityName);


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

 /*       btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (et_PatientCondition.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Patient Condition.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_TreatmentGiven.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Treatment Given.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spMorbidity.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Morbidity.", Snackbar.LENGTH_SHORT);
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

                    if (spFacilityName.getSelectedItemPosition() == 0) {
                        final Snackbar snackbar = Snackbar.make(v, "Please Select Facility Name.", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    } else {
                        Log.d("000666", "ELSE SPFacility !!!!!!!!!!!!!");
                    }
                } else {
                    Log.d("000666", "ELSE spReferred !!!!!!!!!!!!!!!");
                }

                if (spReferralReason.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Referral Reason.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                try {
                    Lister ls = new Lister(Child_OPDFormView_Activity.this);
                    SQLiteDatabase.loadLibs(ctx);
                    ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));


                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());


                    JSONObject jobj = new JSONObject();
                    jobj.put("lat", "" + String.valueOf(latitude));
                    jobj.put("lng", "" + String.valueOf(longitude));
                    jobj.put("spMorbidity", "" + String.valueOf(spMorbidity.getSelectedItem()));
                    jobj.put("spMorbidity_pos", "" + String.valueOf(spMorbidity.getSelectedItemPosition() - 1));
                    jobj.put("spReferred", "" + String.valueOf(spReferred.getSelectedItem()));
                    jobj.put("spReferred_pos", "" + String.valueOf(spReferred.getSelectedItemPosition() - 1));
                    jobj.put("spFacilityName", "" + String.valueOf(spFacilityName.getSelectedItem()));
                    jobj.put("spFacilityName_pos", "" + String.valueOf(spFacilityName.getSelectedItemPosition() - 1));
                    jobj.put("spReferralReason", "" + String.valueOf(spReferralReason.getSelectedItem()));
                    jobj.put("spReferralReason_pos", "" + String.valueOf(spReferralReason.getSelectedItemPosition() - 1));
                    jobj.put("datetime", "" + datetime);

                    String added_on = String.valueOf(System.currentTimeMillis());



                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000666", "Query: " + ans1);
                    Log.d("000666", "OPD Data: " + res.toString());

                    Toast.makeText(Child_OPDFormView_Activity.this, "Data Saved", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Log.d("000666", "OPD Err: " + e.getMessage());
                } finally {
                    finish();
                }

            }
        });*/
    }

    private void spinner_data() {

        //////////////////////Select Morbidity  ////////////////////////////////////
        try {

            Utils.setSpinnerMorbidity(ctx, spMorbidity);
            spMorbidity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000666", "Error spMorbidity:  " + e.getMessage());
        }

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
            Log.d("000666", "Error spReferred:  " + e.getMessage());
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
            Log.d("000666", "Error spFacilityName:  " + e.getMessage());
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
            Log.d("000666", "Error spReferralReason:  " + e.getMessage());
        }

    }


    @Override
    protected void onResume() {
        super.onResume();

        try {

            Lister ls = new Lister(Mother_OPDFormView_Activity.this);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

            mData_OPD = ls.executeReader("Select patient_condition,treatment_given,morbidity,referred,facility_name,referral_reason,record_date from OPD where member_uid = '" + mother_uid + "' and added_on = '" + added_on + "'");
            Log.d("000555", "Mother OPD Data LEN: " + String.valueOf(mData_OPD.length));
            Log.d("000555", "Mother OPD patient_condition: " + mData_OPD[0][0]);
            Log.d("000555", "Mother OPD treatment_given: " + mData_OPD[0][1]);
            Log.d("000555", "Mother OPD morbidity: " + mData_OPD[0][2]);
            Log.d("000555", "Mother OPD referred: " + mData_OPD[0][3]);
            Log.d("000555", "Mother OPD facility_name: " + mData_OPD[0][4]);
            Log.d("000555", "Mother OPD referral_reason: " + mData_OPD[0][5]);


            et_PatientCondition.setEnabled(false);
            et_TreatmentGiven.setEnabled(false);
            spMorbidity.setEnabled(false);
            spReferred.setEnabled(false);
            spFacilityName.setEnabled(false);
            spReferralReason.setEnabled(false);


            if (mData_OPD[0][0].isEmpty()) {
                et_PatientCondition.setText("-");
            } else {
                et_PatientCondition.setText(mData_OPD[0][0]);
            }


            if (mData_OPD[0][1].isEmpty()) {
                et_TreatmentGiven.setText("-");
            } else {
                et_TreatmentGiven.setText(mData_OPD[0][1]);
            }


            spMorbidity.setSelection(Integer.parseInt(mData_OPD[0][2]) + 1);

            spReferred.setSelection(Integer.parseInt(mData_OPD[0][3]) + 1);

            if (mData_OPD[0][3].equalsIgnoreCase("1")) {
                spFacilityName.setSelection(Integer.parseInt(mData_OPD[0][4]) + 1);
                ll_FacilityName.setVisibility(View.VISIBLE);
            } else {
                ll_FacilityName.setVisibility(View.GONE);
            }

            spReferralReason.setSelection(Integer.parseInt(mData_OPD[0][5]) + 1);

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
