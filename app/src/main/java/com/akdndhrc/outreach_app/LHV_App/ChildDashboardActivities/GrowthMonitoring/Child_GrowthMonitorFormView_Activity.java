package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;

import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;


import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Child_GrowthMonitorFormView_Activity extends AppCompatActivity {


    Context ctx = Child_GrowthMonitorFormView_Activity.this;
    ImageView iv_editform;
    Lister ls;

    Spinner spExBreastFeeding;
    Button btn_submit;

    EditText et_Weight, et_Height;

    String child_uid, TodayDate, login_useruid, added_on;

    ProgressBar pbProgress;

    Dialog alertDialog;
    JSONObject jsonObject;
    String[][] mData_GM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_growth_monitor_form_view);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_GrowthMonitorFormView_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");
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


        spExBreastFeeding = findViewById(R.id.spExBreastFeeding);
        et_Height = findViewById(R.id.et_Height);
        et_Weight = findViewById(R.id.et_Weight);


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

                        et_Weight.setEnabled(true);
                        et_Height.setEnabled(true);
                        spExBreastFeeding.setEnabled(true);


                        et_Weight.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                        et_Height.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));


                        btn_submit.setVisibility(View.VISIBLE);
                        pbProgress.setVisibility(View.GONE);
                        iv_editform.setVisibility(View.GONE);

                    }
                }, 1500);

            }
        });

        spinner_data();

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (et_Height.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Height", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (et_Weight.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Weight", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (spExBreastFeeding.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Exclusive Breast Feeding", Snackbar.LENGTH_SHORT);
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
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        alertDialog.show();


        try {

            final String updated_added_on = String.valueOf(System.currentTimeMillis());

            SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Calendar c = Calendar.getInstance();
            final String updated_datetime = dates.format(c.getTime());

            if (jsonObject.has("lat")) {

                jsonObject.put("Weight", "" + et_Weight.getText().toString());
                jsonObject.put("Height", "" + et_Height.getText().toString());
                jsonObject.put("ExclusiveBreastFeeding", "" + spExBreastFeeding.getSelectedItem().toString());
                jsonObject.put("ExclusiveBreastFeeding_pos", "" + String.valueOf(spExBreastFeeding.getSelectedItemPosition() - 1));
                jsonObject.put("Updated_datetime", "" + updated_datetime);
                jsonObject.put("Updated_added_on", "" + updated_added_on);
                jsonObject.put("updated_addedBy", "" + login_useruid);
            }

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    try {

                        String update_record = "UPDATE GROWTH_MONITORING SET " +
                                "weight='" + et_Weight.getText().toString() + "'," +
                                "height='" + et_Height.getText().toString() + "'," +
                                "exclusive_breast_feeding='" + String.valueOf(spExBreastFeeding.getSelectedItemPosition() - 1) + "'," +
                                "metadata='" + jsonObject.toString() + "'" +
                                "WHERE member_uid = '" + child_uid + "' AND added_on = '" + added_on + "'";
                        ls.executeNonQuery(update_record);

                        Boolean res = ls.executeNonQuery(update_record);
                        Log.d("000100", "Updated GMs DAta: " + update_record);
                        //Log.d("000100", "Query: " + res.toString());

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


        //////////////////////Select spExclusive Breast Feeding  ////////////////////////////////////
        try {
            final ArrayAdapter<CharSequence> adptr_exbf = ArrayAdapter.createFromResource(this, R.array.array_exclusive_breast_feeding, android.R.layout.simple_spinner_item);
            adptr_exbf.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spExBreastFeeding.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_exbf,
                            R.layout.sp_title_referred,
                            this)
            );


            spExBreastFeeding.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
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

    @Override
    protected void onResume() {
        super.onResume();

        try {

            ls = new Lister(ctx);
            ls.createAndOpenDB();

            mData_GM = ls.executeReader("Select metadata,record_date from GROWTH_MONITORING where member_uid = '" + child_uid + "' and added_on = '" + added_on + "'");

            et_Weight.setEnabled(false);
            et_Height.setEnabled(false);
            et_Weight.setTextColor(ctx.getResources().getColor(R.color.grey_color));
            et_Height.setTextColor(ctx.getResources().getColor(R.color.grey_color));


            spExBreastFeeding.setEnabled(false);

            Log.d("000100", "mData_GM: " + mData_GM.toString());

            jsonObject = new JSONObject(mData_GM[0][0]);

            et_Weight.setText(jsonObject.getString("Weight"));
            et_Height.setText(jsonObject.getString("Height"));
            spExBreastFeeding.setSelection(Integer.parseInt(jsonObject.getString("ExclusiveBreastFeeding_pos")) + 1);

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