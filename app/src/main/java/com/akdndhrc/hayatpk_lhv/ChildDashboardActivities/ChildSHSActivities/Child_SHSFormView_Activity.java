package com.akdndhrc.hayatpk_lhv.ChildDashboardActivities.ChildSHSActivities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.ChildDashboardActivities.ChildOPDActivities.Child_OPDForm_Activity;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.DefaultExceptionHandler;
import com.akdndhrc.hayatpk_lhv.DashboardActivities.HomePage_Activity;
import com.akdndhrc.hayatpk_lhv.NothingSelectedSpinnerAdapter;
import com.akdndhrc.hayatpk_lhv.R;
import com.akdndhrc.hayatpk_lhv.Utils;
import com.rey.material.widget.CheckBox;

import net.sqlcipher.database.SQLiteDatabase;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class Child_SHSFormView_Activity extends AppCompatActivity {


    Context ctx = Child_SHSFormView_Activity.this;

    EditText et_BMI;
    Spinner sp_ProblemIdentified,sp_WhatProblem, sp_Referred, sp_FacilityName, sp_ReferralReason;
    Button btn_submit;
    LinearLayout ll_WhatProblem,ll_FacilityName;

    ImageView iv_home;
    String child_uid, TodayDate, login_useruid,type;
    double latitude;
    double longitude;


    ListView lv;
    SimpleAdapter  simpleAdapter;
    ArrayList<HashMap<String, String>> hashmap_simplelist = new ArrayList<HashMap<String, String>>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_shs_form);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_SHSFormView_Activity.class));


        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_OPDForm_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");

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


        lv = findViewById(R.id.lv);

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                CheckBox cb = (CheckBox) view.findViewById(R.id.checkbox);
                Toast.makeText(ctx, ""+position, Toast.LENGTH_SHORT).show();
            }
        });
        //EditText
        et_BMI = findViewById(R.id.et_BMI);

        //Spinner
        sp_ProblemIdentified = findViewById(R.id.sp_ProblemIdentified);
        sp_WhatProblem = findViewById(R.id.sp_WhatProblem);
        sp_Referred = findViewById(R.id.sp_Referred);
        sp_FacilityName = findViewById(R.id.sp_FacilityName);
        sp_ReferralReason = findViewById(R.id.sp_ReferralReason);

        //Button
        btn_submit = findViewById(R.id.btn_submit);

        //LinearLayout
        ll_WhatProblem = findViewById(R.id.ll_WhatProblem);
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

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (et_BMI.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Body Mass Index.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (sp_ProblemIdentified.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Problem Identified.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                
                if (sp_ProblemIdentified.getSelectedItemPosition() == 2) {

                    if (sp_WhatProblem.getSelectedItemPosition()==0)
                    {
                        final Snackbar snackbar = Snackbar.make(v, "Please Select What Problem.", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    }
                    else{
                        Log.d("000777","ELSE sp_WhatProblem !!!!!!!!!!!!!");
                    }
                }
                else{
                    Log.d("000777","ELSE sp_ProblemIdentified !!!!!!!!!!!!!!!");
                }

                if (sp_Referred.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Referred.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (sp_Referred.getSelectedItemPosition() == 2) {

                    if (sp_FacilityName.getSelectedItemPosition()==0)
                    {
                        final Snackbar snackbar = Snackbar.make(v, "Please Select Facility Name.", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    }
                    else{
                        Log.d("000777","ELSE sp_FacilityName !!!!!!!!!!!!!");
                    }
                }
                else{
                    Log.d("000777","ELSE spReferred !!!!!!!!!!!!!!!");
                }

                if (sp_ReferralReason.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Reason of Referral.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                try {
                    Lister ls = new Lister(Child_SHSFormView_Activity.this);
                    SQLiteDatabase.loadLibs(ctx);
                    ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));


                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());


                    JSONObject jobj = new JSONObject();
                    jobj.put("lat", "" + String.valueOf(latitude));
                    jobj.put("lng", "" + String.valueOf(longitude));
                    jobj.put("spProblemIdentified", "" + String.valueOf(sp_ProblemIdentified.getSelectedItem()));
                    jobj.put("spProblemIdentified_pos", "" + String.valueOf(sp_ProblemIdentified.getSelectedItemPosition() - 1));
                    jobj.put("spWhatProblem", "" + String.valueOf(sp_WhatProblem.getSelectedItem()));
                    jobj.put("spWhatProblem_pos", "" + String.valueOf(sp_WhatProblem.getSelectedItemPosition() - 1));
                    jobj.put("spReferred", "" + String.valueOf(sp_Referred.getSelectedItem()));
                    jobj.put("spReferred_pos", "" + String.valueOf(sp_Referred.getSelectedItemPosition() - 1));
                    jobj.put("spFacilityName", "" + String.valueOf(sp_FacilityName.getSelectedItem()));
                    jobj.put("spFacilityName_pos", "" + String.valueOf(sp_FacilityName.getSelectedItemPosition() - 1));
                    jobj.put("spReferralReason", "" + String.valueOf(sp_ReferralReason.getSelectedItem()));
                    jobj.put("spReferralReason_pos", "" + String.valueOf(sp_ReferralReason.getSelectedItemPosition() - 1));
                    jobj.put("datetime", "" + datetime);

                    String added_on = String.valueOf(System.currentTimeMillis());
                    
                    String ans1 = "insert into SHS (member_uid, bmi, problem_identified, what_problem, referred, facility_name, referral_reason, metadata, record_date,added_by,is_synced,added_on)" +
                            "values" +
                            "(" +
                            "'" + child_uid + "'," +
                            "'" + et_BMI.getText().toString() + "'," +
                            "'" + String.valueOf(sp_ProblemIdentified.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(sp_WhatProblem.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(sp_Referred.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(sp_FacilityName.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(sp_ReferralReason.getSelectedItemPosition() - 1) + "'," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + login_useruid + "'," +
                            "'0'," +
                            "'" + added_on + "'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000777", "Query: " + ans1);
                    Log.d("000777", "SHS Data: " + res.toString());

                    Toast.makeText(Child_SHSFormView_Activity.this, "Data Saved", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Log.d("000777", "OPD Err: " + e.getMessage());
                } finally {
                    finish();
                }

            }
        });
    }

    private void spinner_data() {


        ///////////////////////Select ProblemIdentified  ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_referred = ArrayAdapter.createFromResource(this, R.array.array_problem_identified, android.R.layout.simple_spinner_item);
            adptr_referred.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            sp_ProblemIdentified.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_referred,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));


            sp_ProblemIdentified.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (sp_ProblemIdentified.getSelectedItemPosition() == 2) {
                        ll_WhatProblem.setVisibility(View.VISIBLE);
                    } else {
                        ll_WhatProblem.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
        } catch (Exception e) {
            Log.d("000777", "Error sp_ProblemIdentified:  " + e.getMessage());
        }

        //////////////////////Select sp_WhatProblem ////////////////////////////////////
        try {

            Utils.setSpinnerMorbidity(ctx, sp_WhatProblem);
            sp_WhatProblem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000777", "Error spFacilityName:  " + e.getMessage());
        }


        ///////////////////////Select spReferred  ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_referred = ArrayAdapter.createFromResource(this, R.array.array_referred, android.R.layout.simple_spinner_item);
            adptr_referred.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            sp_Referred.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_referred,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));


            sp_Referred.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (sp_Referred.getSelectedItemPosition() == 2) {
                        ll_FacilityName.setVisibility(View.VISIBLE);

                        /*hashmap_simplelist.clear();

                        try{

                            Lister ls = new Lister(ctx);
                            SQLiteDatabase.loadLibs(ctx);
                            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

                            String[][] mData = ls.executeReader("Select label from DICTIONARY where type = 'Morbidity'");
                            Log.d("000111", "Label: " + mData[0][0]);
                            HashMap<String, String> map1 = new HashMap<>();
                            for (int i = 0; i < mData.length; i++) {
                                map1.put("label", "" + mData[0][0]);
                                hashmap_simplelist.add(map1);
                            }
                            simpleAdapter = new SimpleAdapter(ctx, hashmap_simplelist,
                                    R.layout.custom_list,
                                    new String[]{"label"},
                                    new int[]{R.id.tvName});

                            lv.setAdapter(simpleAdapter);
                            simpleAdapter.notifyDataSetChanged();

                        }catch (Exception e)
                        {
                            Log.d("000777", "Error :  " + e.getMessage());
                            Toast.makeText(ctx, "ERRR", Toast.LENGTH_SHORT).show();
                        }*/

                    } else {
                        ll_FacilityName.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
        } catch (Exception e) {
            Log.d("000777", "Error spReferred:  " + e.getMessage());
        }

        //////////////////////Select Facility Name  ////////////////////////////////////
        try {

            Utils.setSpinnerFacilityName(ctx, sp_FacilityName);
            sp_FacilityName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000777", "Error spFacilityName:  " + e.getMessage());
        }


        //////////////////////Select Facility Name  ////////////////////////////////////
        try {

            Utils.setSpinnerReferralReason(ctx, sp_ReferralReason);
            sp_ReferralReason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000777", "Error spReferralReason:  " + e.getMessage());
        }

    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

}