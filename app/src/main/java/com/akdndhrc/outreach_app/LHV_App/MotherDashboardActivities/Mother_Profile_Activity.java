package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import com.google.android.material.snackbar.Snackbar;
import androidx.appcompat.app.AppCompatActivity;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.RegisterActivities.Register_QRCode_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;



import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Mother_Profile_Activity extends AppCompatActivity {

    Context ctx = Mother_Profile_Activity.this;

    EditText et_registerName, et_registerDOB, et_registerAge, et_registerPhoneNumber, et_registerCNICNumber,etVillage,et_register_MRNumber;
    Spinner spGender, spDistrict, spUnionCouncil, spVillage;
    Button btn_submit;
    Switch switch_qrcode;
    ImageView iv_home,iv_editprofile;

    String mother_uid, TodayDate,login_useruid,qr_code_text;
    public static String var_motherProfileUpdate="0";
    String[][]mDatachild;

    ProgressBar pbProgress;
    JSONObject jsonObject;
    Dialog alertDialog;

    private int mYear, mMonth, mDay;
    String selected_month, selected_day, selected_year = "null";
    int age;;

    boolean isDateSelectedFromCal= false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_profile);

        mother_uid = getIntent().getExtras().getString("u_id");

        var_motherProfileUpdate ="0";

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
           // Log.d("000555", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000555", "Shared Err:" + e.getMessage());
        }


        //ImageView
        iv_home = findViewById(R.id.iv_home);
        iv_editprofile = findViewById(R.id.iv_editprofile);

        //EditText
        et_registerName = findViewById(R.id.register_Name);
        et_registerDOB = findViewById(R.id.register_DOB);
        et_registerAge = findViewById(R.id.register_Age);
        et_registerPhoneNumber = findViewById(R.id.register_PhoneNumber);
        et_registerCNICNumber = findViewById(R.id.register_CNICNumber);
        etVillage = findViewById(R.id.etVillage);
        et_register_MRNumber = findViewById(R.id.register_MRNumber);

        //Spinner
        spGender = findViewById(R.id.spGender);
        spDistrict = findViewById(R.id.spDistrict);
        spUnionCouncil = findViewById(R.id.spUnionCouncil);
        spVillage = findViewById(R.id.spVillage);

        //Button
        btn_submit = findViewById(R.id.btn_submit);
        btn_submit.setVisibility(View.GONE);

        //pbProgress
        pbProgress = findViewById(R.id.pbProgress);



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

        ////////////////////// DOB //////////////
        et_registerDOB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_RegisterDOB();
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


        ////Register Age

        et_registerAge.addTextChangedListener(new TextWatcher() {
            int pre = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                pre = et_registerAge.getText().toString().length();
                Log.d("000987", "PREVIOUS LENGTH:" + pre);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {


              /*  if ( isDateSelectedFromCal== true)
                {
                    Log.d("000987", "NO ACTION PER");
                    Log.d("000987", "NO ACTION PER" +count);
                    Log.d("000987", "NO ACTION PER" +start);
                    Log.d("000987", "NO ACTION PER" +before);
                    Log.d("000987", "NO ACTION PER" +s);
                }
                else {
                    find_dob();
                    Log.d("000987", " ACTION PER");

                }*/
            }

            @Override
            public void afterTextChanged(Editable s) {

                int length = s.length();
                Log.d("000987", "AFTER TEXT LENGTH:" + length);

                if (isDateSelectedFromCal == true) {
                    Log.d("000987", "NO ACTION PER");
                    if (pre < length) {
                        Log.d("000987", "IFF");
                        isDateSelectedFromCal= false;
                    } else {
                        find_dob();
                        Log.d("000987", "ELSE");
                    }

                } else {
                    find_dob();
                    Log.d("000987", " ACTION PER");

                }

            }
        });


        iv_editprofile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                pbProgress.setVisibility(View.VISIBLE);

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        et_registerName.setEnabled(true);
                        et_registerDOB.setEnabled(true);
                        et_registerCNICNumber.setEnabled(true);
                        et_registerPhoneNumber.setEnabled(true);
                        et_registerAge.setEnabled(true);
                        spGender.setEnabled(true);


                        btn_submit.setVisibility(View.VISIBLE);
                        pbProgress.setVisibility(View.GONE);
                        iv_editprofile.setVisibility(View.GONE);


                    }
                }, 1500);

            }
        });

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (et_registerName.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Name", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_registerDOB.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Date of Birth", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                if (et_registerCNICNumber.getText().toString().length() > 0) {
                    if (et_registerCNICNumber.getText().toString().length() < 15) {
                        final Snackbar snackbar = Snackbar.make(v, "Please Enter a valid CNIC Number", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    }
                } else {
                    Log.d("reg", "ELSE NIC NUMBER");
                }


                if (et_registerPhoneNumber.getText().toString().length() > 0) {
                    if (et_registerPhoneNumber.getText().toString().length() < 12) {
                        final Snackbar snackbar = Snackbar.make(v, "Please Enter a valid Phone Number", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    }
                } else {
                    Log.d("reg", "ELSE Mobile NUMBER");
                }

                if (spGender.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Gender", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

//                if (spUnit.getSelectedItemPosition() == 0) {
//                    final Snackbar snackbar = Snackbar.make(v, "Please Select Unit", Snackbar.LENGTH_SHORT);
//                    snackbar.setDuration(2000);
//                    snackbar.show();
//                    return;
//                }
//
//                if (spArea.getSelectedItemPosition() == 0) {
//                    final Snackbar snackbar = Snackbar.make(v, "Please Select Area", Snackbar.LENGTH_SHORT);
//                    snackbar.setDuration(2000);
//                    snackbar.show();
//                    return;
//                }

                update_data(v);

            }
        });
    }

    private void find_dob() {
        try {

            final Calendar c = Calendar.getInstance();
            int current_year = c.get(Calendar.YEAR);

            int dob = current_year - Integer.parseInt(et_registerAge.getText().toString());

            et_registerDOB.setText(dob + "-" + "07" + "-" + "01");
            Log.d("000123", "Current Year: " + current_year);
            Log.d("000123", "dob: " + dob);
        } catch (Exception e) {
            et_registerDOB.getText().clear();
            Log.d("000123", "Register Age Err: " + e.getMessage());
        }
    }

    private void spinner_data() {



        ///////////////////////Select Gender ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_gender = ArrayAdapter.createFromResource(this, R.array.array_gender, android.R.layout.simple_spinner_item);
            adptr_gender.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spGender.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_gender,
                            R.layout.sp_title_gender,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));
            spGender.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("reg", "Error Gender:  " + e.getMessage());
        }


        ///////////////////////Select Union Council //////////////////////////////////////
        try {

            Utils.setSpinnerUnit(getApplicationContext(), spUnionCouncil);
            spUnionCouncil.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    try {
                        Lister ls = new Lister(getApplicationContext());
                        ls.createAndOpenDB();

                        String selUC = String.valueOf(spUnionCouncil.getSelectedItem());
                        String[][] mData_village = ls.executeReader("SELECT name FROM LOC_AREA WHERE unit_id = ( SELECT uid FROM LOC_UNIT WHERE name = '" + selUC + "')");
                        if (mData_village == null) {

                        } else {
                            Utils.setSpinnerArea(Mother_Profile_Activity.this, spVillage, mData_village);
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

            Utils.setSpinnerAllArea(ctx, spVillage);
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


    private void update_data(final View v) {


        alertDialog = new Dialog(ctx);
        LayoutInflater layout = LayoutInflater.from(ctx);
        final View dialogView = layout.inflate(R.layout.loading_dialog_layout, null);

        alertDialog.setContentView(dialogView);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setCancelable(false);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        alertDialog.show();


        try {

            final String updated_added_on = String.valueOf(System.currentTimeMillis());

            SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Calendar c = Calendar.getInstance();
            final String updated_datetime = dates.format(c.getTime());

            if (jsonObject.has("lat")) {
                jsonObject.put("Gender", "" + String.valueOf(spGender.getSelectedItem()));
                jsonObject.put("Gender_pos", "" + String.valueOf(spGender.getSelectedItemPosition() - 1));
                jsonObject.put("Updated_datetime", "" + updated_datetime);
                jsonObject.put("Updated_added_on", "" + updated_added_on);
                jsonObject.put("updated_addedBy", "" + login_useruid);
            }

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    try {
                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();


                        String update_record = "UPDATE REGISTRATION SET " +
                                "name='" + et_registerName.getText().toString() + "'," +
                                "cnic_number='" + et_registerCNICNumber.getText().toString() + "'," +
                                "phone_number='" + et_registerPhoneNumber.getText().toString() + "'," +
                                "dob='" + et_registerDOB.getText().toString() + "'," +
                                "age='" + et_registerAge.getText().toString() + "'," +
                                "gender='" + String.valueOf(spGender.getSelectedItemPosition() - 1) + "'," +
                                "metadata='" + jsonObject.toString() + "'" +
                                "WHERE member_uid = '" + mother_uid + "'";
                        ls.executeNonQuery(update_record);

                        Boolean res = ls.executeNonQuery(update_record);
                        Log.d("000654", "Data: " + update_record);
                        Log.d("000654", "Query: " + res.toString());

                        if (res == true) {
                            final Snackbar snackbar = Snackbar.make(v, "Profile updated successfully", Snackbar.LENGTH_SHORT);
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
                                    alertDialog.dismiss();
                                    Intent intent = new Intent(ctx, HomePage_Activity.class);
                                    startActivity(intent);
                                    Register_QRCode_Activity.switch_qr_code_values = "0";
                                    var_motherProfileUpdate = "1";

                                }
                            }, 1200);

                        } else {
                            alertDialog.dismiss();
                            final Snackbar snackbar = Snackbar.make(v, "Something wrong.", Snackbar.LENGTH_SHORT);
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
                            snackbar.setDuration(2000);
                            snackbar.show();
                        }


                    } catch (Exception e) {
                        alertDialog.dismiss();
                        Log.d("000654", " Error" + e.getMessage());
                    } /*finally {
                        alertDialog.dismiss();
                        Intent intent = new Intent(ctx, HomePage_Activity.class);
                        startActivity(intent);
                        Register_QRCode_Activity.switch_qr_code_values = "0";
                        var_childProfileUpdate = "1";
                    }*/
                }
            }, 3000);

        } catch (Exception e) {
            alertDialog.dismiss();
            //  Toast.makeText(ctx, "Error", Toast.LENGTH_SHORT).show();
            Log.d("000654", " Error" + e.getMessage());
        }


    }

    public void Dialog_RegisterDOB() {

        final Calendar c = Calendar.getInstance();
        mYear = c.get(Calendar.YEAR);
        mMonth = c.get(Calendar.MONTH);
        mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(Mother_Profile_Activity.this, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {

                        if (monthOfYear <= 8) {

                            selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("reg", "IF Selected Month: " + selected_month);

                        } else {
                            selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("reg", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                            selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("reg", "IF Selected Day: " + selected_day);

                        } else {
                            selected_day = String.valueOf(dayOfMonth);
                            Log.d("reg", "ELSE Selected Day: " + selected_day);
                        }
                        selected_year = String.valueOf(year);
                        Log.d("reg", "Selected Year: " + selected_year);

                        isDateSelectedFromCal= true;

                        et_registerDOB.setText(selected_year + "-" + selected_month + "-" + selected_day);
                        Log.d("reg", "register DOB: " + et_registerDOB.getText().toString());

                        //////////// Calculate Age
                        Calendar dob = Calendar.getInstance();
                        Calendar today = Calendar.getInstance();
                        dob.set(year, monthOfYear, dayOfMonth);
                        age = today.get(Calendar.YEAR) - year;
                        Log.d("reg", " Age: " + age);

                        Integer ageInt = new Integer(age);
                        String ageS = ageInt.toString();
                        et_registerAge.setText(ageS);

                        Log.d("reg", "register Age: " + et_registerAge.getText().toString());


                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();


    }


    public void read_profile() {
        try {
            final Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            mDatachild = ls.executeReader("Select  name, cnic_number, phone_number,dob, age, gender, metadata,qr_code,mr_no from REGISTRATION where member_uid = '" + mother_uid + "'");

            String json = mDatachild[0][6];

            jsonObject = new JSONObject(json);

         /*   Log.d("000123", "FullName: " + mDatachild[0][0]);
            Log.d("000123", "CNIC: " + mDatachild[0][1]);
            Log.d("000123", "PhoneNumber: " + mDatachild[0][2]);
            Log.d("000123", "DOB: " + mDatachild[0][3]);
            Log.d("000123", "age: " + mDatachild[0][4]);
            Log.d("000123", "Gender: " + mDatachild[0][5]);
            Log.d("000123", "JSON Data: " + mDatachild[0][6]);
            Log.d("000123", "QR Data: " + mDatachild[0][7]);
*/

            et_registerName.setEnabled(false);
            et_registerCNICNumber.setEnabled(false);
            et_registerPhoneNumber.setEnabled(false);
            et_registerDOB.setEnabled(false);
            et_registerAge.setEnabled(false);
            spGender.setEnabled(false);
            spUnionCouncil.setEnabled(false);
            spVillage.setEnabled(false);
            etVillage.setEnabled(false);

            switch_qrcode.setEnabled(false);
            et_register_MRNumber.setEnabled(false);


            et_registerName.setText(mDatachild[0][0]);
            et_registerCNICNumber.setText(mDatachild[0][1]);
            et_registerPhoneNumber.setText(mDatachild[0][2]);
            et_registerDOB.setText(mDatachild[0][3]);
            et_registerAge.setText(mDatachild[0][4]);
            et_register_MRNumber.setText(mDatachild[0][8]);

            spGender.setSelection(Integer.parseInt(mDatachild[0][5 ]) + 1);

            spUnionCouncil.setSelection(Integer.parseInt(jsonObject.getString("Unit_pos")) + 1);
           // spVillage.setSelection(Integer.parseInt(jsonObject.getString("sp_village_pos")) + 1);
            etVillage.setText(jsonObject.getString("Area"));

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
        var_motherProfileUpdate = "0";
    }



}
