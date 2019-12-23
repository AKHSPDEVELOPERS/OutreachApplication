package com.akdndhrc.outreach_app;

import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import com.akdndhrc.outreach_app.Adapter.Adt_WhatProblem;
import com.akdndhrc.outreach_app.Adapter.ex_adp;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class    MainActivity extends AppCompatActivity {
    private ExpandableListView listView;
    private ex_adp listAdapter;

    //We need a list to create headers/titles of each group and a HashMap to handle item list of each group which is basically a pointer of items to the header of that class.
    private List<String> listdataheader;
    private HashMap<String, List<String>> listHashMap;

    ArrayAdapter<String> adapter;
    ArrayList<String> arrayList_PreviewItems;
    ArrayList<String> arrayList_ListItems;
    ArrayList<String> arrayList_SpWhatProblem;
    Spinner sp_ProblemIdentified, spPerformedBy, spWhatProblem, spStunted;
    String problem, whatProblem;

    EditText et_CholesterolLevel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.explv);
        initData();
        listAdapter = new ex_adp(this, listdataheader, listHashMap);
        listView.setAdapter(listAdapter);

        et_CholesterolLevel = findViewById(R.id.et_CholesterolLevel);
        et_CholesterolLevel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogWhatProblem();
            }
        });


    }

    private void initData() {

        try{
        listdataheader = new ArrayList<>();
        listHashMap = new HashMap<>();


        for (int i = 0; i < arrayList_SpWhatProblem.size(); i++) {

            Log.d("000999", "SIZE: " + arrayList_SpWhatProblem.size());
            Log.d("000999", "VALUE: " + arrayList_SpWhatProblem.get(i));

            listdataheader.add(arrayList_SpWhatProblem.get(i));

        }
        List<String> android = new ArrayList<>();


            for (int i = 0; i < listdataheader.size(); i++) {
             Lister ls =new Lister(MainActivity.this);
             ls.createAndOpenDB();

                String[][] mDataa = ls.executeReader("SELECT detail_name from DIC_ASSESSMENT where detail_name = '"+arrayList_PreviewItems.get(i)+"'");

                for (int a = 0; a < mDataa.length; a++) {
                    Log.d("000999", a + " name " + mDataa[a][0]);
                    android.add(mDataa[a][0]);

                }

                listHashMap.put(listdataheader.get(i), android);
                // childList.add(mArrayListChild);
                Log.d("000999", "mArrayListChild: " + android.size());
            }


       /* for (int j= 0; j< arrayList_PreviewItems.size(); j++) {

            Log.d("000999", "SIZE !!!!: " + arrayList_PreviewItems.size());
            Log.d("000999", "VALUE !: " + arrayList_PreviewItems.get(j));

            android.add(arrayList_PreviewItems.get(j));

            listHashMap.put(listdataheader.get(i), android);
        }*/



            listAdapter = new ex_adp(this, listdataheader, listHashMap);
            listAdapter.notifyDataSetChanged();
            listView.setAdapter(listAdapter);



 /*       listHashMap.put(listdataheader.get(1), android);
        listHashMap.put(listdataheader.get(2), android1);
        listHashMap.put(listdataheader.get(3), ed1);*/

    }catch (Exception w)
        {
            Log.d("000999", "ERRRR !: " + w.getMessage());
        }
    }


    private void DialogWhatProblem() {


        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View view = layoutInflater.inflate(R.layout.dialog_what_problem, null);

        final AlertDialog alertD = new AlertDialog.Builder(this).create();
        alertD.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        alertD.setView(view);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();


        arrayList_PreviewItems = new ArrayList<>();
        arrayList_ListItems = new ArrayList<>();
        arrayList_SpWhatProblem = new ArrayList<>();

        arrayList_PreviewItems.clear();
        arrayList_ListItems.clear();
        arrayList_SpWhatProblem.clear();

        //Spinner
        spWhatProblem = (Spinner) view.findViewById(R.id.spWhatProblem);

        //Listview
        final ListView lv = (ListView) view.findViewById(R.id.lv);
        lv.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        lv.setItemsCanFocus(false);
        //TextVIew
        TextView tvDone = (TextView) view.findViewById(R.id.tvDone);
        TextView tvCancel = (TextView) view.findViewById(R.id.tvCancel);
        TextView tvRecord = (TextView) view.findViewById(R.id.tvRecord);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_multiple_choice, arrayList_ListItems);
        lv.setAdapter(adapter);


        //////////////////// Spinner WhatProblem /////////////////////////
        Utils.setSpinnerWhatProblem(getApplicationContext(), spWhatProblem);

        spWhatProblem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {

                    arrayList_ListItems.clear();

                    lv.setAdapter(adapter);

                    Lister ls = new Lister(MainActivity.this);
                    ls.createAndOpenDB();
                    String selProb = String.valueOf(spWhatProblem.getSelectedItem());
                    String[][] mData_problems = ls.executeReader("SELECT detail_name FROM DIC_ASSESSMENT WHERE assessment_name =  '" + selProb + "'");
                    for (int i = 0; i < mData_problems.length; i++) {
                        arrayList_ListItems.add(mData_problems[i][0]);

                        Log.d("000222", "11111 " + mData_problems[i][0]);
                    }

                    Log.d("000222", "11111");

                } catch (Exception ex) {
                    Log.d("000222", "Exception spWhatProblem:  " + ex.getMessage());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        Log.d("000696", "Array Size 111: " + arrayList_PreviewItems.size());

        try {
            SparseBooleanArray checked = lv.getCheckedItemPositions();
            for (int i = 0; i < lv.getAdapter().getCount(); i++) {
                if (checked.get(i)) {
                    lv.setItemChecked(i, true);
                }
            }
        } catch (Exception e) {
            Log.d("000222", "ExceptionSSSSSSSSSS:  " + e.getMessage());
        }

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {


                // selected item
                String selectedItem = ((TextView) view).getText().toString().split("@")[0];
                Log.d("000696", "Selected: " + selectedItem);

                try {
                    // if (arrayList_PreviewServices.contains(selectedItem)) {
                    if (arrayList_PreviewItems.toString().contains(selectedItem)) {
                        arrayList_PreviewItems.remove(selectedItem);     //remove deselected item from the list of selected items


                        Log.d("000696", "ArrayList: " + arrayList_PreviewItems.toString());
                        Log.d("000696", "IF Array Size: " + arrayList_PreviewItems.size());


                    } else {
                        Lister ls = new Lister(MainActivity.this);
                        ls.createAndOpenDB();
                        String[][] mData = ls.executeReader("SELECT detail_id FROM DIC_ASSESSMENT where assessment_name ='" + selectedItem + "' ");
                        arrayList_PreviewItems.add(selectedItem); //add selected item to the list of selected items

                        Log.d("000696", "ArrayList: " + arrayList_PreviewItems.toString());
                        Log.d("000696", "ELSE Array Size: " + arrayList_PreviewItems.size());

                    }

                    if (arrayList_SpWhatProblem.toString().contains(spWhatProblem.getSelectedItem().toString()))
                    {
                        Log.d("000696", "ArrayList SPPPPP: " + arrayList_SpWhatProblem.toString());
                        Log.d("000696", "IF Array Size SPPP: " + arrayList_SpWhatProblem.size());

                    }
                    else
                    {
                        arrayList_SpWhatProblem.add(spWhatProblem.getSelectedItem().toString()); //add selected item to the list of selected items
                        Log.d("000696", "ArrayList SPPPPP: " + arrayList_SpWhatProblem.toString());
                        Log.d("000696", "ELSEIF Array Size SPPP: " + arrayList_SpWhatProblem.size());

                    }

                } catch (Exception e) {
                    Log.d("000696", "Exception :  " + e.getMessage());
                }
            }
        });

        tvDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                String selItems = "";
                for (String item : arrayList_PreviewItems) {
                    if (selItems == "") {
                        selItems = "- " + item;
                        problem = item;

                    } else {
                        selItems += "\n" + "- " + item;
                        problem += "," + item;
                    }
                }

                String selSpinner = "";
                for (String items : arrayList_SpWhatProblem) {
                    if (selSpinner == "") {
                        selSpinner = "- " + items;
                        whatProblem = items;

                    } else {
                        selSpinner += "\n" + "- " + items;
                        whatProblem += "," + items;
                    }
                }
                //   et_WhatProblem.setText(selItems);
                initData();
                alertD.dismiss();
            }
        });

        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                alertD.dismiss();
            }
        });

    }

}