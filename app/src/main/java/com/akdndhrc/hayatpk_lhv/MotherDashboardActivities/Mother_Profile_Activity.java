package com.akdndhrc.hayatpk_lhv.MotherDashboardActivities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.DashboardActivities.HomePage_Activity;
import com.akdndhrc.hayatpk_lhv.DashboardActivities.RegisterActivities.Register_QRCode_Activity;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.R;
import com.akdndhrc.hayatpk_lhv.Utils;

import net.sqlcipher.database.SQLiteDatabase;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Mother_Profile_Activity extends AppCompatActivity {

    Context ctx = Mother_Profile_Activity.this;

    EditText et_registerName, et_registerDOB, et_registerAge, et_registerPhoneNumber, et_registerCNICNumber;
    Spinner spGender, spDistrict, spUnionCouncil, spVillage;
    Button btn_submit;
    Switch switch_qrcode;
    ImageView iv_home;

    String mother_uid, TodayDate,login_useruid,qr_code_text;
    public static String var_childProfileUpdate="0";
    String[][]mDatachild;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_profile);

        mother_uid = getIntent().getExtras().getString("u_id");

        var_childProfileUpdate ="0";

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
        et_registerName = findViewById(R.id.register_Name);
        et_registerDOB = findViewById(R.id.register_DOB);
        et_registerAge = findViewById(R.id.register_Age);
        et_registerPhoneNumber = findViewById(R.id.register_PhoneNumber);
        et_registerCNICNumber = findViewById(R.id.register_CNICNumber);

        //Spinner
        spGender = findViewById(R.id.spGender);
        spDistrict = findViewById(R.id.spDistrict);
        spUnionCouncil = findViewById(R.id.spUnionCouncil);
        spVillage = findViewById(R.id.spVillage);

        //Button
        btn_submit = findViewById(R.id.btn_submit);
        btn_submit.setVisibility(View.GONE);

        //Switch
        switch_qrcode = findViewById(R.id.switch_qrcode);


        spinner_data();

        read_profile();

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });

        switch_qrcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(ctx, Register_QRCode_Activity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.putExtra("class_id", "0");
                startActivity(intent);
            }
        });

        //Edit Person CNIC
        et_registerCNICNumber.addTextChangedListener(new TextWatcher() {
            int prev = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                prev = et_registerCNICNumber.getText().toString().length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
                if ((prev < length) && (length == 5 || length == 13)) {
                    String data = et_registerCNICNumber.getText().toString();
                    et_registerCNICNumber.setText(data + "-");
                    et_registerCNICNumber.setSelection(length + 1);
                }
            }
        });


        ////Mobile Number
        et_registerPhoneNumber.addTextChangedListener(new TextWatcher() {
            int previous = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                previous = et_registerPhoneNumber.getText().toString().length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
                if ((previous < length) && (length == 4)) {
                    String data = et_registerPhoneNumber.getText().toString();
                    et_registerPhoneNumber.setText(data + "-");
                    et_registerPhoneNumber.setSelection(length + 1);
                }
            }
        });

    }
    private void spinner_data() {


        ///////////////////////Select Gender ////////////////////////////////////
        try {

            Utils.setSpinnerGender(ctx, spGender);
            spVillage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000111", "Error Gender:  " + e.getMessage());
        }


        ///////////////////////Select Union Council //////////////////////////////////////
        try {

            Utils.setSpinnerUC(getApplicationContext(), spUnionCouncil);
            spUnionCouncil.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    try {
                        Lister ls = new Lister(getApplicationContext());
                        SQLiteDatabase.loadLibs(ctx);
                        ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

                        String selUC = String.valueOf(spUnionCouncil.getSelectedItem());
                        String[][] mData_village = ls.executeReader("SELECT name FROM VILLAGES WHERE uc_id = ( SELECT uid FROM UNIONCOUNCIL WHERE name = '" + selUC + "')");
                        if (mData_village == null) {

                        } else {
                            Utils.setSpinnerVillage(Mother_Profile_Activity.this, spVillage, mData_village);
                            //spVillage.setEnabled(true);
                        }

                    } catch (Exception e) {
                        Log.d("000111", "Catch UC:  " + e.getMessage());
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }

            });
        } catch (Exception e) {
            Log.d("000111", "Error UC:  " + e.getMessage());
        }


        ///////////////////////Select Villagesssss ////////////////////////////////////
        try {

            Utils.setSpinnerAllVillage(ctx, spVillage);
            spVillage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000111", "Error Village:  " + e.getMessage());
        }

    }


    public void read_profile() {
        try {
            final Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));


            mDatachild = ls.executeReader("Select  name, cnic_number, phone_number,dob, age, gender, metadata,qr_code from REGISTRATION where member_uid = '" + mother_uid + "'");

            String json = mDatachild[0][6];

           JSONObject jsonObject = new JSONObject(json);

            Log.d("000123", "FullName: " + mDatachild[0][0]);
            Log.d("000123", "CNIC: " + mDatachild[0][1]);
            Log.d("000123", "PhoneNumber: " + mDatachild[0][2]);
            Log.d("000123", "DOB: " + mDatachild[0][3]);
            Log.d("000123", "age: " + mDatachild[0][4]);
            Log.d("000123", "Gender: " + mDatachild[0][5]);
            Log.d("000123", "JSON Data: " + mDatachild[0][6]);
            Log.d("000123", "QR Data: " + mDatachild[0][7]);


            et_registerName.setEnabled(false);
            et_registerCNICNumber.setEnabled(false);
            et_registerPhoneNumber.setEnabled(false);
            et_registerDOB.setEnabled(false);
            et_registerAge.setEnabled(false);
            spGender.setEnabled(false);
            spUnionCouncil.setEnabled(false);
            spVillage.setEnabled(false);

            switch_qrcode.setEnabled(false);


            et_registerName.setText(mDatachild[0][0]);
            et_registerCNICNumber.setText(mDatachild[0][1]);
            et_registerPhoneNumber.setText(mDatachild[0][2]);
            et_registerDOB.setText(mDatachild[0][3]);
            et_registerAge.setText(mDatachild[0][4]);

            spGender.setSelection(Integer.parseInt(mDatachild[0][5 ]) + 1);

            spUnionCouncil.setSelection(Integer.parseInt(jsonObject.getString("sp_unioncouncil_pos")) + 1);
            spVillage.setSelection(Integer.parseInt(jsonObject.getString("sp_village_pos")) + 1);


         if (mDatachild[0][7].equalsIgnoreCase("none")) {
                Log.d("000123", "QR ELSE IF");

                switch_qrcode.setChecked(false);
            } else {
                Log.d("000123", "QR ELSE");
                switch_qrcode.setChecked(true);
            }



            ls.closeDB();

        } catch (Exception e) {
            e.printStackTrace();
            Log.d("000123", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something Wrong!!", Toast.LENGTH_SHORT).show();
        }
    }

  /*  @Override
    protected void onResume() {
        super.onResume();

        if (Register_QRCode_Activity.switch_qr_code_values.equalsIgnoreCase("1")) {

            switch_qrcode.setChecked(true);
            switch_qrcode.setEnabled(false);

            Log.d("000123", "IF");
        } else {

            Log.d("000123", "ELSE: ");
             if (mDatachild[0][7].equalsIgnoreCase("none")) {
                Log.d("000123", "QR ELSE IF");

                switch_qrcode.setChecked(false);
            } else {
                Log.d("000123", "QR ELSE");
                switch_qrcode.setChecked(true);
            }
        }
    }*/


    @Override
    public void onBackPressed() {
        super.onBackPressed();

        finish();
       // Register_QRCode_Activity.switch_qr_code_values = "0";
        var_childProfileUpdate = "0";
    }



}
