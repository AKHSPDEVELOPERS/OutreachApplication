package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;


import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildOPDActivities.Child_OPDRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildReferralActivities.Child_ReferralRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildSHSActivities.Child_SHSRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring.Child_GrowthMonitorRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring.ExtraActivity;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Pharmacy.Child_PharmacyRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Vaccination.Child_VaccinationRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.BillingActivities.DashboardBilling_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.SearchActivities.Search_MemberList_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.R;


import java.text.SimpleDateFormat;
import java.util.Date;

public class Child_Dashboard_Activity extends AppCompatActivity implements View.OnClickListener {

    Context ctx = Child_Dashboard_Activity.this;
    TextView txt_naam, txt_age;
    LinearLayout rl_OPD, rl_SHS, rl_Billing, rl_GM, rl_Vaccination;
    RelativeLayout rl_Profile, rl_Referral,rl_Pharmacy;
    ImageView iv_navigation_drawer, iv_home, image_gender;
    String child_uid, child_name, child_age, child_gender, child_age_months;

    CardView card_circle_view;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_dashboard);

        child_uid = getIntent().getExtras().getString("u_id");
        child_gender = getIntent().getExtras().getString("child_gender");

        //TextView
        txt_naam = findViewById(R.id.txt_naam);
        txt_age = findViewById(R.id.txt_age);

        calculateAge();


        //ImageView
        iv_navigation_drawer = findViewById(R.id.iv_navigation_drawer);
        iv_home = findViewById(R.id.iv_home);
        iv_navigation_drawer.setVisibility(View.GONE);
        iv_home.setVisibility(View.GONE);
        image_gender = findViewById(R.id.image_gender);
        card_circle_view = findViewById(R.id.card_circle_view);


        if (child_gender.equalsIgnoreCase("0")) {
            image_gender.setImageDrawable(ctx.getResources().getDrawable(R.drawable.ic_femalepink_icon));
            image_gender.setImageTintList(ctx.getResources().getColorStateList(R.color.color_white));
            card_circle_view.setCardBackgroundColor(ctx.getResources().getColorStateList(R.color.pink_color));
        } else {
            image_gender.setImageDrawable(ctx.getResources().getDrawable(R.drawable.ic_maleblue_icon));
            image_gender.setImageTintList(ctx.getResources().getColorStateList(R.color.color_white));
            card_circle_view.setCardBackgroundColor(ctx.getResources().getColorStateList(R.color.light_blue_color));

        }

        //LinearLayout
        rl_OPD = findViewById(R.id.rl_OPD);
        rl_SHS = findViewById(R.id.rl_SHS);
        rl_Billing = findViewById(R.id.rl_Billing);
        rl_GM = findViewById(R.id.rl_GM);
        rl_Vaccination = findViewById(R.id.rl_Vaccination);

        //Relative Layout
        rl_Profile = findViewById(R.id.rl_Profile);
        rl_Referral = findViewById(R.id.rl_Referral);
        rl_Pharmacy = findViewById(R.id.rl_Pharmacy);


        iv_navigation_drawer.setOnClickListener(this);
        iv_home.setOnClickListener(this);

        rl_OPD.setOnClickListener(this);
        rl_SHS.setOnClickListener(this);
        rl_Billing.setOnClickListener(this);
        rl_Profile.setOnClickListener(this);
        rl_Referral.setOnClickListener(this);
        rl_GM.setOnClickListener(this);
        rl_Vaccination.setOnClickListener(this);
        rl_Pharmacy.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {

        switch (v.getId()) {
            case R.id.iv_navigation_drawer:
                Toast.makeText(ctx, "Click", Toast.LENGTH_SHORT).show();

                break;

            case R.id.iv_home:
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
                break;


            case R.id.rl_OPD:
                Intent intent = new Intent(ctx, Child_OPDRecordList_Activity.class);
                intent.putExtra("u_id", child_uid);
                intent.putExtra("child_name", child_name);
                intent.putExtra("child_age", child_age);
                intent.putExtra("child_gender", child_gender);
                startActivity(intent);
                break;

            case R.id.rl_SHS:
                Intent intent1 = new Intent(ctx, Child_SHSRecordList_Activity.class);
                intent1.putExtra("u_id", child_uid);
                intent1.putExtra("child_name", child_name);
                intent1.putExtra("child_age", child_age);
                intent1.putExtra("child_gender", child_gender);
                startActivity(intent1);
                break;

            case R.id.rl_Billing:
                Intent intent2 = new Intent(ctx, DashboardBilling_Activity.class);
                intent2.putExtra("u_id", child_uid);
                startActivity(intent2);
                break;

            case R.id.rl_Profile:
                Intent intent3 = new Intent(ctx, Child_Profile_Activity.class);
                intent3.putExtra("u_id", child_uid);
                startActivity(intent3);
                break;

            case R.id.rl_Referral:
                Intent intent4 = new Intent(ctx, Child_ReferralRecordList_Activity.class);
                intent4.putExtra("u_id", child_uid);
                intent4.putExtra("child_name", child_name);
                intent4.putExtra("child_age", child_age);
                intent4.putExtra("child_gender", child_gender);
                startActivity(intent4);
                break;

            case R.id.rl_GM:
                Intent intent5 = new Intent(ctx, Child_GrowthMonitorRecordList_Activity.class);
                intent5.putExtra("u_id", child_uid);
                intent5.putExtra("child_name", child_name);
                intent5.putExtra("child_age", child_age);
                intent5.putExtra("child_gender", child_gender);
                startActivity(intent5);
                break;


            case R.id.rl_Vaccination:
                Intent intent6 = new Intent(ctx, Child_VaccinationRecordList_Activity.class);
                intent6.putExtra("u_id", child_uid);
                intent6.putExtra("child_name", child_name);
                intent6.putExtra("child_age", child_age);
                intent6.putExtra("child_gender", child_gender);
                startActivity(intent6);
                break;

                case R.id.rl_Pharmacy:
                Intent intent7 = new Intent(ctx, Child_PharmacyRecordList_Activity.class);
                intent7.putExtra("u_id", child_uid);
                intent7.putExtra("child_name", child_name);
                intent7.putExtra("child_age", child_age);
                intent7.putExtra("child_gender", child_gender);
                startActivity(intent7);
                break;


        }
    }

    private void calculateAge() {

        Lister ls = new Lister(ctx);
        ls.createAndOpenDB();

        String mData[][] = ls.executeReader("Select name,dob from REGISTRATION where member_uid = '" + child_uid + "'");

        child_name = mData[0][0];
        txt_naam.setText(mData[0][0]);
        Log.d("000333", "DOB: " + mData[0][1]);

        try {
            SimpleDateFormat parse = new SimpleDateFormat("yyyy-MM-dd");
            Date d = null;
            d = parse.parse(mData[0][1]);
            Date n = new Date();
            long dob = d.getTime();
            long now = n.getTime();
            long diff = (now - dob) / 1000;
            long days = diff / 86400;
            // long days_chart = diff / 86400;
            int days_chart = 0;

            int dob_days = 0;
            int dob_weeks = 0;
            int dob_months = 0;
            int dob_months_charts = 0;
            int dob_years = 0;
            while (days > 7) {
                if ((days - 365) > 0) {
                    days -= 365;
                    dob_years++;
                    continue;
                }
                if ((days - 30) > 0) {
                    days -= 30;
                    dob_months++;

                    continue;
                }
                if ((days - 7) > 0) {
                    days -= 7;
                    dob_weeks++;
                }
            }

            dob_days = Integer.valueOf((int) days);
            //Log.d("000333", "Year: " + String.valueOf(dob_years));
            // Log.d("000333", "Month: " + String.valueOf(dob_months));

            child_age = String.valueOf(dob_years) + " Year " + String.valueOf(dob_months) + " Month ";
            txt_age.setText(child_age);
            Log.d("000333", "Age: " + child_age);
            if (dob_years > 0) {
                days_chart = dob_years * 12;
            }
            dob_months_charts = dob_months + (days_chart);
            child_age_months = String.valueOf(dob_months_charts);
             Log.d("000333", "child_age_months: " + child_age_months);

        } catch (Exception e) {
            Log.d("000333", "DOB Error: " + e.getMessage());
        }
    }

    /*@Override
    protected void onResume() {

        child_uid = getIntent().getExtras().getString("u_id");
        child_gender = getIntent().getExtras().getString("child_gender");

        calculateAge();
        Log.d("000333", "OnResume: ");
        super.onResume();
    }*/

    @Override
    public void onBackPressed() {

        super.onBackPressed();
        if (Search_MemberList_Activity.temp_variable.equalsIgnoreCase("child_dashboard")) {
            Intent intent = new Intent(ctx, Search_MemberList_Activity.class);
            startActivity(intent);
            Search_MemberList_Activity.temp_variable = "0";
        } else {
            finish();
        }

    }
}
