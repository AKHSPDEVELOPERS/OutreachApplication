package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Vaccination;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;


public class Mother_VaccinationForm_Activity extends Activity {

    Context ctx = Mother_VaccinationForm_Activity.this;


    Spinner spVaccineName, spAdministeredInHC;
    Button btn_submit;

    EditText etAdministeredDate, etFollowUpDate;

    ImageView iv_home;

    String mother_uid, TodayDate, login_useruid;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccination_form);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_VaccinationForm_Activity.class));


        mother_uid = getIntent().getExtras().getString("u_id");


        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;

        } catch (Exception e) {
            Log.d("000666", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_home = findViewById(R.id.iv_home);


        spVaccineName = findViewById(R.id.spVaccineName);
        spAdministeredInHC = findViewById(R.id.spAdministeredInHC);
        etAdministeredDate = findViewById(R.id.etAdministeredDate);
        etFollowUpDate = findViewById(R.id.etFollowUpDate);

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

        etAdministeredDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_AdministeredDate();
            }
        });

        etFollowUpDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_FollowUpDate();
            }
        });

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {

                if (spVaccineName.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Vaccine Name", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (etAdministeredDate.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Administered Date", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spAdministeredInHC.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Administered In HC", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                if (etFollowUpDate.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Follow Up Date", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                try {
                    Lister ls = new Lister(Mother_VaccinationForm_Activity.this);
                    ls.createAndOpenDB();

                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());
                    String added_on = String.valueOf(System.currentTimeMillis());

                    /*String CREATE_TABLE_VACCINATION = "CREATE TABLE IF NOT EXISTS VACCINATION( " +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                            "member_uid varchar(128) NOT NULL," +
                            "vaccine_name varchar(128) NOT NULL," +
                            "administered_date varchar(15) NOT NULL," +
                            "administered_hc varchar(3) NOT NULL," +
                            "follow_up_date varchar(15) NOT NULL," +
                            "metadata text NOT NULL," +
                            "record_date varchar(15) NOT NULL," +
                            "added_by varchar(128) NOT NULL," +
                            "is_synced INTEGER NOT NULL," +
                            "added_on varchar(30) NOT NULL," +
                            "is_disable INTEGER NOT NULL" +
                            ")";
                    ls.executeNonQuery(CREATE_TABLE_VACCINATION);
                    Log.d("DB_LOG", "VACCINATION table created dynamically");*/

                    String[][] mData = ls.executeReader("select code,active,epi from MR_VACCINE where vaccine='" + spVaccineName.getSelectedItem().toString() + "'");


                    JSONObject jobj = new JSONObject();
                    jobj.put("lat", "" + "0.0");
                    jobj.put("lng", "" + "0.0");
                    jobj.put("VaccineName", "" + spVaccineName.getSelectedItem().toString());
                    jobj.put("VaccineName_pos", "" + String.valueOf(spVaccineName.getSelectedItemPosition() - 1));
                    jobj.put("VaccineCode", "" + mData[0][0]);
                    jobj.put("VaccineActive", "" + mData[0][1]);
                    jobj.put("VaccineEPI", "" + mData[0][2]);
                    jobj.put("AdministeredInHC", "" + spAdministeredInHC.getSelectedItem().toString());
                    jobj.put("AdministeredInHC_pos", "" + String.valueOf(spAdministeredInHC.getSelectedItemPosition() - 1));
                    jobj.put("AdministeredDate", "" + etAdministeredDate.getText().toString());
                    jobj.put("FollowUpDate", "" + etFollowUpDate.getText().toString());

                    jobj.put("AddedOn", "" + added_on);
                    jobj.put("Datetime", "" + datetime);
                    jobj.put("AddedBy", "" + login_useruid);



                    String ans1 = "insert into VACCINATION (member_uid, vaccine_name, administered_date, administered_hc, follow_up_date,metadata, record_date, added_on,is_synced,added_by,is_disable)" +
                            "values" +
                            "(" +
                            "'" + mother_uid + "'," +
                            "'" + spVaccineName.getSelectedItem().toString() + "'," +
                            "'" + etAdministeredDate.getText().toString() + "'," +
                            "'" + String.valueOf(spAdministeredInHC.getSelectedItemPosition() - 1) + "'," +
                            "'" + etFollowUpDate.getText().toString() + "'," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + added_on + "'," +
                            "'0'," +
                            "'" + login_useruid + "'," +
                            "'0'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000666", "Query: " + ans1);
                     Log.d("000666", "Vaccination Data: " + res.toString());


                    if (res.toString().equalsIgnoreCase("true")) {
                        final Snackbar snackbar = Snackbar.make(v, "Vaccination form added successfully", Snackbar.LENGTH_SHORT);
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
                                finish();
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

                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(ctx, Mother_VaccinationRecordList_Activity.class);
                            intent.putExtra("u_id", mother_uid);
                            startActivity(intent);

                        }
                    }, 1200);
                } catch (Exception e) {
                    //    pbProgress_card.setVisibility(View.GONE);
                    Log.d("000666", "Growth Monitoring Err: " + e.getMessage());
                    Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
                } finally {

                }

            }
        });
    }

    private void spinner_data() {


        try {

            Utils.setSpinneerMRVaccine(ctx, spVaccineName);
            spVaccineName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000666", "Error spVaccineName:  " + e.getMessage());
        }


        //////////////////////Select spExclusive Breast Feeding  ////////////////////////////////////
        try {
            final ArrayAdapter<CharSequence> adptr_exbf = ArrayAdapter.createFromResource(this, R.array.array_exclusive_breast_feeding, android.R.layout.simple_spinner_item);
            adptr_exbf.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spAdministeredInHC.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_exbf,
                            R.layout.sp_title_referred,
                            this)
            );


            spAdministeredInHC.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000666", "Error spReferBy:  " + e.getMessage());
        }

    }

    public void Dialog_AdministeredDate() {


        final Calendar c = Calendar.getInstance();
        int mYear = c.get(Calendar.YEAR);
        int mMonth = c.get(Calendar.MONTH);
        int mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(ctx, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {
                        String selected_month, selected_day, selected_year = "null";
                        if (monthOfYear <= 8) {

                             selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("000987", "IF Selected Month: " + selected_month);

                        } else {
                             selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("000987", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                             selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("000987", "IF Selected Day: " + selected_day);

                        } else {
                             selected_day = String.valueOf(dayOfMonth);
                            Log.d("000987", "ELSE Selected Day: " + selected_day);
                        }
                         selected_year = String.valueOf(year);
                        Log.d("000987", "Selected Year: " + selected_year);

                        etAdministeredDate.setText(selected_year + "-" + selected_month + "-" + selected_day);
                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    public void Dialog_FollowUpDate() {


        final Calendar c = Calendar.getInstance();
        int mYear = c.get(Calendar.YEAR);
        int mMonth = c.get(Calendar.MONTH);
        int mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(ctx, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {
                        String selected_month, selected_day, selected_year = "null";
                        if (monthOfYear <= 8) {

                             selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("000987", "IF Selected Month: " + selected_month);

                        } else {
                             selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("000987", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                             selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("000987", "IF Selected Day: " + selected_day);

                        } else {
                             selected_day = String.valueOf(dayOfMonth);
                            Log.d("000987", "ELSE Selected Day: " + selected_day);
                        }
                         selected_year = String.valueOf(year);
                        Log.d("000987", "Selected Year: " + selected_year);

                        etFollowUpDate.setText(selected_year + "-" + selected_month + "-" + selected_day);
                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }
}
