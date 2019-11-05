package com.akdndhrc.hayatpk_lhv.ChildDashboardActivities;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;


import com.akdndhrc.hayatpk_lhv.ChildDashboardActivities.ChildOPDActivities.Child_OPDRecordList_Activity;
import com.akdndhrc.hayatpk_lhv.ChildDashboardActivities.ChildSHSActivities.Child_SHSRecordList_Activity;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.DashboardActivities.HomePage_Activity;
import com.akdndhrc.hayatpk_lhv.R;

import net.sqlcipher.database.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Child_Dashboard_Activity extends AppCompatActivity implements View.OnClickListener {

    Context ctx = Child_Dashboard_Activity.this;
    TextView txt_naam, txt_age;
    LinearLayout rl_OPD,rl_SHS,rl_Profile;
    ImageView iv_navigation_drawer, iv_home, image_gender;
    String child_uid, child_name, child_age, child_gender;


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

        if (child_gender.equalsIgnoreCase("0")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                image_gender.setImageTintList(ctx.getResources().getColorStateList(R.color.pink_color));
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    image_gender.setImageTintList(ctx.getResources().getColorStateList(R.color.light_blue_color));
                }
            }
        }

        rl_OPD = findViewById(R.id.rl_OPD);
        rl_SHS = findViewById(R.id.rl_SHS);
        rl_Profile = findViewById(R.id.rl_Profile);


        iv_navigation_drawer.setOnClickListener(this);
        iv_home.setOnClickListener(this);

        rl_OPD.setOnClickListener(this);
        rl_SHS.setOnClickListener(this);
        rl_Profile.setOnClickListener(this);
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

            case R.id.rl_Profile:

                Intent intent2 = new Intent(ctx, Child_Profile_Activity.class);
                intent2.putExtra("u_id", child_uid);
                startActivity(intent2);
                break;

        }
    }

    private void calculateAge() {

        Lister ls = new Lister(ctx);
        SQLiteDatabase.loadLibs(ctx);
        ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));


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
            Log.d("000333", "Year: " + String.valueOf(dob_years));
            Log.d("000333", "Month: " + String.valueOf(dob_months));
           
            child_age = String.valueOf(dob_years) + " Year " + String.valueOf(dob_months) + " Month ";
            txt_age.setText(child_age);
            Log.d("000333","Age: " +child_age);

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

            finish();

    }
}
