package com.akdndhrc.outreach_app.LHV_App;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.Adapter.Adt_SearchVillages;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Child_Dashboard_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Mother_Dashboard_Activity;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.oshi.libsearchtoolbar.SearchAnimationToolbar;


import java.util.ArrayList;
import java.util.HashMap;

public class SearchArea_Activity extends AppCompatActivity implements SearchAnimationToolbar.OnSearchQueryChangedListener  {

    Context ctx = SearchArea_Activity.this;

    Spinner spArea;

    Adt_SearchVillages adt;
    ListView lv;
    ImageView iv_home;
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    String[][] mData_search;


    TextView tv_record;
    LinearLayout ll_listview, ll_pbProgress,ll_radioGroup;
    String temp_var = "null";
    
    RadioButton rb_searchByName,rb_searchByArea;
    SearchAnimationToolbar search_toolbar;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_area);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, SearchArea_Activity.class));


        temp_var = "0";


        //ListView
        lv = findViewById(R.id.lv);

        //Spinner
        spArea = findViewById(R.id.spArea);

        //TextView
        tv_record = findViewById(R.id.tv_record);
        
        //Radio Button
        rb_searchByName = findViewById(R.id.rb_searchByName);
        rb_searchByArea = findViewById(R.id.rb_searchByArea);

        rb_searchByName.setVisibility(View.GONE);
        rb_searchByArea.setVisibility(View.GONE);

        //Linear Layout
        ll_listview = findViewById(R.id.ll_listview);
        ll_pbProgress = findViewById(R.id.ll_pbProgress);
        ll_radioGroup = findViewById(R.id.ll_radioGroup);

        //Search Toolbar
        search_toolbar = findViewById(R.id.search_toolbar);
        search_toolbar.setSupportActionBar((AppCompatActivity) ctx);
        search_toolbar.setOnSearchQueryChangedListener(this);

        ((AppCompatActivity) ctx).getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back_black_24dp);
        ((AppCompatActivity) ctx).getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        ((AppCompatActivity) ctx).getSupportActionBar().setDisplayShowTitleEnabled(false);

        search_toolbar.expandAndSearch("");


        spinner_data();


        ////// radio button

        rb_searchByName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rb_searchByName.setChecked(true);
                rb_searchByArea.setChecked(false);
                search_toolbar.setVisibility(View.VISIBLE);
                search_toolbar.expandAndSearch("");
                ll_listview.setVisibility(View.VISIBLE);
            }
        });


        rb_searchByArea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rb_searchByArea.setChecked(true);
                rb_searchByName.setChecked(false);
                search_toolbar.setVisibility(View.VISIBLE);
                ll_listview.setVisibility(View.VISIBLE);


            }
        });


        adt = new Adt_SearchVillages(ctx, hashMapArrayList);
        lv.setAdapter(adt);
        new Task().execute();

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                if (Integer.parseInt(mData_search[position][2]) < 15) {
                    Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                    intent.putExtra("u_id", mData_search[position][4]);
                    intent.putExtra("child_gender", mData_search[position][3]);
                    startActivity(intent);
                } else {
                    Intent intent = new Intent(ctx, Mother_Dashboard_Activity.class);
                    intent.putExtra("mother_name", mData_search[position][0]);
                    intent.putExtra("u_id", mData_search[position][4]);
                    intent.putExtra("mother_gender", mData_search[position][3]);
                    startActivity(intent);

                  /*  if (mData_search[position][3].equalsIgnoreCase("0")) {
                        Intent intent = new Intent(ctx, Mother_Dashboard_Activity.class);
                        intent.putExtra("mother_name", mData_search[position][0]);
                        intent.putExtra("u_id", mData_search[position][4]);
                        intent.putExtra("mother_gender", mData_search[position][3]);
                        startActivity(intent);
                    } else if (mData_search[position][3].equalsIgnoreCase("1")) {
                        Intent intent = new Intent(ctx, MaleProfile_Activity.class);
                        intent.putExtra("u_id", mData_search[position][4]);
                        startActivity(intent);
                    } else {
                        Toast.makeText(ctx, "Something wrong !!!", Toast.LENGTH_SHORT).show();
                    }*/

                }
            }
        });


    }

    private void spinner_data() {

        ///////////////////////Select Villagesssss ////////////////////////////////////
        try {

            Utils.setSpinnerAllArea(ctx, spArea);
            spArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    if (spArea.getSelectedItemPosition() == 0)
                    {
                        Log.d("000321", "spArea IF !!!!!!!!");
                    }
                    else{
                        // Toast.makeText(ctx, "1", Toast.LENGTH_SHORT).show();
                        SearchQueryData(spArea.getSelectedItem().toString());
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000321", "Error Village:  " + e.getMessage());
        }

    }


    private void SearchQueryData(String query) {

        hashMapArrayList.clear();



        try {
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            if(query.equalsIgnoreCase("All"))
            {
                mData_search = ls.executeReader("SELECT t1.name,t2.name,t1.age,t1.gender,t1.member_uid from REGISTRATION t1  " +
                        "INNER JOIN LOC_AREA t2 ON t1.area_id = t2.uid " +
                        "ORDER BY UPPER(t2.name)");

            }else{
                mData_search = ls.executeReader("SELECT t1.name,t2.name,t1.age,t1.gender,t1.member_uid from REGISTRATION t1  " +
                        "INNER JOIN LOC_AREA t2 ON t1.area_id = t2.uid " +
                        "WHERE t1.name LIKE  '%" + query.toString() + "%'  OR t1.phone_number LIKE  '%" + query.toString() + "%' OR t2.name = '" + query + "' ORDER BY UPPER(t1.name)");
            }



            Log.d("000321", "SearchQueryData LEN: " + String.valueOf(mData_search.length));


            if (mData_search != null) {

                tv_record.setVisibility(View.GONE);

            HashMap<String, String> map;
            for (int i = 0; i < mData_search.length; i++) {
                /*Log.d("000321", "NAme: " + mData_search[i][0]);
                Log.d("000321", "VillageName: " + mData_search[i][1]);
                Log.d("000321", "Age: " + mData_search[i][2]);
                Log.d("000321", "Gender: " + mData_search[i][3]);*/

                map = new HashMap<>();
                map.put("full_name", "" + mData_search[i][0]);
                map.put("village_name", "" + mData_search[i][1]);
                map.put("age", "" + mData_search[i][2]);

                if (mData_search[i][3].equalsIgnoreCase("0")) {
                    map.put("gender", "" + "Female");
                } else if (mData_search[i][3].equalsIgnoreCase("1")) {
                    map.put("gender", "" + "Male");
                } else {
                    map.put("gender", "" + "unknown");
                }

                hashMapArrayList.add(map);
                adt.notifyDataSetChanged();
            }

            } else {
                adt.notifyDataSetChanged();
            }
        } catch (Exception e) {
            adt.notifyDataSetChanged();
            tv_record.setText("No record found ");
            tv_record.setVisibility(View.VISIBLE);
            Log.d("000321", "Error: " + e.getMessage());

        }
    }


    private void read_all_data() {

        hashMapArrayList.clear();

        try {
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            mData_search = ls.executeReader("SELECT t1.name,t2.name,t1.age,t1.gender,t1.member_uid from REGISTRATION t1  " +
                    "INNER JOIN LOC_AREA t2 ON t1.area_id = t2.uid " +
                    "ORDER BY UPPER(t2.name)");

            Log.d("000321", "ONRESUME LEN: " + String.valueOf(mData_search.length));

            temp_var = "1";

            HashMap<String, String> map;
            for (int i = 0; i < mData_search.length; i++) {
               /* Log.d("000321", "NAme: " + mData_search[i][0]);
                Log.d("000321", "VillageName: " + mData_search[i][1]);
                Log.d("000321", "Age: " + mData_search[i][2]);
                Log.d("000321", "Gender: " + mData_search[i][3]);*/

                map = new HashMap<>();
                map.put("full_name", "" + mData_search[i][0]);
                map.put("village_name", "" + mData_search[i][1]);
                map.put("age", "" + mData_search[i][2]);

                if (mData_search[i][3].equalsIgnoreCase("0")) {
                    map.put("gender", "" + "Female");
                } else if (mData_search[i][3].equalsIgnoreCase("1")) {
                    map.put("gender", "" + "Male");
                } else {
                    map.put("gender", "" + "unknown");
                }

                hashMapArrayList.add(map);
            }


        } catch (Exception e) {
            Log.d("000321", "Error: " + e.getMessage());

        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_search, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int itemId = item.getItemId();

        if (itemId == R.id.action_search) {

            search_toolbar.onSearchIconClick();
            return true;
        } else if (itemId == android.R.id.home) {
            onBackPressed();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onSearchCollapsed() {

    }

    @Override
    public void onSearchQueryChanged(String query) {
        SearchQueryData(query);
    }

    @Override
    public void onSearchExpanded() {

    }

    @Override
    public void onSearchSubmitted(String query) {

    }

    class Task extends AsyncTask<String, Integer, Boolean> {
        @Override
        protected void onPreExecute() {
            Log.d("000321", "ON PREEEEE: ");
       //     ll_listview.setVisibility(View.GONE);
           lv.setVisibility(View.GONE);
            ll_pbProgress.setVisibility(View.VISIBLE);
            super.onPreExecute();
        }

        @Override
        protected Boolean doInBackground(String... params) {
            try {
                Log.d("000321", "ON BACkGROUND: ");
           read_all_data();
                Thread.sleep(1500);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            Log.d("000321", "ON EXECUTE: ");
            ll_pbProgress.setVisibility(View.GONE);

            if (temp_var.equalsIgnoreCase("1")) {
              // ll_listview.setVisibility(View.VISIBLE);
                lv.setVisibility(View.VISIBLE);
                tv_record.setVisibility(View.GONE);
            } else {
                tv_record.setVisibility(View.VISIBLE);
            }

            adt.notifyDataSetChanged();
            super.onPostExecute(result);
        }

    }

}
