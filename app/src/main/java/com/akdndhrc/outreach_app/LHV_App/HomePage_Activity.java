package com.akdndhrc.outreach_app.LHV_App;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.Adapter.Adt_ExpandableList;
import com.akdndhrc.outreach_app.Demo;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Child_Dashboard_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.BillingActivities.OverallBilling_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.RegisterActivities.Register_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.SearchActivities.Search_Activity;
import com.akdndhrc.outreach_app.LHV_App.DashboardActivities.VideoActivities.VideoList_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.Login_Activity;
import com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Mother_Dashboard_Activity;
import com.akdndhrc.outreach_app.R;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import static com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Child_Profile_Activity.var_childProfileUpdate;
import static com.akdndhrc.outreach_app.LHV_App.DashboardActivities.RegisterActivities.Register_Activity.var_registerform;
import static com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Mother_Profile_Activity.var_motherProfileUpdate;

import androidx.appcompat.view.menu.MenuBuilder;
import androidx.appcompat.view.menu.MenuPopupHelper;


public class HomePage_Activity extends Activity {

    Context ctx = HomePage_Activity.this;


    RelativeLayout rl_register, rl_search, rl_videos, rl_billing;
    ImageView iv_filter, iv_searchvillage;
    ExpandableListView expListView;
    TextView date_dashboard, tv_selected_filter;
    String login_useruid, gender;

    List<String> listDataHeader = new ArrayList<String>();
    HashMap<String, List<String>> listDataChild = new HashMap<String, List<String>>();

    String[][] mDatafemale_15ToOnwards, mDatachild_under5, mDatachild_5to15;

    Adt_ExpandableList explistAdapter;

    boolean IsGender = false;

