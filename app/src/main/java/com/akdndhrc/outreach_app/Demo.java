package com.akdndhrc.outreach_app;

import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.Adapter.Adt_CustomList;
import com.akdndhrc.outreach_app.CustomClass.Custom;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;

import java.util.ArrayList;
import java.util.HashMap;


public class Demo extends AppCompatActivity {
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    Adt_CustomList adt;
    ListView myList;
    Button btn;
    private ArrayList<Custom> modelArrayList;
    private  String[] animallist = new String[]{"Lion", "Tiger", "Leopard", "Cat"};

   // ArrayList<Custom> list;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demo);

     //   myList = (ListView) findViewById(R.id.listView);
        btn = (Button) findViewById(R.id.btn);
       // myList.setAdapter(new Adt_CustomList(this,sampleData()));




        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogOpen();
            }
        });


//        myList.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1, listview_array));
//        ListHelper.getListViewSize(myList);

/*        myList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
              //  ArrayList<Custom> actorList = ((Adt_CustomList)myList.getAdapter()).getSelectActorList();
               // Toast.makeText(Demo.this,""+actorList.size(), Toast.LENGTH_LONG).show();


               /* try {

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
                }*/
    /*        }
        });*/

    }

    private void DialogOpen() {

        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.dialog_morbidity, null);

        final AlertDialog alertD = new AlertDialog.Builder(this).create();
        alertD.setView(view);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();

        myList = (ListView) view.findViewById(R.id.lv);



        modelArrayList = new ArrayList<>();
        TextView tvDone = (TextView) view.findViewById(R.id.tvDone);
        TextView tvCancel = (TextView) view.findViewById(R.id.tvCancel);



        myList = (ListView) findViewById(R.id.listView);



        //modelArrayList = getModel(false);


        for(int i = 0; i < 4; i++){

            Custom model = new Custom();
            model.setSelected(true);
            model.setName(String.valueOf(i));
            modelArrayList.add(model);
        }

        adt = new Adt_CustomList(Demo.this, modelArrayList);
        myList.setAdapter(adt);


        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertD.dismiss();
            }
        });
    }

   private ArrayList<Custom> getModel(boolean isSelect){
       // ArrayList<Custom> list = new ArrayList<>();
        for(int i = 0; i < 4; i++){

            Custom model = new Custom();
            model.setSelected(isSelect);
            model.setName(animallist[i]);
            modelArrayList.add(model);
        }

        return modelArrayList;
    }

   /* public ArrayList<Custom> sampleData(){
        ArrayList<Custom> dataList = new ArrayList<>();
        for(int i=0;i<30;i++){
            Custom servic = new Custom();
            servic.setName("Test"+i);
            dataList.add(servic);
        }

        return dataList;
    }*/



    protected void onResume() {
        super.onResume();

       /* modelArrayList.clear();

        for (int i = 0; i < 30; i++) {

            modelArrayList.add(new Custom("title" + i,false));
        }*/






       /* hashMapArrayList.clear();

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

        }*/
    }



    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
}

}
