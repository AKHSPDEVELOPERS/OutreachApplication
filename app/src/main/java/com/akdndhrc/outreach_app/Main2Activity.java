package com.akdndhrc.outreach_app;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.akdndhrc.outreach_app.Adapter.Listview_Adapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Main2Activity extends AppCompatActivity {
    Context ctx= Main2Activity.this;
    ImageView iv_close;
    EditText et_text;
    ListView listView;
    Button btn;
    Listview_Adapter adapter;
    TextView textView;
    ArrayList<String> array;
    ArrayList<Integer> position;
    ArrayList<String> myStringArray1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

       array = Listview_Adapter.arrayList;
       position = Listview_Adapter.arrayPos;


        et_text=(EditText)findViewById(R.id.edittext);
        textView=(TextView)findViewById(R.id.textview);

        et_text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                final Dialog dialog = new Dialog(ctx);
                LayoutInflater layout = LayoutInflater.from(ctx);
                final View dialogView = layout.inflate(R.layout.dialog, null);
                dialog.setContentView(dialogView);
                dialog.setCanceledOnTouchOutside(false);
                dialog.setCancelable(false);


                iv_close = (ImageView) dialog.findViewById(R.id.iv_close);
                listView=(ListView) dialog.findViewById(R.id.listview);
                btn=(Button) dialog.findViewById(R.id.button);

                dialog.show();

                myStringArray1 =  new ArrayList<String>();
                myStringArray1.add("Item1");
                myStringArray1.add("Item2");
                myStringArray1.add("Item3");
                myStringArray1.add("Item4");
                myStringArray1.add("Item41");
                myStringArray1.add("Item42");
                myStringArray1.add("Item43");
                myStringArray1.add("Item45");
                myStringArray1.add("Item46");
                myStringArray1.add("Item48");
                myStringArray1.add("Item411");
                myStringArray1.add("Item400");
                myStringArray1.add("Item455");
                myStringArray1.add("Item4875");
                myStringArray1.add("Item4414");
                myStringArray1.add("Item425");
                myStringArray1.add("Item422");
                myStringArray1.add("Item4252");
                myStringArray1.add("Item4525");

                adapter = new Listview_Adapter(ctx, myStringArray1, position);
                adapter.notifyDataSetChanged();
                listView.setAdapter(adapter);

                iv_close.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });

                btn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                       // adapter.notifyDataSetChanged();
                        textView.setText("");
                        if (array != null && array.size() != 0) {
                            for (int j = 0; j < array.size(); j++) {
                                textView.append(array.get(j) + "\n");
                            }
                        } else {
                            textView.setText("");
                        }
                        dialog.dismiss();
                        //  finish();
                    }
                });

            }
        });


    }
    @Override
    protected void onResume() {
        super.onResume();

        textView.setText("");
        if (array != null && array.size() != 0) {
            for (int j = 0; j < array.size(); j++) {
                textView.append(array.get(j) + "\n");
            }
        } else {
            textView.setText("");
        }
    }
}