    LinearLayout ll_pbProgress;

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
            //Log.d("000222", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000222", "Shared Err:" + e.getMessage());
        }


        // ExpandableListview
        expListView = (ExpandableListView) findViewById(R.id.exp_list);

        //ImageView
        iv_filter = findViewById(R.id.iv_filter);

        iv_searchvillage = findViewById(R.id.iv_searchvillage);

        //RelativeLayout
        rl_register = findViewById(R.id.rl_register);
        rl_search = findViewById(R.id.rl_search);
        rl_videos = findViewById(R.id.rl_videos);
        rl_billing = findViewById(R.id.rl_billing);

        //TExtView
        tv_selected_filter = findViewById(R.id.tv_selected_filter);

        //Linear Layout
        ll_pbProgress = findViewById(R.id.ll_pbProgress);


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
                Intent intent = new Intent(ctx, Search_Activity.class);
                startActivity(intent);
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
                Intent intent = new Intent(ctx, SearchArea_Activity.class);
                startActivity(intent);
            }
        });

        rl_billing.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ctx, OverallBilling_Activity.class);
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
                        Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                        intent.putExtra("u_id", mDatachild_under5[childPosition][0]);
                        intent.putExtra("child_gender", mDatachild_under5[childPosition][3]);
                        startActivity(intent);
                    } else if (groupPosition == 1) {
                        Intent intent = new Intent(ctx, Child_Dashboard_Activity.class);
                        intent.putExtra("u_id", mDatachild_5to15[childPosition][0]);
                        intent.putExtra("child_gender", mDatachild_5to15[childPosition][3]);
                        startActivity(intent);
                    } else if (groupPosition == 2) {
                        Intent intent = new Intent(ctx, Mother_Dashboard_Activity.class);
                        intent.putExtra("u_id", mDatafemale_15ToOnwards[childPosition][0]);
                        intent.putExtra("mother_gender", mDatafemale_15ToOnwards[childPosition][3]);
                        startActivity(intent);
                    } else {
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


        iv_filter.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("RestrictedApi")
            @Override
            public void onClick(View v) {
                MenuBuilder menuBuilder = new MenuBuilder(ctx);
                MenuInflater inflater = new MenuInflater(ctx);
                inflater.inflate(R.menu.menu_gender, menuBuilder);
                @SuppressLint("RestrictedApi") MenuPopupHelper optionsMenu = new MenuPopupHelper(ctx, menuBuilder, v);
                optionsMenu.setForceShowIcon(true);
                optionsMenu.setGravity(Gravity.RIGHT);

                // Set Item Click Listener
                menuBuilder.setCallback(new MenuBuilder.Callback() {
                    @Override
                    public boolean onMenuItemSelected(MenuBuilder menu, MenuItem item) {
                        switch (item.getItemId()) {
                            case R.id.gender_male: // Handle option1 Click

                                gender = "1";
                                IsGender = true;
                                tv_selected_filter.setText("M");
                                new Task().execute();
                                return true;

                            case R.id.gender_female: // Handle option2 Click
                                gender = "0";
                                IsGender = true;
                                tv_selected_filter.setText("F");
                                new Task().execute();
                                return true;

                            case R.id.all_gender: // Handle option2 Click
                                IsGender = false;
                                tv_selected_filter.setText("All");
                                new Task().execute();
                                return true;
                            default:
                                return false;
                        }
                    }
                    @Override
                    public void onMenuModeChange(MenuBuilder menu) {
                    }
                });

                // Display the menu
                optionsMenu.show();
            }
        });
    }

    private void prepareListData() {
        listDataHeader.clear();
        listDataChild.clear();

        try {
            List<String> child_under5 = new ArrayList<String>();
            List<String> child_btw5to15 = new ArrayList<String>();
            List<String> mother_15toOnwards = new ArrayList<String>();


            Lister ls = new Lister(HomePage_Activity.this);
            ls.createAndOpenDB();

            // Adding Child  Under 5 yeras
            try {
                if (IsGender == true) {
                    Log.d("000651", "Child Under 5 IF IsGender: " + IsGender);

                    // Query to calculate age from DOB and count members where age <= 5 and gender matches
                    String[][] mData_count_child = ls.executeReader(
                            "SELECT COUNT(*) FROM REGISTRATION WHERE gender = '" + gender +
                                    "' AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) <= 5"
                    );

                    listDataHeader.add("Age group under 5" + "@" + mData_count_child[0][0]);

                    // Query to select member details with calculated age where age <= 5 and gender matches
                    mDatachild_under5 = ls.executeReader(
                            "SELECT member_uid, name, (strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob))) as age, " +
                                    "gender, cnic_number, phone_number FROM REGISTRATION WHERE gender = '" + gender +
                                    "' AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) <= 5 ORDER BY added_on DESC"
                    );
                } else {
                    Log.d("000651", "ELSE Child Under 5 IsGender: " + IsGender);

                    // Query to calculate age from DOB and count members where age <= 5
                    String[][] mData_count_child = ls.executeReader(
                            "SELECT COUNT(*) FROM REGISTRATION WHERE strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) <= 5"
                    );

                    listDataHeader.add("Age group under 5" + "@" + mData_count_child[0][0]);

                    // Query to select member details with calculated age where age <= 5
                    mDatachild_under5 = ls.executeReader(
                            "SELECT member_uid, name, (strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob))) as age, " +
                                    "gender, cnic_number, phone_number FROM REGISTRATION WHERE strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) <= 5 ORDER BY added_on DESC"
                    );
                }

                if (mDatachild_under5 != null) {
                    for (int i = 0; i < mDatachild_under5.length; i++) {
                        child_under5.add(mDatachild_under5[i][0] + "@" + mDatachild_under5[i][1] + "@" + mDatachild_under5[i][2] + "@" + mDatachild_under5[i][3]);
                    }
                }
            } catch (Exception e) {
                Log.d("000651", "ChildUnder5 Err: " + e.getMessage());
            }

            //Child from 5 to 15
            try {
                if (IsGender == true) {
                    Log.d("000652", "Child 5to15 IF IsGender: " + IsGender);

                    // Query to calculate age from DOB and count members where age > 5 and <= 15 and gender matches
                    String[][] mData_count_child = ls.executeReader(
                            "SELECT COUNT(*) FROM REGISTRATION WHERE gender = '" + gender +
                                    "' AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) > 5 " +
                                    "AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) <= 15"
                    );

                    listDataHeader.add("Age group 5 to 15" + "@" + mData_count_child[0][0]);

                    // Query to select member details with calculated age where age > 5 and <= 15 and gender matches
                    mDatachild_5to15 = ls.executeReader(
                            "SELECT member_uid, name, (strftime('%Y', 'now') - strftime('%Y', dob) - " +
                                    "(strftime('%m-%d', 'now') < strftime('%m-%d', dob))) as age, gender, cnic_number, phone_number " +
                                    "FROM REGISTRATION WHERE gender = '" + gender +
                                    "' AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) > 5 " +
                                    "AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) <= 15 ORDER BY added_on DESC"
                    );
                } else {
                    Log.d("000652", "ELSE Child 5to15 IsGender: " + IsGender);

                    // Query to calculate age from DOB and count members where age > 5 and <= 15
                    String[][] mData_count_child = ls.executeReader(
                            "SELECT COUNT(*) FROM REGISTRATION WHERE strftime('%Y', 'now') - strftime('%Y', dob) - " +
                                    "(strftime('%m-%d', 'now') < strftime('%m-%d', dob)) > 5 " +
                                    "AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) <= 15"
                    );

                    listDataHeader.add("Age group 5 to 15" + "@" + mData_count_child[0][0]);

                    // Query to select member details with calculated age where age > 5 and <= 15
                    mDatachild_5to15 = ls.executeReader(
                            "SELECT member_uid, name, (strftime('%Y', 'now') - strftime('%Y', dob) - " +
                                    "(strftime('%m-%d', 'now') < strftime('%m-%d', dob))) as age, gender, cnic_number, phone_number " +
                                    "FROM REGISTRATION WHERE strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) > 5 " +
                                    "AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) <= 15 ORDER BY added_on DESC"
                    );
                }

                if (mDatachild_5to15 != null) {
                    for (int i = 0; i < mDatachild_5to15.length; i++) {
                        child_btw5to15.add(mDatachild_5to15[i][0] + "@" + mDatachild_5to15[i][1] + "@" + mDatachild_5to15[i][2] + "@" + mDatachild_5to15[i][3]);
                    }
                }
            } catch (Exception e) {
                Log.d("000652", "Child5to15 Err: " + e.getMessage());
            }

            //Women age from 15 to onwards
            try {
                if (IsGender == true) {
                    Log.d("000653", "Mother IF IsGender: " + IsGender);

                    // Query to calculate age from DOB and count members where age > 15 and gender matches
                    String[][] mData_count_mother = ls.executeReader(
                            "SELECT COUNT(*) FROM REGISTRATION WHERE gender = '" + gender +
                                    "' AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) > 15"
                    );

                    listDataHeader.add("Age group 15 and above" + "@" + mData_count_mother[0][0]);

                    // Query to select member details with calculated age where age > 15 and gender matches
                    mDatafemale_15ToOnwards = ls.executeReader(
                            "SELECT member_uid, name, (strftime('%Y', 'now') - strftime('%Y', dob) - " +
                                    "(strftime('%m-%d', 'now') < strftime('%m-%d', dob))) as age, gender, cnic_number, phone_number " +
                                    "FROM REGISTRATION WHERE gender = '" + gender +
                                    "' AND strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) > 15 ORDER BY added_on DESC"
                    );
                } else {
                    Log.d("000653", "Mother ELSE IsGender: " + IsGender);

                    // Query to calculate age from DOB and count members where age > 15
                    String[][] mData_count_mother = ls.executeReader(
                            "SELECT COUNT(*) FROM REGISTRATION WHERE strftime('%Y', 'now') - strftime('%Y', dob) - " +
                                    "(strftime('%m-%d', 'now') < strftime('%m-%d', dob)) > 15"
                    );

                    listDataHeader.add("Age group 15 and above" + "@" + mData_count_mother[0][0]);

                    // Query to select member details with calculated age where age > 15
                    mDatafemale_15ToOnwards = ls.executeReader(
                            "SELECT member_uid, name, (strftime('%Y', 'now') - strftime('%Y', dob) - " +
                                    "(strftime('%m-%d', 'now') < strftime('%m-%d', dob))) as age, gender, cnic_number, phone_number " +
                                    "FROM REGISTRATION WHERE strftime('%Y', 'now') - strftime('%Y', dob) - (strftime('%m-%d', 'now') < strftime('%m-%d', dob)) > 15 ORDER BY added_on DESC"
                    );
                }

                if (mDatafemale_15ToOnwards != null) {
                    for (int i = 0; i < mDatafemale_15ToOnwards.length; i++) {
                        mother_15toOnwards.add(mDatafemale_15ToOnwards[i][0] + "@" + mDatafemale_15ToOnwards[i][1] + "@" + mDatafemale_15ToOnwards[i][2] + "@" + mDatafemale_15ToOnwards[i][3]);
                    }
                }
            } catch (Exception e) {
                Log.d("000653", "Mother 15toOnwards Err: " + e.getMessage());
            }


            listDataChild.put(listDataHeader.get(0), child_under5);
            listDataChild.put(listDataHeader.get(1), child_btw5to15);
            listDataChild.put(listDataHeader.get(2), mother_15toOnwards); // Header, Child data

            expListView.setClickable(true);

        } catch (Exception e) {
            Log.d("000654", "Error: " + e.getMessage());
        }
    }


    class Task extends AsyncTask<String, Integer, Boolean> {
        @Override
        protected void onPreExecute() {
            Log.d("000654", "ON PREEEEE: ");
            expListView.setVisibility(View.GONE);
            ll_pbProgress.setVisibility(View.VISIBLE);
            super.onPreExecute();
        }

        @Override
        protected Boolean doInBackground(String... params) {
            try {
                Log.d("000654", "ON BACkGROUND: ");
                prepareListData();
                Thread.sleep(1500);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            Log.d("000654", "ON EXECUTE: ");
            expListView.setVisibility(View.VISIBLE);
            ll_pbProgress.setVisibility(View.GONE);

            explistAdapter.notifyDataSetChanged();
            super.onPostExecute(result);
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
        } else if (var_childProfileUpdate.equalsIgnoreCase("1")) {
            Log.d("000654", "RESTART ELSE IF RegisterForm !!!!!!!!!!!!!!: ");
            finish();
            startActivity(getIntent());
            var_childProfileUpdate = "0";

        } else if (var_motherProfileUpdate.equalsIgnoreCase("1")) {
            Log.d("000654", "RESTART ELSE IF RegisterForm !!!!!!!!!!!!!!: ");
            finish();
            startActivity(getIntent());
            var_motherProfileUpdate = "0";
        } else {
            Log.d("000654", "RESTART ELSEEEEE: ");
        }

    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (Integer.parseInt(android.os.Build.VERSION.SDK) > 5
                && keyCode == KeyEvent.KEYCODE_BACK
                && event.getRepeatCount() == 0) {
            Log.d("CDA", "onKeyDown Called");
            onBackPressed();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }


    @Override
    public void onBackPressed() {

        android.app.AlertDialog.Builder dialogBuilder = new android.app.AlertDialog.Builder(ctx);
        dialogBuilder.setIcon(ctx.getResources().getDrawable(R.drawable.ic_exit_to_app_black_24dp));
        dialogBuilder.setTitle("Logout");
        dialogBuilder.setMessage("Are you sure you want to logout?");
        dialogBuilder.setPositiveButton("Yes", null);
        dialogBuilder.setNegativeButton("No", null);

        final android.app.AlertDialog alertDialog = dialogBuilder.create();
        alertDialog.show();

        Button positiveButton = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
        // override the text color of positive button
        positiveButton.setTextColor(getResources().getColor(R.color.dark_blue_color));

        positiveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();

                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent newIntent = new Intent(ctx, Login_Activity.class);
                        newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        newIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(newIntent);
                    }
                }, 1200);


            }
        });

        Button negativeButton = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        // override the text color of negative button
        negativeButton.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        // provides login_dialog_shape implementation to negative button click
        negativeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toast.makeText(getApplicationContext(),"Work ok Cancel",Toast.LENGTH_SHORT).show();
                alertDialog.dismiss();
            }
        });
    }

}