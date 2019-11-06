package com.akdndhrc.hayatpk_lhv.DashboardActivities.RegisterActivities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.design.widget.Snackbar;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.DashboardActivities.HomePage_Activity;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.DefaultExceptionHandler;
import com.akdndhrc.hayatpk_lhv.R;
import com.akdndhrc.hayatpk_lhv.Utils;

import net.sqlcipher.database.SQLiteDatabase;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.UUID;

public class Register_Activity extends Activity {

    Context ctx = Register_Activity.this;

    EditText et_registerName, et_registerDOB, et_registerAge, et_registerPhoneNumber, et_registerCNICNumber;
    Spinner spGender, spDistrict, spUnionCouncil, spVillage;
    Button btn_submit;
    Switch switch_qrcode;
    ImageView iv_home;

    String member_uid, TodayDate,login_useruid,qr_code_text;
    private int mYear, mMonth, mDay;
    String selected_month, selected_day, selected_year = "null";
    int age;
    double latitude;
    double longitude;
    public static String var_registerform="0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Register_Activity.class));

        Register_QRCode_Activity.switch_qr_code_values="0";
        var_registerform ="0";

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

        spUnionCouncil.setEnabled(true);
        spVillage.setEnabled(false);
        //Button
        btn_submit = findViewById(R.id.btn_submit);

        //Switch
        switch_qrcode = findViewById(R.id.switch_qrcode);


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

        et_registerDOB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Dialog_RegisterDOB();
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


