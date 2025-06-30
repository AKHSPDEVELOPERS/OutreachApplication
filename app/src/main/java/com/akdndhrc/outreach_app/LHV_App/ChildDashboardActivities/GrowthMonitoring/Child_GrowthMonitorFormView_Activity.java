package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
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
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;


import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class Child_GrowthMonitorFormView_Activity extends AppCompatActivity {


    Context ctx = Child_GrowthMonitorFormView_Activity.this;
    ImageView iv_editform, iv_receipt;
    Lister ls;

    Spinner spExBreastFeeding, spStunted, spNutritional, spAssessmentOutcome;
    Button btn_submit;

    EditText et_Weight, et_Height;

    String child_uid, TodayDate, login_useruid, added_on, bill_id, dateOfBirth, gender;

    ProgressBar pbProgress;

    Dialog alertDialog;
    JSONObject jsonObject;
    String[][] mData_GM;

    String[][] mData_billing;
    String selectedService, selectedRates, print_servicesNameAndRates;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_growth_monitor_form_view);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_GrowthMonitorFormView_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");
        added_on = getIntent().getExtras().getString("added_on");
        bill_id = getIntent().getExtras().getString("bill_id");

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
        iv_receipt = findViewById(R.id.iv_receipt);
        pbProgress = findViewById(R.id.pbProgress);


        spExBreastFeeding = findViewById(R.id.spExBreastFeeding);
        spStunted = findViewById(R.id.spStunted);
        spNutritional = findViewById(R.id.spNutritional);
        spAssessmentOutcome = findViewById(R.id.spAssessmentOutcome);

        et_Height = findViewById(R.id.et_Height);
        et_Weight = findViewById(R.id.et_Weight);


        //Button
        btn_submit = findViewById(R.id.btn_submit);
        btn_submit.setVisibility(View.GONE);


        iv_receipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                print_receipt();
            }
        });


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
                        spStunted.setEnabled(true);
                        spNutritional.setEnabled(true);
                        spAssessmentOutcome.setEnabled(true);


                        et_Weight.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                        et_Height.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));


                        btn_submit.setVisibility(View.VISIBLE);
                        pbProgress.setVisibility(View.GONE);
                        iv_editform.setVisibility(View.GONE);

                    }
                }, 1500);

            }
        });

        et_Weight.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                triggerZScoreCalculation(); // safe method call
            }
        });

        et_Height.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                triggerZScoreCalculation(); // safe method call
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

                if (spStunted.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Stunted", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (spNutritional.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Nutritional Status", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                update_data(v);
            }
        });
    }

    private void triggerZScoreCalculation() {
        String height = et_Height.getText().toString().trim();
        String weight = et_Weight.getText().toString().trim();

        if (!height.isEmpty() && !weight.isEmpty()) {
            try {
                double h = Double.parseDouble(height);
                double w = Double.parseDouble(weight);

                // Only proceed if values are positive
                if (h > 0 && w > 0) {
                    calcLW(height, weight);
                }
            } catch (NumberFormatException e) {
                // Optionally handle invalid number format
            }
        }
    }
    public void calcLW(String heightInput, String weightInput) {

        try {
            Log.d("calcLW", "---------------> LENGTH TO WEIGHT <-------------------");

            // Step 1: Parse original yyyy-MM-dd format
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date dobDate = isoFormat.parse(dateOfBirth);
            Date todayDate = isoFormat.parse(TodayDate);

            // Step 2: Convert to dd-MM-yyyy (for display only if needed)
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            String formattedDob = displayFormat.format(dobDate);
            String formattedToday = displayFormat.format(todayDate);

            Log.d("calcLW", "DOB (dd-MM-yyyy): " + formattedDob);
            Log.d("calcLW", "Today (dd-MM-yyyy): " + formattedToday);

            // Step 3: Calculate difference in days
            long diffInMillis = todayDate.getTime() - dobDate.getTime();
            int days = (int) TimeUnit.MILLISECONDS.toDays(diffInMillis);
            Log.d("calcLW", "Days between DOB and Visit: " + days);

            int genderSelected = gender.equals("1") ? 1 : 2;
            Log.d("calcLW", "GENDER: " + genderSelected);

            String jsonString = loadJSONFromAsset("zScore_LW.json");
            JSONArray jsonArray = new JSONArray(jsonString);

            double height = Double.parseDouble(heightInput);
            double weight = Double.parseDouble(weightInput);

            String category = (days >= 0 && days <= 730) ? "WL" : "WH";

            if (category.equals("WL")) {
                Log.d("calcLW", "DAYS BETWEEN 0 TO 730  ITS RECUMBENT CHILD!!!!!!");
            } else {
                Log.d("calcLW", "ELSE DAYS GREATER THAN 730  ITS STANDARD CHILD!!!!!!");
            }

            double zScore = -1;
            boolean found = false;

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject entry = jsonArray.getJSONObject(i);

                if (entry.getString("cat").equals(category) &&
                        entry.getString("measure").equals(String.valueOf(height)) &&
                        entry.getInt("sex") == genderSelected) {

                    double l = entry.getDouble("l");
                    double m = entry.getDouble("m");
                    double s = entry.getDouble("s");

                    Log.d("calcLW", "l: " + l + ", m: " + m + ", s: " + s);

                    zScore = calZScore(weight, l, m, s);
                    Log.d("calcLW", "ZScore of LW ---- " + zScore);


                    if (zScore < -3) {
                        Log.d("calcLW", "SAM");
                        spAssessmentOutcome.setSelection(1);

                    } else if (zScore > -3 && zScore < -2) {
                        Log.d("calcLW", "MAM");
                        spAssessmentOutcome.setSelection(2);

                    } else {
                        Log.d("calcLW", "Normal Growth");
                        spAssessmentOutcome.setSelection(3);
                    }
                    found = true;
                    break;
                }
            }

            if (!found) {
                Log.d("calcLW", "Z-Score Data Not Found");
                spAssessmentOutcome.setSelection(0);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.d("calcLW", "Error in Calculation: " + e.getMessage());
        }
    }
    public double calZScore(double y, double l, double m, double s) {
        double zIndex = (Math.pow(y / m, l) - 1) / (s * l);
        double zScore;

        double sd3Pos = calSD(3, l, m, s);
        double sd3Neg = calSD(-3, l, m, s);
        double sd23Pos = sd3Pos - calSD(2, l, m, s);
        double sd23Neg = calSD(-2, l, m, s) - sd3Neg;

        if (zIndex >= -3 && zIndex <= 3) {
            zScore = zIndex;
        } else if (zIndex > 3) {
            zScore = 3 + ((y - sd3Pos) / sd23Pos);
        } else {
            zScore = -3 + ((y - sd3Neg) / sd23Neg);
        }

        return zScore;
    }
    public double calSD(int num, double l, double m, double s) {
        double step1 = 1 + (l * s * num);
        double step2;
        double sd;

        if (step1 < 0) {
            step2 = Math.pow(Math.abs(step1), 1.0 / l);
            sd = m * step2 * -1;
        } else {
            step2 = Math.pow(step1, 1.0 / l);
            sd = m * step2;
        }

        return sd;
    }
    public String loadJSONFromAsset(String fileName) {
        try (InputStream is = ctx.getAssets().open(fileName)) {
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            return new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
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
                jsonObject.put("AssessmentOutcome", "" + spAssessmentOutcome.getSelectedItem().toString());
                jsonObject.put("AssessmentOutcome_pos", "" + String.valueOf(spAssessmentOutcome.getSelectedItemPosition() - 1));
                jsonObject.put("ExclusiveBreastFeeding", "" + spExBreastFeeding.getSelectedItem().toString());
                jsonObject.put("ExclusiveBreastFeeding_pos", "" + String.valueOf(spExBreastFeeding.getSelectedItemPosition() - 1));
                jsonObject.put("Stunted", "" + spStunted.getSelectedItem().toString());
                jsonObject.put("Stunted_pos", "" + String.valueOf(spStunted.getSelectedItemPosition() - 1));
                jsonObject.put("Nutritional", "" + spNutritional.getSelectedItem().toString());
                jsonObject.put("Nutritional_pos", "" + String.valueOf(spNutritional.getSelectedItemPosition() - 1));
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
            Log.d("000666", "Error spExBreastFeeding: " + e.getMessage());
        }


        ///////////////////////Select SpStunted  ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_referred = ArrayAdapter.createFromResource(this, R.array.array_stunted, android.R.layout.simple_spinner_item);
            adptr_referred.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spStunted.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_referred,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));


            spStunted.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
        } catch (Exception e) {
            Log.d("000333", "Error spStunted: " + e.getMessage());
        }


        ///////////////////////Select SpNutritional  ////////////////////////////////////
        try {

            final ArrayAdapter<CharSequence> adptr_nutritional = ArrayAdapter.createFromResource(this, R.array.array_nutritional, android.R.layout.simple_spinner_item);
            adptr_nutritional.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spNutritional.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_nutritional,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));

            spNutritional.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } catch (Exception e) {
            Log.d("000333", "Error spNutritional: " + e.getMessage());
        }

        ///////////////////////Select SpAssessment Outcome  ////////////////////////////////////
        try {
            final ArrayAdapter<CharSequence> adpt_assessment_outcome = ArrayAdapter.createFromResource(this, R.array.array_assessment_outcome, android.R.layout.simple_spinner_item);
            adpt_assessment_outcome.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spAssessmentOutcome.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adpt_assessment_outcome,
                            R.layout.sp_title_referred,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));

            spAssessmentOutcome.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } catch (Exception e) {
            Log.d("000333", "Error spNutritional:  " + e.getMessage());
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
            spStunted.setEnabled(false);
            spNutritional.setEnabled(false);
            spAssessmentOutcome.setEnabled(false);

            Log.d("000100", "mData_GM: " + mData_GM.toString());

            jsonObject = new JSONObject(mData_GM[0][0]);

            et_Weight.setText(jsonObject.getString("Weight"));
            et_Height.setText(jsonObject.getString("Height"));
            spExBreastFeeding.setSelection(Integer.parseInt(jsonObject.getString("ExclusiveBreastFeeding_pos")) + 1);
            spStunted.setSelection(Integer.parseInt(jsonObject.getString("Stunted_pos")) + 1);
            spNutritional.setSelection(Integer.parseInt(jsonObject.getString("Nutritional_pos")) + 1);

            if(jsonObject.has("AssessmentOutcome")){
                spAssessmentOutcome.setSelection(Integer.parseInt(jsonObject.getString("AssessmentOutcome_pos")) + 1);
            }


            String[][] mData = ls.executeReader("SELECT dob, gender from REGISTRATION" +
                    " where member_uid='" + child_uid + "'");
            Log.d("000256", "Length: " + mData.length);

            if (mData.length > 0) {
                dateOfBirth = mData[0][0];
                gender = mData[0][1];

                Log.d("000256", "Date of Birth: " + dateOfBirth);
                Log.d("000256", "Gender: " + gender);
                Log.d("000256", "TodayDate: " + TodayDate);
            }


        } catch (Exception e) {
            Log.d("00a0100", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something Wrong !!!", Toast.LENGTH_SHORT).show();
        }
    }


    private void print_receipt() {
        final Dialog alertDialog = new Dialog(ctx);
        LayoutInflater layout = LayoutInflater.from(ctx);
        final View dialogView = layout.inflate(R.layout.dialog_receipt, null);
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        alertDialog.setContentView(dialogView);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setCancelable(false);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        alertDialog.show();

        //Relative Layout
        RelativeLayout rl_Print = dialogView.findViewById(R.id.rl_Print);
        RelativeLayout rl_Cancel = dialogView.findViewById(R.id.rl_Cancel);

        //TextView
        TextView tvBillingId = dialogView.findViewById(R.id.tvBillingId);
        TextView tvType = dialogView.findViewById(R.id.tvType);
        TextView tvServiceName = dialogView.findViewById(R.id.tvServiceName);
        TextView tvConductedBy = dialogView.findViewById(R.id.tvConductedBy);
        TextView tvTotalRate = dialogView.findViewById(R.id.tvTotalRate);
        TextView tvTotalDiscount = dialogView.findViewById(R.id.tvTotalDiscount);


        try {
            mData_billing = ls.executeReader("SELECT t0.bill_id,t0.type,t0.service_name,t0.performed_by,t0.total_amount,t0.metadata,t1.name,t1.mr_no,t1.dob,t0.service_rate from SERVICESPROVIDED t0 " +
                    " INNER JOIN REGISTRATION t1 ON t0.member_uid =t1.member_uid" +
                    " where t0.member_uid='" + child_uid + "' AND t0.bill_id ='" + bill_id + "'");
            Log.d("000256", "Length: " + mData_billing.length);

            jsonObject = new JSONObject(mData_billing[0][5]);
            selectedService = "";
            selectedRates = "";
            print_servicesNameAndRates = "";


            for (int i = 0; i < mData_billing.length; i++) {

                if (selectedService == "") {
                    selectedService = mData_billing[i][2];
                    selectedRates = mData_billing[i][9];
//                    print_servicesNameAndRates=  mData_billing[i][2]+"      "+" Rs " +mData_billing[i][9];
//                    if (mData_billing[i][])
                    print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "\n";

                    Log.d("000256", "selectedService IF: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate IF: " + print_servicesNameAndRates);


                } else {
                    selectedService += "\n" + mData_billing[i][2];
                    selectedRates += "\n" + mData_billing[i][9];
//                    print_servicesNameAndRates += "\n" + mData_billing[i][2]+"                 "+" Rs. " +mData_billing[i][9];
                    print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "\n";

                    Log.d("000256", "selectedService  ELSE: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate ELSE: " + print_servicesNameAndRates);
                }
            }
            tvBillingId.setText(mData_billing[0][0]);
            tvType.setText(mData_billing[0][1]);
            tvServiceName.setText(selectedService);
            tvConductedBy.setText(jsonObject.getString("ConductedBy"));
            tvTotalDiscount.setText(jsonObject.getString("Discount"));
            tvTotalRate.setText(mData_billing[0][4] + " Rs");


        } catch (Exception e) {
            Log.d("000369", "Err: " + e.getMessage());
            Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
        }

        rl_Cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();

            }
        });

        rl_Print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();

                generateReceipt();
            }
        });
    }

    public void generateReceipt() {
        try {
            // Get current date and time
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            Calendar calendar = Calendar.getInstance();

            String bill_date = dateFormat.format(calendar.getTime());
            String bill_time = timeFormat.format(calendar.getTime());

            String dataToPrint = "<BAF>" +
                    "Date: " + bill_date + "                    Time: " + bill_time + "\n\n" +
                    "               Outreach Application\n\n" +

                    // Bill Details
                    "Bill#: " + bill_id + "\n" +
                    "MR Number: " + mData_billing[0][7] + "\n" +
                    "Patient Name: " + mData_billing[0][6] + "\n" +
                    "DOB: " + mData_billing[0][8] + "\n\n" +
                    "Type: Growth Monitoring\n\n" +

                    "-----------------------------------------------\n" +
                    "Item                                  Price\n" +
                    "-----------------------------------------------\n" +

                    print_servicesNameAndRates +

                    "-----------------------------------------------\n" +
                    padddString("Subtotal", jsonObject.getString("Rate")) + "\n" +
                    padddString("Discount", jsonObject.getString("Discount")) + "\n" +

                    "-----------------------------------------------\n" +
                    padddString("Total", mData_billing[0][4]) + "\n" +

                    "-----------------------------------------------\n\n" +
                    "                    Thank You\n\n\n\n";

            // Print the receipt
            printWithBluetoothApp(dataToPrint);

        } catch (Exception e) {
            Log.d("ReceiptError", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something went wrong!", Toast.LENGTH_SHORT).show();
        }
    }

    public static String padddString(String item, String price) {
        int maxLineLength = 48; // Total line length allowed
        int priceLength = 10;  // Fixed length for the price column, including "Rs." prefix
        int itemMaxLength = maxLineLength - priceLength; // Maximum length for the item column

        StringBuilder result = new StringBuilder();

        // If the item length exceeds its maximum, split it into multiple lines
        if (item.length() > itemMaxLength) {
            String[] words = item.split(" ");
            StringBuilder line = new StringBuilder();

            for (String word : words) {
                if (line.length() + word.length() + 1 > itemMaxLength) {
                    result.append(line.toString().trim()).append("\n");
                    line.setLength(0); // Clear the line
                }
                line.append(word).append(" ");
            }
            result.append(line.toString().trim()); // Append the remaining text
        } else {
            result.append(item);
        }

        // Pad the last line with spaces and append the price
        String lastLine = result.toString().split("\n")[result.toString().split("\n").length - 1];
        int spaces = maxLineLength - (lastLine.length() + priceLength);
        for (int i = 0; i < spaces; i++) {
            result.append(" ");
        }
        result.append("Rs.").append(price.trim());

        return result.toString();
    }

    private void printWithBluetoothApp(String dataToPrint) {
        String packageName = "mate.bluetoothprint"; // App's package name

        if (isAppInstalled(packageName)) {
            // App is installed, proceed to print
            try {
                Intent intentPrint = new Intent();
                intentPrint.setAction(Intent.ACTION_SEND);
                intentPrint.setPackage(packageName); // Target the specific app
                intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
                intentPrint.setType("text/plain");
                ctx.startActivity(intentPrint);
            } catch (Exception e) {
                Log.d("PrintError", "Error: " + e.getMessage());
            }
        } else {
            // App is not installed, redirect to Play Store

            redirectToPlayStore(packageName);
        }
    }

    private boolean isAppInstalled(String packageName) {
        try {
            PackageManager pm = ctx.getPackageManager();
            pm.getPackageInfo(packageName, PackageManager.GET_META_DATA);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d("isAppInstalled", "App not found: " + packageName);
            return false;
        } catch (Exception e) {
            Log.d("isAppInstalled", "Error checking app: " + e.getMessage());
            return false;
        }
    }


    private void redirectToPlayStore(String packageName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("market://details?id=" + packageName));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Exception e) {
            // If Play Store is unavailable, open in a browser
            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(browserIntent);
        }
    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

}