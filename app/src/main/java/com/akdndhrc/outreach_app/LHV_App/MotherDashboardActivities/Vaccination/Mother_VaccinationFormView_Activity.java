package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Vaccination;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Mother_VaccinationFormView_Activity extends AppCompatActivity {


    Context ctx = Mother_VaccinationFormView_Activity.this;
    ImageView iv_editform;
    Lister ls;

    Spinner spVaccineName, spAdministeredInHC;
    Button btn_submit;

    EditText etAdministeredDate, etFollowUpDate;


    String mother_uid, TodayDate, login_useruid, added_on;

    ProgressBar pbProgress;

    Dialog alertDialog;
    JSONObject jsonObject;
    String[][] mData_Vaccination;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccination_form_view);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_VaccinationFormView_Activity.class));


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


        } catch (Exception e) {
            Log.d("000123", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_editform = findViewById(R.id.iv_editform);
        pbProgress = findViewById(R.id.pbProgress);


        spVaccineName = findViewById(R.id.spVaccineName);
        spAdministeredInHC = findViewById(R.id.spAdministeredInHC);
        etAdministeredDate = findViewById(R.id.etAdministeredDate);
        etFollowUpDate = findViewById(R.id.etFollowUpDate);



        //Button
        btn_submit = findViewById(R.id.btn_submit);
        btn_submit.setVisibility(View.GONE);

        iv_editform.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pbProgress.setVisibility(View.VISIBLE);

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        etAdministeredDate.setEnabled(true);
                        etFollowUpDate.setEnabled(true);
                        spVaccineName.setEnabled(true);
                        spAdministeredInHC.setEnabled(true);


                        etAdministeredDate.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                        etFollowUpDate.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));


                        btn_submit.setVisibility(View.VISIBLE);
                        pbProgress.setVisibility(View.GONE);
                        iv_editform.setVisibility(View.GONE);

                    }
                }, 1500);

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

        spinner_data();

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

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
                update_data(v);
            }
        });
    }


    public void update_data(final View v) {


        alertDialog = new Dialog(ctx);
        LayoutInflater layout = LayoutInflater.from(ctx);
        final View dialogView = layout.inflate(R.layout.loading_dialog_layout, null);

        alertDialog.setContentView(dialogView);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setCancelable(false);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        alertDialog.show();


        try {

            final String updated_added_on = String.valueOf(System.currentTimeMillis());

            SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Calendar c = Calendar.getInstance();
            final String updated_datetime = dates.format(c.getTime());

            if (jsonObject.has("lat")) {


                String[][] mData = ls.executeReader("select code,active,epi from MR_VACCINE where vaccine='" + spVaccineName.getSelectedItem().toString() + "'");


                jsonObject.put("VaccineName", "" + spVaccineName.getSelectedItem().toString());
                jsonObject.put("VaccineName_pos", "" + String.valueOf(spVaccineName.getSelectedItemPosition() - 1));
                jsonObject.put("VaccineCode", "" + mData[0][0]);
                jsonObject.put("VaccineActive", "" + mData[0][1]);
                jsonObject.put("VaccineEPI", "" + mData[0][2]);
                jsonObject.put("AdministeredInHC", "" + spAdministeredInHC.getSelectedItem().toString());
                jsonObject.put("AdministeredInHC_pos", "" + String.valueOf(spAdministeredInHC.getSelectedItemPosition() - 1));
                jsonObject.put("AdministeredDate", "" + etAdministeredDate.getText().toString());
                jsonObject.put("FollowUpDate", "" + etFollowUpDate.getText().toString());
                jsonObject.put("Updated_datetime", "" + updated_datetime);
                jsonObject.put("Updated_added_on", "" + updated_added_on);
                jsonObject.put("updated_addedBy", "" + login_useruid);
            }

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    try {

                        String update_record = "UPDATE VACCINATION SET " +
                                "vaccine_name='" + spVaccineName.getSelectedItem().toString() + "'," +
                                "administered_date='" + etAdministeredDate.getText().toString() + "'," +
                                "administered_hc='" + String.valueOf(spAdministeredInHC.getSelectedItemPosition() - 1) + "'," +
                                "follow_up_date='" + etFollowUpDate.getText().toString() + "'," +
                                "metadata='" + jsonObject.toString() + "'" +
                                "WHERE member_uid = '" + mother_uid + "' AND added_on = '" + added_on + "'";
                        ls.executeNonQuery(update_record);

                        Boolean res = ls.executeNonQuery(update_record);
                        Log.d("000100", "Updated Vaccination DAta: " + update_record);
                        Log.d("000100", "Query: " + res.toString());

                        if (res == true) {
                            final Snackbar snackbar = Snackbar.make(v, "Data updated successfully", Snackbar.LENGTH_SHORT);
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
                                    finish();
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
                    }
                }
            }, 3000);

        } catch (Exception e) {
            alertDialog.dismiss();
            //  Toast.makeText(ctx, "Error", Toast.LENGTH_SHORT).show();
            Log.d("000654", " Error" + e.getMessage());
        }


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
    protected void onResume() {
        super.onResume();

        try {

            ls = new Lister(ctx);
            ls.createAndOpenDB();

            mData_Vaccination = ls.executeReader("Select metadata,record_date from VACCINATION where member_uid = '" + mother_uid + "' and added_on = '" + added_on + "'");

            etAdministeredDate.setEnabled(false);
            etFollowUpDate.setEnabled(false);
            etAdministeredDate.setTextColor(ctx.getResources().getColor(R.color.grey_color));
            etFollowUpDate.setTextColor(ctx.getResources().getColor(R.color.grey_color));


            spVaccineName.setEnabled(false);
            spAdministeredInHC.setEnabled(false);

            Log.d("000100", "mData_GM: " + mData_Vaccination.toString());

            jsonObject = new JSONObject(mData_Vaccination[0][0]);

            etAdministeredDate.setText(jsonObject.getString("AdministeredDate"));
            etFollowUpDate.setText(jsonObject.getString("FollowUpDate"));
            spVaccineName.setSelection(Integer.parseInt(jsonObject.getString("VaccineName_pos")) + 1);
            spAdministeredInHC.setSelection(Integer.parseInt(jsonObject.getString("AdministeredInHC_pos")) + 1);

        } catch (Exception e) {
            Log.d("000100", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something Wrong !!!", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

}