        //////// Buttton
        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (et_registerName.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Name.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_registerDOB.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Date of Birth.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                if (et_registerCNICNumber.getText().toString().length() > 0) {
                    if (et_registerCNICNumber.getText().toString().length() < 15){
                        final Snackbar snackbar = Snackbar.make(v, "Please Enter a valid CNIC Number.", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    }
                }
                else{
                    Log.d("000111","ELSE NIC NUMBER");
                }


                if (et_registerPhoneNumber.getText().toString().length() > 0) {
                    if (et_registerPhoneNumber.getText().toString().length() < 12){
                        final Snackbar snackbar = Snackbar.make(v, "Please Enter a valid Phone Number.", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    }
                }
                else{
                    Log.d("000111","ELSE Mobile NUMBER");
                }

                if (spGender.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Gender.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spUnionCouncil.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Union Council.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spVillage.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Village.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                try {
                    Lister ls = new Lister(Register_Activity.this);
                    SQLiteDatabase.loadLibs(ctx);
                    ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

                    member_uid = UUID.randomUUID().toString().replace("-", "");

                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());

                    if (Register_QRCode_Activity.switch_qr_code_values.equalsIgnoreCase("1")) {

                        SharedPreferences settings = getSharedPreferences("shared_QR_Value", MODE_PRIVATE);
                        SharedPreferences.Editor editor = settings.edit();
                        // Reading from SharedPreferences
                        qr_code_text = settings.getString("qr_code", "");
                        editor.apply();
                        Log.d("000555", "IF: " + qr_code_text);

                    } else {
                        qr_code_text = "none";
                        Log.d("000555", "ELSE: " + qr_code_text);
                    }


                    JSONObject jobj = new JSONObject();
                    jobj.put("lat", "" + String.valueOf(latitude));
                    jobj.put("lng", "" + String.valueOf(longitude));
                    jobj.put("sp_gender", "" + String.valueOf(spGender.getSelectedItem()));
                    jobj.put("sp_gender_pos", "" + String.valueOf(spGender.getSelectedItemPosition() - 1));
                    jobj.put("sp_unioncouncil", "" + String.valueOf(spUnionCouncil.getSelectedItem()));
                    jobj.put("sp_unioncouncil_pos", "" + String.valueOf(spUnionCouncil.getSelectedItemPosition() - 1));
                    jobj.put("sp_village", "" + String.valueOf(spVillage.getSelectedItem()));
                    jobj.put("sp_village_pos", "" + String.valueOf(spVillage.getSelectedItemPosition() - 1));
                    jobj.put("datetime", "" + datetime);

                    String added_on = String.valueOf(System.currentTimeMillis());

                    String[][] mData_manualId = ls.executeReader("SELECT substr('000' || (SELECT count(*)+1 FROM REGISTRATION), -3, 3)");
                    Log.d("000111", "Manual ID:  " + mData_manualId[0][0]);

                    String manual_Id = TodayDate + "-" + mData_manualId[0][0];

                    String ans1 = "insert into REGISTRATION (member_uid, manual_id, mr_no, name, cnic_number, phone_number, dob, age, gender, metadata, bio_code, qr_code,district_id,uc_id,village_id,record_date,added_by,is_synced,added_on)" +
                            "values" +
                            "(" +
                            "'" + member_uid + "'," +
                            "('" + TodayDate + "' || '-' || substr('000' || (SELECT count(*)+1 FROM REGISTRATION WHERE manual_id LIKE '"+TodayDate+"%'), -3, 3)) ," +
                            "('" + TodayDate + "' || '-' || substr('000' || (SELECT count(*)+1 FROM REGISTRATION WHERE manual_id LIKE '"+TodayDate+"%'), -3, 3)) ," +
                            "'" + et_registerName.getText().toString() + "'," +
                            "'" + et_registerCNICNumber.getText().toString() + "'," +
                            "'" + et_registerPhoneNumber.getText().toString() + "'," +
                            "'" + et_registerDOB.getText().toString() + "'," +
                            "'" + et_registerAge.getText().toString() + "'," +
                            "'" + String.valueOf(spGender.getSelectedItemPosition() - 1) + "'," +
                            "'" + jobj + "'," +
                            "'" + "bio_code" + "'," +
                            "'" + qr_code_text + "'," +
                            "'" + "0" + "'," +
                            "(SELECT uid FROM UNIONCOUNCIL WHERE name = '" + String.valueOf(spUnionCouncil.getSelectedItem()) + "' LIMIT 1)," +
                            "(SELECT uid FROM VILLAGES WHERE name = '" + String.valueOf(spVillage.getSelectedItem()) + "' LIMIT 1)," +
                            "'" + TodayDate + "'," +
                            "'" + login_useruid + "'," +
                            "'0'," +
                            "'" + added_on + "'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000111", "Query: " + ans1);
                    Log.d("000111", "Register Data: " + res.toString());

                    Toast.makeText(Register_Activity.this, "Data Register", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Log.d("000111", "Register Err: " + e.getMessage());
                } finally {
                    Intent intent = new Intent(ctx, HomePage_Activity.class);
                    startActivity(intent);
                   Register_QRCode_Activity.switch_qr_code_values = "0";
                    var_registerform = "1";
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
                            Utils.setSpinnerVillage(Register_Activity.this, spVillage, mData_village);
                            spVillage.setEnabled(true);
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


    public void Dialog_RegisterDOB() {

        final Calendar c = Calendar.getInstance();
        mYear = c.get(Calendar.YEAR);
        mMonth = c.get(Calendar.MONTH);
        mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(Register_Activity.this, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {

                        if (monthOfYear <= 8) {

                            selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("000111", "IF Selected Month: " + selected_month);

                        } else {
                            selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("000111", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                            selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("000111", "IF Selected Day: " + selected_day);

                        } else {
                            selected_day = String.valueOf(dayOfMonth);
                            Log.d("000111", "ELSE Selected Day: " + selected_day);
                        }
                        selected_year = String.valueOf(year);
                        Log.d("000111", "Selected Year: " + selected_year);

                        et_registerDOB.setText(selected_year + "-" + selected_month + "-" + selected_day);
                        Log.d("000111", "register DOB: " + et_registerDOB.getText().toString());

                        //////////// Calculate Age
                        Calendar dob = Calendar.getInstance();
                        Calendar today = Calendar.getInstance();
                        dob.set(year, monthOfYear, dayOfMonth);
                        age = today.get(Calendar.YEAR) - year;
                        Log.d("000111", " Age: " + age);

                        Integer ageInt = new Integer(age);
                        String ageS = ageInt.toString();
                        et_registerAge.setText(ageS);

                        Log.d("000111", "register Age: " + et_registerAge.getText().toString());


                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();


    }

    @Override
    protected void onResume() {
        super.onResume();

        Log.d("000111", "ONRESUME ");
        if (Register_QRCode_Activity.switch_qr_code_values.equalsIgnoreCase("1")) {

            switch_qrcode.setChecked(true);
            switch_qrcode.setEnabled(false);

            Log.d("000111", "QR IF !!!!!!!!!");
        } else {

            Log.d("000111", " QR ELSE !!!!!!!!!!!!!");
            switch_qrcode.setChecked(false);

        }

    }

    @Override
    public void onBackPressed() {

        Register_QRCode_Activity.switch_qr_code_values = "0";
        var_registerform = "0";
        finish();

        super.onBackPressed();
    }
}
