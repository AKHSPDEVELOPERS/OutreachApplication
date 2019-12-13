package com.akdndhrc.outreach_app;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import com.akdndhrc.outreach_app.Adapter.Adt_CustomList;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;

import java.util.ArrayList;
import java.util.HashMap;


public class Demo extends AppCompatActivity {
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    Adt_CustomList adt;
    ListView myList;
    ArrayList<String> arrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demo);

        myList = (ListView) findViewById(R.id.listView);
//        myList.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1, listview_array));
//        ListHelper.getListViewSize(myList);

        myList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                arrayList.add(hashMapArrayList.get(position).get("name"));

                try {

                    if (arrayList.toString().contains(hashMapArrayList.get(position).get("name"))) {
                        arrayList.remove(hashMapArrayList.get(position).get("name"));     //remove deselected item from the list of selected items
                        Log.d("000999", "ArrayList: " + arrayList.toString());
                        Log.d("000999", "IF Array Size: " + arrayList.size());

                    } else {

                        arrayList.add(hashMapArrayList.get(position).get("name")); //add selected item to the list of selected items

                        Log.d("000999", "ArrayList: " + arrayList.toString());
                        Log.d("000999", "ELSE Array Size: " + arrayList.size());
                    }

                } catch (Exception e) {
                    Log.d("000999", "Exception :  " + e.getMessage());
                }
            }
        });

    }

    protected void onResume() {
        super.onResume();

        hashMapArrayList.clear();

        try {

            Lister ls = new Lister(Demo.this);
            ls.createAndOpenDB();

            String[][] mData = ls.executeReader("Select name from DIC_DISEASES ");

            HashMap<String, String> map;
            for (int i = 0; i < mData.length; i++) {
                map = new HashMap<>();
                map.put("name", "" + mData[i][0]);

                hashMapArrayList.add(map);
            }

            adt = new Adt_CustomList(Demo.this, hashMapArrayList);
            adt.notifyDataSetChanged();
            myList.setAdapter(adt);

        } catch (Exception e) {
            Log.d("000999", "Error: " + e.getMessage());

        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
}

}
