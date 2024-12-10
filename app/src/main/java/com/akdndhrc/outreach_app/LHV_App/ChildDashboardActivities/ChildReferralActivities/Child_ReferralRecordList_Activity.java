package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildReferralActivities;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.Adapter.Adt_ChildReferralRecordList;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;
import java.util.HashMap;

public class Child_ReferralRecordList_Activity extends AppCompatActivity {

    Context ctx = Child_ReferralRecordList_Activity.this;

    TextView txt_age, txt_naam;
    ListView lv;
    Button btn_addform;

    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    Adt_ChildReferralRecordList adt;

    ImageView iv_navigation_drawer, iv_home, image_gender;
    String child_uid, child_name, child_age, child_gender;
    String[][] mData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_referral_record_list);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_ReferralRecordList_Activity.class));

        child_uid = getIntent().getExtras().getString("u_id");
        child_name = getIntent().getExtras().getString("child_name");
        child_age = getIntent().getExtras().getString("child_age");
        child_gender = getIntent().getExtras().getString("child_gender");

        //ListView
        lv = findViewById(R.id.lv);

        //TextView
        txt_age = findViewById(R.id.txt_age);
        txt_naam = findViewById(R.id.txt_naam);

        txt_naam.setText(child_name);
        txt_age.setText(child_age);


        //ImageView
        iv_navigation_drawer = findViewById(R.id.iv_navigation_drawer);
        iv_home = findViewById(R.id.iv_home);
        iv_navigation_drawer.setVisibility(View.GONE);

        image_gender = findViewById(R.id.image_gender);

        CardView card_circle_view = findViewById(R.id.card_circle_view);

        if (child_gender.equalsIgnoreCase("0")) {
            image_gender.setImageDrawable(ctx.getResources().getDrawable(R.drawable.ic_femalepink_icon));
            image_gender.setImageTintList(ctx.getResources().getColorStateList(R.color.color_white));
            card_circle_view.setCardBackgroundColor(ctx.getResources().getColorStateList(R.color.pink_color));
        }else {
            image_gender.setImageDrawable(ctx.getResources().getDrawable(R.drawable.ic_maleblue_icon));
            image_gender.setImageTintList(ctx.getResources().getColorStateList(R.color.color_white));
            card_circle_view.setCardBackgroundColor(ctx.getResources().getColorStateList(R.color.light_blue_color));
        }

        //Button
        btn_addform = findViewById(R.id.btn_addform);


        iv_navigation_drawer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ctx, "Navigation", Toast.LENGTH_SHORT).show();
            }
        });

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });

        btn_addform.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(ctx, Child_ReferralForm_Activity.class);
                intent.putExtra("u_id", child_uid);
                startActivity(intent);
            }
        });


        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent newIntent = new Intent(ctx, Child_ReferralFormView_Activity.class);
                newIntent.putExtra("u_id", child_uid);
                newIntent.putExtra("added_on", mData[position][1]);
                startActivity(newIntent);

                Log.d("000777", "record_date" + mData[position][0]);
                Log.d("000777", "added_on" + mData[position][1]);

            }
        });

        try{
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            String[][] Data_services_count = ls.executeReader("Select count(*) from SERVICESPROVIDED where member_uid = '" + child_uid + "'");

            if (Integer.parseInt(Data_services_count[0][0]) > 0)
            {
                btn_addform.setVisibility(View.VISIBLE);
                Log.d("000777", "Count SERPROV: " + Data_services_count[0][0]);
            }
            else{
                Log.d("000777", "Count SERPROV: " + Data_services_count[0][0]);
                btn_addform.setVisibility(View.GONE);
                Toast.makeText(ctx, "Please fill OPD and SHS first.", Toast.LENGTH_SHORT).show();

            }

        }catch(Exception e){
            Log.d("000777", "OnCreate Error: " + e.getMessage());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        hashMapArrayList.clear();

        try {

            Lister ls = new Lister(Child_ReferralRecordList_Activity.this);
            ls.createAndOpenDB();

            mData = ls.executeReader("Select record_date,added_on from REFERRAL where member_uid = '" + child_uid + "' ORDER BY added_on DESC");
            Log.d("000777","Child OPD Data LEN: "+ String.valueOf(mData.length));

            HashMap<String, String> map;
            for (int i = 0; i < mData.length; i++) {
                map = new HashMap<>();
                map.put("i", ""+ String.valueOf(i + 1)+ ":");
                map.put("record_date", "" + mData[i][0]);

                hashMapArrayList.add(map);
            }

            adt = new Adt_ChildReferralRecordList(ctx, hashMapArrayList);
            adt.notifyDataSetChanged();
            lv.setAdapter(adt);

        } catch (Exception e) {
            Log.d("000777", "Error: " + e.getMessage());
        //    Toast.makeText(ctx, "No records", Toast.LENGTH_SHORT).show();

        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
