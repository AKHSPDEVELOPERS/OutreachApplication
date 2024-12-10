package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherReferralActivities;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Handler;
import com.google.android.material.snackbar.Snackbar;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Mother_ReferralFormView_Activity extends AppCompatActivity {

    Context ctx = Mother_ReferralFormView_Activity.this;


    Spinner spBillId, spReferTo, spReferType, spReferBy, spReferReason;
    Button btn_submit;
    EditText etBillId;
    ImageView iv_editform;

    String mother_uid, TodayDate, login_useruid, added_on;
    String[][] mData_referral;

    ProgressBar pbProgress;
    JSONObject jsonObject;
    Dialog alertDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_referral_form_view);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_ReferralFormView_Activity.class));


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
         //   Log.d("000888", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000888", "Shared Err:" + e.getMessage());
        }


        //ImageView
        iv_editform = findViewById(R.id.iv_editform);

        //EditText
        etBillId = findViewById(R.id.etBillId);

        //Spinner
        spBillId = findViewById(R.id.spBillId);
        spReferTo = findViewById(R.id.spReferTo);
        spReferType = findViewById(R.id.spReferType);
        spReferBy = findViewById(R.id.spReferBy);
        spReferReason = findViewById(R.id.spReferralReason);

        //Button
        btn_submit = findViewById(R.id.btn_submit);


        //pbProgress
        pbProgress = findViewById(R.id.pbProgress);

        spinner_data();

        iv_editform.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pbProgress.setVisibility(View.VISIBLE);

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        spReferBy.setEnabled(true);
                        spReferReason.setEnabled(true);
                        spReferTo.setEnabled(true);
                        spReferType.setEnabled(true);

                        btn_submit.setVisibility(View.VISIBLE);
                        pbProgress.setVisibility(View.GONE);
                        iv_editform.setVisibility(View.GONE);


                    }
                }, 1500);

            }
        });
        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {


                if (spReferTo.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Refer To", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (spReferType.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Refer Type", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spReferReason.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Refer Reason", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                if (spReferBy.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Refer By", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                update_data(v);

            }
        });

    }

    private void spinner_data() {

        //////////////////////// Bill ID //////////////////////////
        try {

          /*  Lister ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("SELECT bill_id,type from SERVICESPROVIDED where member_uid='" + mother_uid + "'  GROUP BY bill_id ");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0] + "-" + mData[i][1]);
            }

            Log.d("000888", "spBill name: " + a);

            String[] bill_id = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, bill_id); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spBillId.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_referralreason,
                            ctx));
*/
            spBillId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });

        } catch (Exception ex) {
            Log.d("000888", "Exception spPerformedBy:  " + ex);
            ex.printStackTrace();
        }

        //////////////////////Select Facility Name  ////////////////////////////////////
        try {

            Utils.setSpinnerReferTo(ctx, spReferTo);
            spReferTo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000888", "Error spReferTo:  " + e.getMessage());
        }


        //////////////////////Select Refer Typr  ////////////////////////////////////
        try {

            Utils.setSpinnerReferType(ctx, spReferType);
            spReferType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000888", "Error spReferType:  " + e.getMessage());
        }

        /////////////////////Select spReferralReason  ////////////////////////////////////
        try {

            Utils.setSpinnerReferralReason(ctx, spReferReason);
            spReferReason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000666", "Error spReferReason:  " + e.getMessage());
        }

        //////////////////////Select spReferBy  ////////////////////////////////////
        try {

            Utils.setSpinnerReferBy(ctx, spReferBy);
            spReferBy.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000888", "Error spReferBy:  " + e.getMessage());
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
                jsonObject.put("ReferTo", "" + spReferTo.getSelectedItem().toString());
                jsonObject.put("ReferTo_pos", "" + String.valueOf(spReferTo.getSelectedItemPosition() - 1));
                jsonObject.put("ReferType", "" + spReferType.getSelectedItem().toString());
                jsonObject.put("ReferType_pos", "" + String.valueOf(spReferType.getSelectedItemPosition() - 1));
                jsonObject.put("ReferReason", "" + spReferReason.getSelectedItem().toString());
                jsonObject.put("ReferReason_pos", "" + String.valueOf(spReferReason.getSelectedItemPosition() - 1));
                jsonObject.put("ReferBy", "" + spReferBy.getSelectedItem().toString());
                jsonObject.put("ReferBy_pos", "" + String.valueOf(spReferBy.getSelectedItemPosition() - 1));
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

                        String update_record = "UPDATE REFERRAL SET " +
                                "refer_to='" + String.valueOf(spReferTo.getSelectedItemPosition() - 1) + "'," +
                                "refer_type='" + String.valueOf(spReferType.getSelectedItemPosition() - 1)+ "'," +
                                "refer_reason='" + String.valueOf(spReferReason.getSelectedItemPosition() - 1)+ "'," +
                                "refer_by='" + String.valueOf(spReferBy.getSelectedItemPosition() - 1) + "'," +
                                "metadata='" + jsonObject.toString() + "'" +
                                "WHERE member_uid = '" + mother_uid + "' AND added_on = '"+added_on+"'";
                        ls.executeNonQuery(update_record);

                        Boolean res = ls.executeNonQuery(update_record);
                        Log.d("000654", "Updated Referral DAta: " + update_record);
                        Log.d("000654", "Query: " + res.toString());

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

    @Override
    protected void onResume() {
        super.onResume();

        try {
            final Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            mData_referral = ls.executeReader("Select  bill_id, refer_to, refer_type,refer_reason,refer_by,metadata,record_date from REFERRAL where member_uid = '" + mother_uid + "' AND added_on ='"+added_on+"'");

            String json = mData_referral[0][5];

             jsonObject = new JSONObject(json);
            Log.d("000123", "bill_id: " + mData_referral[0][0]);
            Log.d("000123", "refer_to: " + mData_referral[0][1]);
            Log.d("000123", "refer_type: " + mData_referral[0][2]);
            Log.d("000123", "refer_by: " + mData_referral[0][3]);
            Log.d("000123", "metadata: " + mData_referral[0][4]);


            etBillId.setEnabled(false);
            spBillId.setEnabled(false);
            spReferTo.setEnabled(false);
            spReferReason.setEnabled(false);
            spReferType.setEnabled(false);
            spReferBy.setEnabled(false);

            if (mData_referral[0][6].equalsIgnoreCase(TodayDate))
            {
            }
            else{
                Toast.makeText(ctx, "Form edit date has been expired.", Toast.LENGTH_SHORT).show();
                iv_editform.setVisibility(View.GONE);
            }

            etBillId.setText(jsonObject.getString("BillingId"));

            spReferTo.setSelection(Integer.parseInt(mData_referral[0][1])+1);
            spReferType.setSelection(Integer.parseInt(mData_referral[0][2])+1);
            spReferReason.setSelection(Integer.parseInt(mData_referral[0][3])+1);
            spReferBy.setSelection(Integer.parseInt(mData_referral[0][4])+1);

            ls.closeDB();

        } catch (Exception e) {
            e.printStackTrace();
            Log.d("000123", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something Wrong!!", Toast.LENGTH_SHORT).show();
        }

    }

            ////////////////////////////////////// sp Refer To ////////////////
       /*     try {
                int mPos = 0;
                for (int i = 0; i < Utils.referTo.length; i++) {
                    Log.d("000100", "Lop: " + i);
                    Log.d("000100", "ArrayReferTo: " + Utils.referTo[i]);
                    if (Utils.referTo[i].trim().equals(mData_referral[0][1].trim())) {
                        Log.d("000100", Utils.referTo[i] + "   ====   " + mData_referral[0][1]);
                        Log.d("000100", "loop value: " + i);

                        mPos = i;
                        spReferTo.setSelection(mPos + 1);
                    } else {
                        Log.d("000100", "spReferTo NOT Match !!!: ");
                    }
                }

            } catch (Exception e) {
                Log.d("000100", "spReferTo Err: " + e.getMessage());
            }

            ////////////////////////////////////// sp ReferType////////////////
            try {
                int mPos = 0;
                for (int i = 0; i < Utils.referType.length; i++) {
                    Log.d("000900", "Lop: " + i);
                    Log.d("000900", "ArrayReferType: " + Utils.referType[i]);
                    if (Utils.referType[i].trim().equals(mData_referral[0][2].trim())) {
                        Log.d("000900", Utils.referType[i] + "   ====   " + mData_referral[0][2]);
                        Log.d("000100", "loop value: " + i);

                        mPos = i;
                        spReferType.setSelection(mPos + 1);
                    } else {
                        Log.d("000900", "spReferType NOT Match !!!: ");
                    }
                }

            } catch (Exception e) {
                Log.d("000900", "spReferType Err: " + e.getMessage());
            }

            ////////////////////////////////////// sp Refer Reason ////////////////
            try {
                int mPos = 0;
                for (int i = 0; i < Utils.referReason.length; i++) {
                    Log.d("000100", "Lop: " + i);
                    Log.d("000100", "ArrayReferReason: " + Utils.referReason[i]);
                    if (Utils.referReason[i].trim().equals(jsonObject.getString("ReferReason").trim())) {
                        Log.d("000100", Utils.referReason[i] + "   ====   " + jsonObject.getString("ReferReason"));
                        Log.d("000100", "loop value: " + i);

                        mPos = i;
                        spReferReason.setSelection(mPos + 1);
                    } else {
                        Log.d("000100", "spReferReason NOT Match !!!: ");
                    }
                }

            } catch (Exception e) {
                Log.d("000100", "spReferReason Err: " + e.getMessage());
            }


            ////////////////////////////////////// sp Refer By ////////////////
            try {
                int mPos = 0;
                for (int i = 0; i < Utils.referBy.length; i++) {
                    Log.d("000100", "Lop: " + i);
                    Log.d("000100", "ArrayReferBy: " + Utils.referBy[i]);
                    if (Utils.referBy[i].trim().equals(mData_referral[0][3].trim())) {
                        Log.d("000100", Utils.referBy[i] + "   ====   " + mData_referral[0][3]);
                        Log.d("000100", "loop value: " + i);

                        mPos = i;
                        spReferBy.setSelection(mPos + 1);
                    } else {
                        Log.d("000100", "spReferBy NOT Match !!!: ");
                    }
                }

            } catch (Exception e) {
                Log.d("000100", "spReferBy Err: " + e.getMessage());
            }

*/




    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }
}
