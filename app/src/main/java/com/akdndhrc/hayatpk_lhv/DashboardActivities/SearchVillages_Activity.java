package com.akdndhrc.hayatpk_lhv.DashboardActivities;

import android.content.Context;
import android.os.AsyncTask;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.Adapter.Adt_SearchVillages;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;
import com.akdndhrc.hayatpk_lhv.DefaultExceptionHandler;
import com.akdndhrc.hayatpk_lhv.R;
import com.akdndhrc.hayatpk_lhv.Utils;

import net.sqlcipher.database.SQLiteDatabase;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class SearchVillages_Activity extends AppCompatActivity {

    Context ctx = SearchVillages_Activity.this;

    Spinner spVillage;

    Adt_SearchVillages adt;
    ListView lv;
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    String[][] mData_search;


    TextView tv_record;
    LinearLayout ll_listview, ll_pbProgress;
    String temp_var = "null";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_villages);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, SearchVillages_Activity.class));


        temp_var = "0";


        //ListView
        lv = findViewById(R.id.lv);

        //Spinner
        spVillage = findViewById(R.id.spVillage);

        //TextView
        tv_record = findViewById(R.id.tv_record);

        //Linear Layout
        ll_listview = findViewById(R.id.ll_listview);
        ll_pbProgress = findViewById(R.id.ll_pbProgress);



        ///////////////////////Select Villagesssss ////////////////////////////////////
        try {

            Utils.setSpinnerAllVillage(ctx, spVillage);
            spVillage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    SearchQueryData(spVillage.getSelectedItem().toString());
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000111", "Error Village:  " + e.getMessage());
        }


        adt = new Adt_SearchVillages(ctx, hashMapArrayList);
        lv.setAdapter(adt);
        new Task().execute();

    }


    private void SearchQueryData(String query) {

        hashMapArrayList.clear();

        try {
            Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));


            mData_search = ls.executeReader("SELECT t1.name,t2.name,t1.age,t1.gender from REGISTRATION t1  " +
                    "INNER JOIN VILLAGES t2 ON t1.village_id = t2.uid " +
                    "WHERE t2.name = '" + query + "' ");

            Log.d("000321", "SearchQueryData LEN: " + String.valueOf(mData_search.length));

            temp_var = "1";

            HashMap<String, String> map;
            for (int i = 0; i < mData_search.length; i++) {
                Log.d("000321", "NAme: " + mData_search[i][0]);
                Log.d("000321", "VillageName: " + mData_search[i][1]);
                Log.d("000321", "Age: " + mData_search[i][2]);
                Log.d("000321", "Gender: " + mData_search[i][3]);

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


    private void read_all_data() {

        hashMapArrayList.clear();

        try {
            Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));


            mData_search = ls.executeReader("SELECT t1.name,t2.name,t1.age,t1.gender from REGISTRATION t1  " +
                    "INNER JOIN VILLAGES t2 ON t1.village_id = t2.uid " +
                    "ORDER BY UPPER(t1.name)");

            Log.d("000321", "ONRESUME LEN: " + String.valueOf(mData_search.length));

            temp_var = "1";

            HashMap<String, String> map;
            for (int i = 0; i < mData_search.length; i++) {
                Log.d("000321", "NAme: " + mData_search[i][0]);
                Log.d("000321", "VillageName: " + mData_search[i][1]);
                Log.d("000321", "Age: " + mData_search[i][2]);
                Log.d("000321", "Gender: " + mData_search[i][3]);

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

    class Task extends AsyncTask<String, Integer, Boolean> {
        @Override
        protected void onPreExecute() {
            Log.d("000321", "ON PREEEEE: ");
            ll_listview.setVisibility(View.GONE);
            ll_pbProgress.setVisibility(View.VISIBLE);
            super.onPreExecute();
        }

        @Override
        protected Boolean doInBackground(String... params) {
            try {
                Log.d("000321", "ON BACkGROUND: ");
               SearchQueryData(spVillage.getSelectedItem().toString());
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
                ll_listview.setVisibility(View.VISIBLE);
                tv_record.setVisibility(View.GONE);
            } else { ll_listview.setVisibility(View.VISIBLE);
                tv_record.setVisibility(View.VISIBLE);
            }

            adt.notifyDataSetChanged();
            super.onPostExecute(result);
        }

    }

}
