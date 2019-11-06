package com.akdndhrc.hayatpk_lhv.DashboardActivities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.Adapter.Adt_ExpandableList;
import com.akdndhrc.hayatpk_lhv.ChildDashboardActivities.Child_Dashboard_Activity;
import com.akdndhrc.hayatpk_lhv.DashboardActivities.RegisterActivities.Register_Activity;
import com.akdndhrc.hayatpk_lhv.DashboardActivities.VideoActivities.VideoList_Activity;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.DefaultExceptionHandler;
import com.akdndhrc.hayatpk_lhv.MotherDashboardActivities.Mother_Dashboard_Activity;
import com.akdndhrc.hayatpk_lhv.R;

import net.sqlcipher.database.SQLiteDatabase;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import static com.akdndhrc.hayatpk_lhv.DashboardActivities.RegisterActivities.Register_Activity.var_registerform;


public class HomePage_Activity extends Activity {

    Context ctx = HomePage_Activity.this;


    RelativeLayout rl_register, rl_search, rl_videos;
    ImageView iv_navigation_drawer, iv_searchvillage;
    ExpandableListView expListView;
    TextView date_dashboard;
    String login_useruid;

    List<String> listDataHeader;
    HashMap<String, List<String>> listDataChild;
    String[][] mDatafemale, mDatachild;

    Adt_ExpandableList explistAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_home_page);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, HomePage_Activity.class));


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String usernaame = prefelse.getString("username", null); // getting String
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            Log.d("000222", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000222", "Shared Err:" + e.getMessage());
        }


        // ExpandableListview
        expListView = (ExpandableListView) findViewById(R.id.exp_list);

        //ImageView
        iv_navigation_drawer = findViewById(R.id.iv_navigation_drawer);
        iv_searchvillage = findViewById(R.id.iv_searchvillage);

        //RelativeLayout
        rl_register = findViewById(R.id.rl_register);
        rl_search = findViewById(R.id.rl_search);
        rl_videos = findViewById(R.id.rl_videos);


        //Current Date
        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        Calendar c = Calendar.getInstance();
        //TodayDate = dates.format(c.getTime());
        date_dashboard = findViewById(R.id.iv_date);
        Date date = new Date();
        date_dashboard.setText(DateFormat.getDateInstance(DateFormat.FULL).format(date));


        rl_register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(ctx, Register_Activity.class);
                startActivity(intent);
            }
        });

        rl_search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ctx, "Search", Toast.LENGTH_SHORT).show();
            }
        });

        rl_videos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ctx, VideoList_Activity.class);
                startActivity(intent);
            }
        });

        iv_searchvillage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ctx, SearchVillages_Activity.class);
                startActivity(intent);
            }
        });

        prepareListData();

        expListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v,
                                        int groupPosition, int childPosition, long id) {

                try {
                    if (groupPosition == 0) {
                        Intent intent = new Intent(ctx, Mother_Dashboard_Activity.class);
                        intent.putExtra("u_id", mDatafemale[childPosition][1]);
                        startActivity(intent);
                    } else if (groupPosition == 1) {
                            Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                            intent.putExtra("u_id", mDatachild[childPosition][1]);
                            intent.putExtra("child_gender", mDatachild[childPosition][9]);
                            startActivity(intent);
                    }  else {
                        Toast.makeText(ctx, "Position:  " + childPosition, Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(ctx, "Something wrong!!", Toast.LENGTH_SHORT).show();
                }
                return false;
            }
        });

        explistAdapter = new Adt_ExpandableList(this, listDataHeader, listDataChild);
        expListView.setAdapter(explistAdapter);

    }

    private void prepareListData() {
        listDataHeader = new ArrayList<String>();
        listDataChild = new HashMap<String, List<String>>();

        List<String> mother = new ArrayList<String>();
        List<String> child = new ArrayList<String>();


        try {
            // Adding child data
            Lister ls = new Lister(HomePage_Activity.this);
            SQLiteDatabase.loadLibs(HomePage_Activity.this);
            ls.createAndOpenDB(getApplicationContext().getResources().getString(R.string.database_password));


            //Women age from Fourteen to 48
            String[][] mData_count_mother = ls.executeReader("Select count(*) from REGISTRATION where gender = '0' AND age >= 15 and age <=49");
            listDataHeader.add("Women Between 15 To 49 Age" + "@" + mData_count_mother[0][0]);
            Log.d("000654", "MotherCount: " + mData_count_mother[0][0]);
            mDatafemale = ls.executeReader("Select *from REGISTRATION where gender = '0' AND age >= 15 and age <=49 ORDER BY added_on DESC ");

            if (mDatafemale != null) {
                for (int i = 0; i < mDatafemale.length; i++) {

                    Log.d("000654", "ID: " + mDatafemale[i][0]);
                    Log.d("000654", "Member_uid: " + mDatafemale[i][1]);
                    Log.d("000654", "MrNo: " + mDatafemale[i][3]);
                    Log.d("000654", "Name: " + mDatafemale[i][4]);
                    Log.d("000654", "Age: " + mDatafemale[i][8]);
                    Log.d("000654", "Gender: " + mDatafemale[i][9]);

                    mother.add(mDatafemale[i][1] + "@" + mDatafemale[i][4] + "@" + mDatafemale[i][9] + "@" + mDatafemale[i][8]);

                }
            }


            //Children under age two
            String[][] mData_count_child = ls.executeReader("Select count(*) from REGISTRATION where age <= 12");
            Log.d("000654", "ChildCount: " + mData_count_child[0][0]);
            listDataHeader.add("Children Under 12 Years" + "@" + mData_count_child[0][0]);
            mDatachild = ls.executeReader("Select *from REGISTRATION where age <= 12 ORDER BY added_on DESC ");

            if (mDatachild != null) {

                for (int i = 0; i < mDatachild.length; i++) {
                    Log.d("000654", "ID: " + mDatachild[i][0]);
                    Log.d("000654", "Member_uid: " + mDatachild[i][1]);
                    Log.d("000654", "MrNo: " + mDatachild[i][3]);
                    Log.d("000654", "Name: " + mDatachild[i][4]);
                    Log.d("000654", "Age: " + mDatachild[i][8]);
                    Log.d("000654", "Gender: " + mDatachild[i][9]);

                    child.add(mDatachild[i][1] + "@" + mDatachild[i][4] + "@" + mDatachild[i][9] + "@" + mDatachild[i][8]);
                }

            }


            listDataChild.put(listDataHeader.get(0), mother); // Header, Child data
            listDataChild.put(listDataHeader.get(1), child);

            expListView.setClickable(true);

        } catch (Exception e) {
            Log.d("000654", "Error: " + e.getMessage());
        }
    }


    @Override
    protected void onRestart() {
        super.onRestart();
        if (var_registerform.equalsIgnoreCase("1")) {
            Log.d("000654", "RESTART IF RegisterForm !!!!!!!!!!!!!!: ");
            finish();
            startActivity(getIntent());
            var_registerform = "0";
        }
        else {
            Log.d("000654", "RESTART ELSEEEEE: ");
        }

    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            //preventing default implementation previous to android.os.Build.VERSION_CODES.ECLAIR
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onBackPressed() {
        //  super.onBackPressed();
    }
}