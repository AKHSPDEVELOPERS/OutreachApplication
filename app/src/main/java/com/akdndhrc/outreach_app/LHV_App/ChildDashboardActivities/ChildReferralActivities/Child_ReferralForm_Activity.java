package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildReferralActivities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;

import com.google.android.material.snackbar.Snackbar;

import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;


public class Child_ReferralForm_Activity extends Activity {

    Context ctx = Child_ReferralForm_Activity.this;


    Spinner spBillId, spReferTo, spReferType, spReferBy, spReferReason;
    Button btn_submit;

    ImageView iv_home;

    String child_uid, TodayDate, login_useruid;
    /*double latitude;
    double longitude;
    ServiceLocation serviceLocation;*/


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_referral_form);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_ReferralForm_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");


        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            // Log.d("000666", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000666", "Shared Err:" + e.getMessage());
        }

        /*try {
            serviceLocation = new ServiceLocation(ctx);
            serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocation.callAsynchronousTask();
        } catch (Exception e) {
            L*og.d("000666", "GPS Service Err:  " + e.getMessage());
        }*/

        //ImageView
        iv_home = findViewById(R.id.iv_home);


        //Spinner
        spBillId = findViewById(R.id.spBillId);
        spReferTo = findViewById(R.id.spReferTo);
        spReferType = findViewById(R.id.spReferType);
        spReferBy = findViewById(R.id.spReferBy);
        spReferReason = findViewById(R.id.spReferralReason);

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

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {


                if (spBillId.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Billing Id", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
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

                //pbProgress_card.setVisibility(View.VISIBLE);

               /* if (serviceLocation.showCurrentLocation() == true) {
                    latitude = serviceLocation.getLatitude();
                    longitude = serviceLocation.getLongitude();
                    Log.d("000666", " latitude: " + latitude);
                    Log.d("000666", " longitude: " + longitude);
                } else {

                    serviceLocation.doAsynchronousTask.cancel();
                    try {
                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();

                        String[][] mData = ls.executeReader("SELECT max(added_on),metadata,count(*) from REFERRAL");

                        if (Integer.parseInt(mData[0][2]) > 0) {
                            JSONObject jsonObject = new JSONObject(mData[0][1]);
                            Log.d("000666", "  Last Latitude: " + jsonObject.getString("lat"));
                            Log.d("000666", "  Last Longitude: " + jsonObject.getString("lng"));

                            latitude = Double.parseDouble(jsonObject.getString("lat"));
                            longitude = Double.parseDouble(jsonObject.getString("lng"));

                            Toast.makeText(ctx, "Data GPS !!!", Toast.LENGTH_SHORT).show();
                        } else {
                            latitude = Double.parseDouble("0.0");
                            longitude = Double.parseDouble("0.0");
                            Toast.makeText(ctx, "Not Data GPS !!!", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {

                        Log.d("000666", "Read OPD Error Catch: " + e.getMessage());
                    }
                }
*/

                try {
                    Lister ls = new Lister(Child_ReferralForm_Activity.this);
                    ls.createAndOpenDB();

                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());

                    String added_on = String.valueOf(System.currentTimeMillis());


                    JSONObject jobj = new JSONObject();
                    jobj.put("lat", "" + "0.0");
                    jobj.put("lng", "" + "0.0");
                    jobj.put("BillingId", "" + spBillId.getSelectedItem().toString());
                    jobj.put("BillingId_pos", "" + String.valueOf(spBillId.getSelectedItemPosition() - 1));
                    jobj.put("ReferTo", "" + spReferTo.getSelectedItem().toString());
                    jobj.put("ReferTo_pos", "" + String.valueOf(spReferTo.getSelectedItemPosition() - 1));
                    jobj.put("ReferType", "" + spReferType.getSelectedItem().toString());
                    jobj.put("ReferType_pos", "" + String.valueOf(spReferType.getSelectedItemPosition() - 1));
                    jobj.put("ReferReason", "" + spReferReason.getSelectedItem().toString());
                    jobj.put("ReferReason_pos", "" + String.valueOf(spReferReason.getSelectedItemPosition() - 1));
                    jobj.put("ReferBy", "" + spReferBy.getSelectedItem().toString());
                    jobj.put("ReferBy_pos", "" + String.valueOf(spReferBy.getSelectedItemPosition() - 1));
                    jobj.put("Datetime", "" + datetime);
                    jobj.put("AddedOn", "" + added_on);
                    jobj.put("AddedBy", "" + login_useruid);


                    String ans1 = "insert into REFERRAL (uid, member_uid, bill_id, refer_to, refer_type,refer_reason,refer_by, metadata, record_date, added_on,added_by,is_disable)" +
                            "values" +
                            "(" +
                            "('" + TodayDate + "' || '-' || substr('000' || (SELECT count(*)+1 FROM REFERRAL WHERE uid LIKE '" + TodayDate + "%'), -3, 3)) ," +
                            "'" + child_uid + "'," +
                            "'" + spBillId.getSelectedItem().toString() + "'," +
                            "'" + String.valueOf(spReferTo.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(spReferType.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(spReferReason.getSelectedItemPosition() - 1) + "'," +
                            "'" + String.valueOf(spReferBy.getSelectedItemPosition() - 1) + "'," +
                            "'" + jobj + "'," +
                            "'" + TodayDate + "'," +
                            "'" + added_on + "'," +
                            "'" + login_useruid + "'," +
                            "'0'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000666", "Query: " + ans1);
                    //  Log.d("000666", "OPD Data: " + res.toString());


                    if (res.toString().equalsIgnoreCase("true")) {
                        final Snackbar snackbar = Snackbar.make(v, "Referral added successfully", Snackbar.LENGTH_SHORT);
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


                } catch (Exception e) {
                    //    pbProgress_card.setVisibility(View.GONE);
                    Log.d("000666", "Referral Err: " + e.getMessage());
                    Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
                } finally {

                }

            }
        });
    }

    private void spinner_data() {

        //////////////////////// Bill ID //////////////////////////
        try {

            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();
            // String[][] mData = ls.executeReader("SELECT bill_id,type from SERVICESPROVIDED where member_uid='" + child_uid + "'  GROUP BY bill_id ");
            String[][] mData = ls.executeReader("SELECT max(bill_id),type from SERVICESPROVIDED where member_uid='" + child_uid + "'  GROUP BY type ");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0] + "-" + mData[i][1]);
            }

            Log.d("000666", "spBill name: " + a);

            String[] bill_id = (String[]) a.toArray(new String[0]);


            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, bill_id); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spBillId.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_referralreason,
                            ctx));

            spBillId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });

        } catch (Exception ex) {
            Log.d("000666", "Exception spPerformedBy:  " + ex);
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
            Log.d("000666", "Error spReferTo:  " + e.getMessage());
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
            Log.d("000666", "Error spReferType:  " + e.getMessage());
        }

        //////////////////////Select spReferralReason  ////////////////////////////////////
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
            Log.d("000666", "Error spReferBy:  " + e.getMessage());
        }

    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }
}
