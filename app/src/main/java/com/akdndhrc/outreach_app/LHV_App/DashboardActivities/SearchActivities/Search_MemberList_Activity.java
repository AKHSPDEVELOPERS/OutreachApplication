package com.akdndhrc.outreach_app.LHV_App.DashboardActivities.SearchActivities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;


import com.akdndhrc.outreach_app.Adapter.Adt_SearchMembersList;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Child_Dashboard_Activity;
import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Mother_Dashboard_Activity;
import com.akdndhrc.outreach_app.R;



import java.util.ArrayList;
import java.util.HashMap;

public class Search_MemberList_Activity extends AppCompatActivity {

    Context ctx = Search_MemberList_Activity.this;

    ListView lv;
    ImageView iv_arrow_back, iv_home;
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();

    Adt_SearchMembersList adt_member;
    String  shared_data, qrcode_value, cnic_number, phone_number;
    String[][] mData;
    public static String temp_variable = "0";
    TextView txt_name;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_member_list);


        //ListView
        lv = findViewById(R.id.lv);


        //ImageView
        iv_home = findViewById(R.id.iv_home);
        iv_arrow_back = findViewById(R.id.iv_arrow_back);
      //  iv_home.setVisibility(View.GONE);

        //txt_name
        txt_name = findViewById(R.id.txt_name);


        iv_arrow_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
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


    }

    @Override
    protected void onResume() {
        super.onResume();


        hashMapArrayList.clear();

        try {

            SharedPreferences settings = getSharedPreferences("shared_preference", MODE_PRIVATE);
            SharedPreferences.Editor editor = settings.edit();
            // Reading from SharedPreferences
            shared_data = settings.getString("type", "");
            qrcode_value = settings.getString("qrcode_value", "");
            cnic_number = settings.getString("nic_number", "");
            phone_number = settings.getString("phone_number", "");
            editor.apply();

            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            if (shared_data.equalsIgnoreCase("srch_nicnumber")) {
                Log.d("000888", "  IF ");
                // mData = ls.executeReader("Select *from MEMBER where khandan_id = '" + khandan_id + "' AND nicnumber LIKE '"+cnic_number+"%'");

                try {

                    txt_name.setText("Member List");

                    mData = ls.executeReader("Select member_uid,name,gender,age,added_on from REGISTRATION where cnic_number LIKE '%" + cnic_number + "%'");
                    Log.d("000888", "LEN: " + String.valueOf(mData.length));
                    HashMap<String, String> map;

                    ArrayList<String> temp_list = new ArrayList<String>();
                    for (int i = 0; i < mData.length; i++) {

                        map = new HashMap<>();

                        Log.d("000888", "uid : " + mData[i][0]);
                        Log.d("000888", "full_name : " + mData[i][1]);
                        Log.d("000888", "gender : " + mData[i][2]);
                        Log.d("000888", "age : " + mData[i][3]);

                       /* if (temp_list.contains(mData[i][0]))
                            continue;
                        temp_list.add("" + mData[i][0]);*/
                        map.put("full_name", "" + mData[i][1]);
                        map.put("gender", "" + mData[i][2]);
                        map.put("age", "" + mData[i][3]);

                        hashMapArrayList.add(map);

                    }

                    adt_member = new Adt_SearchMembersList(ctx, hashMapArrayList);
                    adt_member.notifyDataSetChanged();
                    lv.setAdapter(adt_member);

                    lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                        @Override
                        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                            if (Integer.parseInt(mData[position][2]) == 1) {
                                if (Integer.parseInt(mData[position][3]) <= 12) {
                                    Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("child_gender", mData[position][2]);
                                    startActivity(intent);

                                    temp_variable = "child_dashboard";
                                } else {
                                    Toast.makeText(ctx, "No Feature defined", Toast.LENGTH_SHORT).show();
                                }
                            } else if (Integer.parseInt(mData[position][2]) == 0) {
                                if (Integer.parseInt(mData[position][3]) <= 12) {
                                    Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("child_gender", mData[position][2]);
                                    startActivity(intent);
                                    temp_variable = "child_dashboard";

                                } else {
                                    Intent intent = new Intent(ctx, Mother_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("mother_gender", mData[position][2]);
                                    startActivity(intent);
                                    temp_variable = "mother_dashboard";

                                }
                            } else {
                                //  Toast.makeText(ctx, "Position: " +position, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });


                } catch (Exception e) {
                    Log.d("000888", " Khandan Error: " + e.getMessage());
                }

            } else if (shared_data.equalsIgnoreCase("srch_phonenumber")) {
                Log.d("000888", "  Else IF 1: ");
                // mData = ls.executeReader("Select *from MEMBER where khandan_id = '" + khandan_id + "' AND nicnumber LIKE '"+cnic_number+"%'");

                try {
                    txt_name.setText("Member List");

                    mData = ls.executeReader("Select member_uid,name,gender,age,added_on from REGISTRATION  where phone_number LIKE '%" + phone_number + "%'");
                    Log.d("000888", "LEN: " + String.valueOf(mData.length));
                    HashMap<String, String> map;

                    ArrayList<String> temp_list = new ArrayList<String>();
                    for (int i = 0; i < mData.length; i++) {

                        map = new HashMap<>();

                        Log.d("000888", "uid : " + mData[i][0]);
                        Log.d("000888", "full_name : " + mData[i][1]);
                        Log.d("000888", "gender : " + mData[i][2]);
                        Log.d("000888", "age : " + mData[i][3]);

                       /* if (temp_list.contains(mData[i][0]))
                            continue;
                        temp_list.add("" + mData[i][0]);*/
                        map.put("full_name", "" + mData[i][1]);
                        map.put("gender", "" + mData[i][2]);
                        map.put("age", "" + mData[i][3]);

                        hashMapArrayList.add(map);

                    }

                    adt_member = new Adt_SearchMembersList(ctx, hashMapArrayList);
                    adt_member.notifyDataSetChanged();
                    lv.setAdapter(adt_member);

                    lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                        @Override
                        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                            if (Integer.parseInt(mData[position][2]) == 1) {
                                if (Integer.parseInt(mData[position][3]) <= 12) {
                                    Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("child_gender", mData[position][2]);
                                    startActivity(intent);

                                    temp_variable = "child_dashboard";
                                } else {
                                    Toast.makeText(ctx, "No Feature defined", Toast.LENGTH_SHORT).show();
                                }
                            } else if (Integer.parseInt(mData[position][2]) == 0) {
                                if (Integer.parseInt(mData[position][3]) <= 12) {
                                    Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("child_gender", mData[position][2]);
                                    startActivity(intent);
                                    temp_variable = "child_dashboard";

                                } else {
                                    Intent intent = new Intent(ctx, Mother_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("mother_gender", mData[position][2]);
                                    startActivity(intent);
                                    temp_variable = "mother_dashboard";

                                }
                            } else {
                                //  Toast.makeText(ctx, "Position: " +position, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                } catch (Exception e) {
                    Log.d("000888", " Khandan Error: " + e.getMessage());
                }
            }

            else if (shared_data.equalsIgnoreCase("qrcode")) {
                Log.d("000888", "  Else IF 3: ");
                // mData = ls.executeReader("Select *from MEMBER where khandan_id = '" + khandan_id + "' AND nicnumber LIKE '"+cnic_number+"%'");

                try {
                    txt_name.setText("Member List");

                    mData = ls.executeReader("Select member_uid,name,gender,age,added_on from REGISTRATION  where  qr_code = '" + qrcode_value +"'");
                    Log.d("000888", "QR Data LEN: " + String.valueOf(mData.length));
                    HashMap<String, String> map;

                    ArrayList<String> temp_list = new ArrayList<String>();
                    for (int i = 0; i < mData.length; i++) {

                        map = new HashMap<>();

                        Log.d("000888", "uid : " + mData[i][0]);
                        Log.d("000888", "full_name : " + mData[i][1]);
                        Log.d("000888", "gender : " + mData[i][2]);
                        Log.d("000888", "age : " + mData[i][3]);

                       /* if (temp_list.contains(mData[i][0]))
                            continue;
                        temp_list.add("" + mData[i][0]);*/
                        map.put("full_name", "" + mData[i][1]);
                        map.put("gender", "" + mData[i][2]);
                        map.put("age", "" + mData[i][3]);

                        hashMapArrayList.add(map);

                    }

                    adt_member = new Adt_SearchMembersList(ctx, hashMapArrayList);
                    adt_member.notifyDataSetChanged();
                    lv.setAdapter(adt_member);

                    lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                        @Override
                        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                            if (Integer.parseInt(mData[position][2]) == 1) {
                                if (Integer.parseInt(mData[position][3]) <= 12) {
                                    Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("child_gender", mData[position][2]);
                                    startActivity(intent);

                                    temp_variable = "child_dashboard";
                                } else {
                                    Toast.makeText(ctx, "No Feature defined", Toast.LENGTH_SHORT).show();
                                }
                            } else if (Integer.parseInt(mData[position][2]) == 0) {
                                if (Integer.parseInt(mData[position][3]) <= 12) {
                                    Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("child_gender", mData[position][2]);
                                    startActivity(intent);
                                    temp_variable = "child_dashboard";

                                } else {
                                    Intent intent = new Intent(ctx, Mother_Dashboard_Activity.class);
                                    intent.putExtra("u_id", mData[position][0]);
                                    intent.putExtra("mother_gender", mData[position][2]);
                                    startActivity(intent);
                                    temp_variable = "mother_dashboard";

                                }
                            } else {
                                //  Toast.makeText(ctx, "Position: " +position, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                } catch (Exception e) {
                    Log.d("000888", "  Error: " + e.getMessage());
                }
            }

  else {

            }
        } catch (Exception e) {
            Log.d("000888", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Err", Toast.LENGTH_SHORT).show();
        }


    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        startActivity(new Intent(ctx, Search_Activity.class));

      /*  Intent newIntent = new Intent(ctx, HomePage_Activity.class);
        newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(newIntent);*/
    }
}
