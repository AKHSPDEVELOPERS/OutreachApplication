package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildOPDActivities;

import static java.sql.DriverManager.println;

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


import com.akdndhrc.outreach_app.Adapter.Adt_ChildOPDRecordList;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherOPDActivities.Mother_OPDFormView_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.MotherOPDActivities.Mother_OPDServiceFormView_Activity;
import com.akdndhrc.outreach_app.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class Child_OPDRecordList_Activity extends AppCompatActivity {

    Context ctx = Child_OPDRecordList_Activity.this;

    TextView txt_age, txt_naam;
    ListView lv;
    Button btn_addform;


    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    Adt_ChildOPDRecordList adt;

    ImageView iv_navigation_drawer, iv_home, image_gender;
    String child_uid, child_name, child_age, child_gender;
    String[][] mData;
    CardView card_circle_view;
    String formCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_child_opd_record_list);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_OPDRecordList_Activity.class));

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

        card_circle_view = findViewById(R.id.card_circle_view);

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

                Intent intent = new Intent(ctx, Child_OPDService_Activity.class);
                intent.putExtra("u_id", child_uid);
                startActivity(intent);
            }
        });


        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {


                try {
                    // Extract metadata JSON and get FormCode
                    if (mData[position][2] != null) {
                        JSONObject metadataJson = new JSONObject(mData[position][2]);
                        formCode = metadataJson.optString("FormCode", "");
                    } else {
                        formCode = "No FormCode";
                    }

                    Log.d("000", "Clicked Item FormCode: " + formCode);
                   // Toast.makeText(ctx, "Form Code: " + formCode, Toast.LENGTH_SHORT).show();
                } catch (JSONException e) {
                    e.printStackTrace();
                    Log.e("000", "Invalid JSON format");
                    Toast.makeText(ctx, "Invalid metadata JSON", Toast.LENGTH_SHORT).show();
                }

                Log.d("000", "onItemClick: " + formCode);

                if (formCode == null)
                {
                    Intent newIntent = new Intent(ctx, Child_OPDFormView_Activity.class);
                    newIntent.putExtra("u_id", child_uid);
                    newIntent.putExtra("record_date", mData[position][5]);
                    newIntent.putExtra("added_on", mData[position][6]);
                    newIntent.putExtra("bill_id", mData[position][1]);
                    startActivity(newIntent);
                }
                else
                {
                    if (formCode.equalsIgnoreCase("1"))
                    {
                        Intent newIntent = new Intent(ctx, Child_OPDFormView_Activity.class);
                        newIntent.putExtra("u_id", child_uid);
                        newIntent.putExtra("record_date", mData[position][5]);
                        newIntent.putExtra("added_on", mData[position][6]);
                        newIntent.putExtra("bill_id", mData[position][1]);
                        startActivity(newIntent);
                    }
                    else if (formCode.equalsIgnoreCase("4"))
                    {
                        Intent newIntent = new Intent(ctx, Child_OPDFormView_Activity.class);
                        newIntent.putExtra("u_id", child_uid);
                        newIntent.putExtra("record_date", mData[position][5]);
                        newIntent.putExtra("added_on", mData[position][6]);
                        newIntent.putExtra("bill_id", mData[position][1]);
                        startActivity(newIntent);
                    }
                    else if (formCode.equalsIgnoreCase("5"))
                    {
                        Intent newIntent = new Intent(ctx, Child_OPDServiceFormView_Activity.class);
                        newIntent.putExtra("u_id", child_uid);
                        newIntent.putExtra("added_on", mData[position][4]);
                        newIntent.putExtra("bill_id", mData[position][0]);
                        startActivity(newIntent);
                    }
                    else{
                        Toast.makeText(ctx, "Something wrong!!", Toast.LENGTH_SHORT).show();
                    }
                }

               //Log.d("000777", "record_date" + mData[position][0]);
               // Log.d("000777", "added_on" + mData[position][1]);

            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        hashMapArrayList.clear();

        try {
            Lister ls = new Lister(Child_OPDRecordList_Activity.this);
            ls.createAndOpenDB();

            mData = ls.executeReader("SELECT t0.bill_id, t1.bill_id, t0.metadata, t0.record_date, t0.added_on, t1.record_date, t1.added_on " +
                    "FROM SERVICESPROVIDED t0 " +
                    "LEFT JOIN OPD t1 ON t0.bill_id = t1.bill_id " +
                    "LEFT JOIN DIC_SERVICERATES t3 ON t0.service_code = t3.uid  " +
                    "WHERE t0.member_uid = '" + child_uid + "' AND t3.form_code IN (1,4,5) " +
                    "GROUP BY t0.bill_id " +
                    "ORDER BY t0.added_on DESC");

            Log.d("000888", "Child OPD Data: " + mData.length);

            HashMap<String, String> map;
            for (int i = 0; i < mData.length; i++) {
               // Log.d("000888", "Child OPD Data: " + mData[i][0] + ", " + mData[i][1] + ", " + mData[i][2] + ", " + mData[i][3] + ", " + mData[i][4]);
                map = new HashMap<>();
                map.put("i", "" + (i + 1) + ":");
                map.put("record_date", "" + mData[i][0]);

                // Check if metadata (JSON) exists
                if (mData[i][2] != null) {
                    try {
                        // Parse the JSON string from the metadata column
                        JSONObject metadataJson = new JSONObject(mData[i][2]);

                        if(metadataJson.has("FormCode")){
                            //Log.d("000888", "Form Code: " + metadataJson.optString("FormCode", ""));
                            formCode = metadataJson.optString("FormCode", "");
                            Log.d("000888", "Form Code: " + formCode);

                            // Map the formCode based on its value
                            if (formCode.equalsIgnoreCase("1")) {
                                map.put("form_code", "(LHV OPD)");
                            } else if (formCode.equalsIgnoreCase("4")) {
                                map.put("form_code", "(CBE OPD)");
                            } else if (formCode.equalsIgnoreCase("5")) {
                                map.put("form_code", "(Investigate)");
                            } else {
                                map.put("form_code", "");
                            }
                        }
                        else{
                            formCode = null;
                           Log.e("000", "No form code found in JSON");
                         //   Toast.makeText(ctx, "No form code found !!! ", Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        map.put("form_code", "(Invalid JSON)");
                        formCode = null;// Handle invalid JSON
                    }
                }
                else {
                    map.put("form_code", "");
                    formCode = null;
                }

                hashMapArrayList.add(map);
            }

            adt = new Adt_ChildOPDRecordList(ctx, hashMapArrayList);
            adt.notifyDataSetChanged();
            lv.setAdapter(adt);

        } catch (Exception e) {
            Log.d("000888", "Error: " + e.getMessage());
            //Toast.makeText(ctx, "No records", Toast.LENGTH_SHORT).show();
        }

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
    
}
