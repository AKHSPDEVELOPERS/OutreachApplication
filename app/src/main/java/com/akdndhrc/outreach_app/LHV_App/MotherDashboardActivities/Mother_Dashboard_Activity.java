package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities;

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

import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring.Child_GrowthMonitorRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.BillingActivities.DashboardBilling_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.SearchActivities.Search_MemberList_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.GrowthMonitoring.Mother_GrowthMonitorRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherAHSActivities.Mother_AHSRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherOPDActivities.Mother_OPDRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherReferralActivities.Mother_ReferralRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Pharmacy.Mother_PharmacyRecordList_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Vaccination.Mother_VaccinationRecordList_Activity;
import com.akdndhrc.outreach_app.R;



import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Mother_Dashboard_Activity extends AppCompatActivity implements View.OnClickListener {

    Context ctx = Mother_Dashboard_Activity.this;

    LinearLayout rl_OPD,rl_AHS,rl_Billing,rl_GM,rl_Vaccination;
    RelativeLayout rl_Referral,rl_Profile,rl_Pharmacy;
    TextView txt_mother_age, txt_mother_naam;
    ImageView iv_navigation_drawer, iv_home,image_gender;
    String mother_uid, mother_name ,mother_age,mother_gender;

    CardView card_circle_view;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_dashboard);

        mother_uid = getIntent().getExtras().getString("u_id");
        mother_gender = getIntent().getExtras().getString("mother_gender");


        //TextView
        txt_mother_age = findViewById(R.id.txt_age);
        txt_mother_naam = findViewById(R.id.txt_naam);


        //ImageView
        iv_navigation_drawer = findViewById(R.id.iv_navigation_drawer);
        iv_home = findViewById(R.id.iv_home);
        iv_navigation_drawer.setVisibility(View.GONE);
        iv_home.setVisibility(View.GONE);
        image_gender = findViewById(R.id.image_gender);
        card_circle_view = findViewById(R.id.card_circle_view);

        if (mother_gender.equalsIgnoreCase("0")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                image_gender.setImageDrawable(ctx.getResources().getDrawable(R.drawable.ic_woman_icon));
                image_gender.setImageTintList(ctx.getResources().getColorStateList(R.color.color_white));
                card_circle_view.setCardBackgroundColor(ctx.getResources().getColorStateList(R.color.pink_color));
            }
        }
        else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                image_gender.setImageDrawable(ctx.getResources().getDrawable(R.drawable.ic_man_icon));
                image_gender.setImageTintList(ctx.getResources().getColorStateList(R.color.color_white));
                card_circle_view.setCardBackgroundColor(ctx.getResources().getColorStateList(R.color.light_blue_color));
            }
        }

        calculateAge();


        rl_OPD = findViewById(R.id.rl_OPD);
        rl_AHS = findViewById(R.id.rl_AHS);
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
        rl_AHS.setOnClickListener(this);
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
                Intent intent = new Intent(ctx, Mother_OPDRecordList_Activity.class);
                intent.putExtra("u_id", mother_uid);
                intent.putExtra("mother_name", mother_name);
                intent.putExtra("mother_age", mother_age);
                intent.putExtra("mother_gender", mother_gender);


                startActivity(intent);
                break;

            case R.id.rl_AHS:
                Intent intent1 = new Intent(ctx, Mother_AHSRecordList_Activity.class);
                intent1.putExtra("u_id", mother_uid);
                intent1.putExtra("mother_name", mother_name);
                intent1.putExtra("mother_age", mother_age);
                intent1.putExtra("mother_gender", mother_gender);
                ;
                startActivity(intent1);
                break;

            case R.id.rl_Billing:
                Intent intent2 = new Intent(ctx, DashboardBilling_Activity.class);
                intent2.putExtra("u_id", mother_uid);
                startActivity(intent2);
                break;


            case R.id.rl_Profile:

                Intent intent3= new Intent(ctx, Mother_Profile_Activity.class);
                intent3.putExtra("u_id", mother_uid);
                startActivity(intent3);
                break;

            case R.id.rl_Referral:
                Intent intent4 = new Intent(ctx, Mother_ReferralRecordList_Activity.class);
                intent4.putExtra("u_id", mother_uid);
                intent4.putExtra("mother_name", mother_name);
                intent4.putExtra("mother_age", mother_age);
                intent4.putExtra("mother_gender", mother_gender);
                startActivity(intent4);
                break;

            case R.id.rl_GM:
                Intent intent5 = new Intent(ctx, Mother_GrowthMonitorRecordList_Activity.class);
                intent5.putExtra("u_id", mother_uid);
                intent5.putExtra("mother_name", mother_name);
                intent5.putExtra("mother_age", mother_age);
                intent5.putExtra("mother_gender", mother_gender);
                startActivity(intent5);
                break;

            case R.id.rl_Vaccination:
                Intent intent6 = new Intent(ctx, Mother_VaccinationRecordList_Activity.class);
                intent6.putExtra("u_id", mother_uid);
                intent6.putExtra("mother_name", mother_name);
                intent6.putExtra("mother_age", mother_age);
                intent6.putExtra("mother_gender", mother_gender);
                startActivity(intent6);
                break;

            case R.id.rl_Pharmacy:
                Intent intent7 = new Intent(ctx, Mother_PharmacyRecordList_Activity.class);
                intent7.putExtra("u_id", mother_uid);
                intent7.putExtra("mother_name", mother_name);
                intent7.putExtra("mother_age", mother_age);
                intent7.putExtra("mother_gender", mother_gender);
                startActivity(intent7);
                break;
        }
    }

    private void calculateAge() {

        Lister ls = new Lister(ctx);
        ls.createAndOpenDB();

        String mData[][] = ls.executeReader("Select name,dob from REGISTRATION where member_uid = '" + mother_uid + "'");

        mother_name=mData[0][0];
        txt_mother_naam.setText(mData[0][0]);

        Log.d("000444","DOB: " +mData[0][1]);

        SimpleDateFormat parse = new SimpleDateFormat("yyyy-MM-dd");
        Date d = null;
        try {
            d = parse.parse(mData[0][1]);
            Date n = new Date();
            long dob = d.getTime();
            long now = n.getTime();
            long diff = (now - dob) / 1000;
            long days = diff / 86400;
            int dob_days = 0;
            int dob_weeks = 0;
            int dob_months = 0;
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

            Log.d("000444","Year: " +String.valueOf(dob_years));
            Log.d("000444","Month: " +String.valueOf(dob_months));

            mother_age = String.valueOf(dob_years) + " Year " + String.valueOf(dob_months) + " Month ";
            txt_mother_age.setText(mother_age);
            Log.d("000444","Age: " +mother_age);
            
        } catch (ParseException e) {
            Log.d("000444","DOB Error: " +e.getMessage());
        }

    }

    @Override
    protected void onResume() {
        mother_uid = getIntent().getExtras().getString("u_id");
        calculateAge();
        Log.d("000444", "OnResumee" );

        super.onResume();
    }

    @Override
    public void onBackPressed() {
        if (Search_MemberList_Activity.temp_variable.equalsIgnoreCase("mother_dashboard")) {
            Intent intent = new Intent(ctx, Search_MemberList_Activity.class);
            startActivity(intent);
            Search_MemberList_Activity.temp_variable = "0";
        } else {
            finish();
        }

    }
}
