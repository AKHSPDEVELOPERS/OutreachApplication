package com.akdndhrc.outreach_app.LHV_App.DashboardActivities.VideoActivities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import com.google.android.material.snackbar.Snackbar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.R;

import com.rey.material.widget.CheckBox;



import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;


public class VideoList_Activity extends AppCompatActivity {

    Context ctx = VideoList_Activity.this;

    ListView lv;
    CheckBox checkbox_15to19_age, checkbox_20to49_age, checkbox_49plus, checkbox_community_leaders;
    ImageView iv_close, iv_navigation_drawer, iv_home;
    LinearLayout ll_15to19_age, ll_20to49_age, ll_49plus_age, ll_communityleaders;
    RelativeLayout rl_add_male_15to19_age, rl_sub_male_15to19_age, rl_add_female_15to19_age, rl_sub_female_15to19_age, rl_add_male_20to49_age, rl_sub_male_20to49_age, rl_add_female_20to49_age, rl_sub_female_20to49_age,
            rl_add_male_49plus_age, rl_sub_male_49plus_age, rl_add_female_49plus_age, rl_sub_female_49plus_age, rl_add_male_communityleaders, rl_sub_male_communityleaders, rl_add_female_communityleaders, rl_sub_female_communityleaders;

    TextView tv_count_male_15to19_age, tv_count_female_15to19_age, tv_count_male_20to49_age, tv_count_female_20to49_age, tv_count_male_49plus_age, tv_count_female_49plus_age, tv_count_male_communityleaders, tv_count_female_communityleaders;

    Button btn_jamaa_kre;
    final ArrayList<String> arrayListPatientFile = new ArrayList<>();
    int counter_male1, counter_female1, counter_male2, counter_female2, counter_male3, counter_female3, counter_male4, counter_female4;
    String videoLink, TodayDate;

    Snackbar snackbar;

    String login_useruid;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_list);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, VideoList_Activity.class));


        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            //Log.d("000987", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("000987", "Shared Err:" + e.getMessage());
        }


        //ListView
        lv = (ListView) findViewById(R.id.lv);

        //ImageView
        iv_navigation_drawer = findViewById(R.id.iv_navigation_drawer);
        iv_home = findViewById(R.id.iv_home);
        iv_navigation_drawer.setVisibility(View.GONE);
        //  iv_home.setVisibility(View.GONE);

        iv_navigation_drawer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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

        // check_gps();

        ListDir();

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                videoLink = arrayListPatientFile.get(position);
                Dialog_MaleFemaleCount();
            }
        });
    }

    void ListDir() {
        File root = new File(Environment.getExternalStorageDirectory() + "/Outreach/Videos/");

        Log.d("000123", "ListDir: " + root);

       // String folder = getExternalFilesDir(null)+ File.separator + "Videos";
       // File root = new File(folder);

        final ArrayList<String> arrayListPatient = new ArrayList<>();

        File[] files = root.listFiles();

        for (File file : files) {

            Log.d("000987", String.valueOf(file.getAbsoluteFile()));
            Log.d("000987", String.valueOf(file.getPath()));

            arrayListPatientFile.add(file.getName());
            arrayListPatient.add(file.getName());//0

            Log.d("000987", "Name:" + arrayListPatient);
        }

        ADT adt = new ADT(VideoList_Activity.this, arrayListPatient);
        lv.setAdapter(adt);
    }


    public void Dialog_MaleFemaleCount() {

        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View promptView = layoutInflater.inflate(R.layout.dialog_video_male_and_female_layout, null);

        final AlertDialog alertD = new AlertDialog.Builder(this).create();

        iv_close = (ImageView) promptView.findViewById(R.id.iv_close);

        btn_jamaa_kre = promptView.findViewById(R.id.btn_jamaa_kre);

        //CheckBox
        checkbox_15to19_age = promptView.findViewById(R.id.checkbox_15to19_age);
        checkbox_20to49_age = promptView.findViewById(R.id.checkbox_20to49_age);
        checkbox_49plus = promptView.findViewById(R.id.checkbox_49plus);
        checkbox_community_leaders = promptView.findViewById(R.id.checkbox_community_leaders);

        //LinearLayout
        ll_15to19_age = promptView.findViewById(R.id.ll_15to19_age);
        ll_20to49_age = promptView.findViewById(R.id.ll_20to49_age);
        ll_49plus_age = promptView.findViewById(R.id.ll_49plus_age);
        ll_communityleaders = promptView.findViewById(R.id.ll_communityleaders);


        //RelativeLayout
        rl_add_male_15to19_age = promptView.findViewById(R.id.rl_add_male_15to19_age);
        rl_sub_male_15to19_age = promptView.findViewById(R.id.rl_sub_male_15to19_age);

        rl_add_female_15to19_age = promptView.findViewById(R.id.rl_add_female_15to19_age);
        rl_sub_female_15to19_age = promptView.findViewById(R.id.rl_sub_female_15to19_age);

        rl_add_male_20to49_age = promptView.findViewById(R.id.rl_add_male_20to49_age);
        rl_sub_male_20to49_age = promptView.findViewById(R.id.rl_sub_male_20to49_age);

        rl_add_female_20to49_age = promptView.findViewById(R.id.rl_add_female_20to49_age);
        rl_sub_female_20to49_age = promptView.findViewById(R.id.rl_sub_female_20to49_age);

        rl_add_male_49plus_age = promptView.findViewById(R.id.rl_add_male_49plus_age);
        rl_sub_male_49plus_age = promptView.findViewById(R.id.rl_sub_male_49plus_age);

        rl_add_female_49plus_age = promptView.findViewById(R.id.rl_add_female_49plus_age);
        rl_sub_female_49plus_age = promptView.findViewById(R.id.rl_sub_female_49plus_age);

        rl_add_male_communityleaders = promptView.findViewById(R.id.rl_add_male_communityleaders);
        rl_sub_male_communityleaders = promptView.findViewById(R.id.rl_sub_male_communityleaders);

        rl_add_female_communityleaders = promptView.findViewById(R.id.rl_add_female_communityleaders);
        rl_sub_female_communityleaders = promptView.findViewById(R.id.rl_sub_female_communityleaders);

        //TextView
        tv_count_male_15to19_age = promptView.findViewById(R.id.tv_count_male_15to19_age);
        tv_count_female_15to19_age = promptView.findViewById(R.id.tv_count_female_15to19_age);

        tv_count_male_20to49_age = promptView.findViewById(R.id.tv_count_male_20to49_age);
        tv_count_female_20to49_age = promptView.findViewById(R.id.tv_count_female_20to49_age);

        tv_count_male_49plus_age = promptView.findViewById(R.id.tv_count_male_49plus_age);
        tv_count_female_49plus_age = promptView.findViewById(R.id.tv_count_female_49plus_age);

        tv_count_male_communityleaders = promptView.findViewById(R.id.tv_count_male_communityleaders);
        tv_count_female_communityleaders = promptView.findViewById(R.id.tv_count_female_communityleaders);


        counter_male1 = Integer.parseInt("0");
        counter_female1 = Integer.parseInt("0");

        counter_male2 = Integer.parseInt("0");
        counter_female2 = Integer.parseInt("0");

        counter_male3 = Integer.parseInt("0");
        counter_female3 = Integer.parseInt("0");

        counter_male4 = Integer.parseInt("0");
        counter_female4 = Integer.parseInt("0");


        tv_count_male_15to19_age.setText("" + counter_male1);
        tv_count_female_15to19_age.setText("" + counter_female1);

        tv_count_male_20to49_age.setText("" + counter_male2);
        tv_count_female_20to49_age.setText("" + counter_female2);

        tv_count_male_49plus_age.setText("" + counter_male3);
        tv_count_female_49plus_age.setText("" + counter_female3);

        tv_count_male_communityleaders.setText("" + counter_male4);
        tv_count_female_communityleaders.setText("" + counter_female4);


        alertD.setView(promptView);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();

        iv_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertD.dismiss();
            }
        });

        checkbox_15to19_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkbox_15to19_age.isChecked()) {
                    ll_15to19_age.setVisibility(View.VISIBLE);
                } else {
                    ll_15to19_age.setVisibility(View.GONE);
                }
            }
        });

        checkbox_20to49_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkbox_20to49_age.isChecked()) {
                    ll_20to49_age.setVisibility(View.VISIBLE);
                } else {
                    ll_20to49_age.setVisibility(View.GONE);
                }
            }
        });

        checkbox_49plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkbox_49plus.isChecked()) {
                    ll_49plus_age.setVisibility(View.VISIBLE);
                } else {
                    ll_49plus_age.setVisibility(View.GONE);
                }
            }
        });


        checkbox_community_leaders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkbox_community_leaders.isChecked()) {
                    ll_communityleaders.setVisibility(View.VISIBLE);
                } else {
                    ll_communityleaders.setVisibility(View.GONE);
                }
            }
        });


        //Counter Male 15 t0 19 Age
        rl_add_male_15to19_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (counter_male1 < 10) {
                    counter_male1 += 1;
                    tv_count_male_15to19_age.setText("" + counter_male1);

                    Log.d("123456", ": " + counter_male1);
                } else {
                    tv_count_male_15to19_age.setText("" + counter_male1);
                    Log.d("123456", ":: " + counter_male1);
                }
            }
        });
        rl_sub_male_15to19_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (counter_male1 > 0) {
                    counter_male1 -= 1;
                    tv_count_male_15to19_age.setText("" + counter_male1);
                    Log.d("123456", ": " + counter_male1);
                } else {
                    tv_count_male_15to19_age.setText("" + counter_male1);
                    Log.d("123456", ": " + counter_male1);
                }
            }


        });

        //Counter Female 15 t0 19 Age
        rl_add_female_15to19_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (counter_female1 < 10) {
                    counter_female1 += 1;
                    tv_count_female_15to19_age.setText("" + counter_female1);
                    Log.d("123456", "* " + counter_female1);
                } else {
                    tv_count_female_15to19_age.setText("" + counter_female1);
                    Log.d("123456", "* " + counter_female1);
                }
            }
        });
        rl_sub_female_15to19_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (counter_female1 > 0) {
                    counter_female1 -= 1;
                    tv_count_female_15to19_age.setText("" + counter_female1);
                    Log.d("123456", "* " + counter_female1);
                } else {
                    tv_count_female_15to19_age.setText("" + counter_female1);
                    Log.d("123456", "* " + counter_female1);
                }
            }
        });

        //Counter Male 20 to 49 Age
        rl_add_male_20to49_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (counter_male2 < 10) {
                    counter_male2 += 1;
                    tv_count_male_20to49_age.setText("" + counter_male2);
                } else {
                    tv_count_male_20to49_age.setText("" + counter_male2);
                }
            }
        });
        rl_sub_male_20to49_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (counter_male2 > 0) {
                    counter_male2 -= 1;
                    tv_count_male_20to49_age.setText("" + counter_male2);
                } else {
                    tv_count_male_20to49_age.setText("" + counter_male2);
                }
            }
        });

        //Counter Female 20 to 49 Age
        rl_add_female_20to49_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (counter_female2 < 10) {
                    counter_female2 += 1;
                    tv_count_female_20to49_age.setText("" + counter_female2);
                } else {
                    tv_count_female_20to49_age.setText("" + counter_female2);
                }
            }
        });
        rl_sub_female_20to49_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (counter_female2 > 0) {
                    counter_female2 -= 1;
                    tv_count_female_20to49_age.setText("" + counter_female2);
                } else {
                    tv_count_female_20to49_age.setText("" + counter_female2);
                }
            }
        });

        //Counter Male 49+ Age
        rl_add_male_49plus_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (counter_male3 < 10) {
                    counter_male3 += 1;
                    tv_count_male_49plus_age.setText("" + counter_male3);
                } else {
                    tv_count_male_49plus_age.setText("" + counter_male3);
                }
            }
        });
        rl_sub_male_49plus_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (counter_male3 > 0) {
                    counter_male3 -= 1;
                    tv_count_male_49plus_age.setText("" + counter_male3);
                } else {
                    tv_count_male_49plus_age.setText("" + counter_male3);
                }
            }
        });


        //Counter Female 49+ Age
        rl_add_female_49plus_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (counter_female3 < 10) {
                    counter_female3 += 1;
                    tv_count_female_49plus_age.setText("" + counter_female3);
                } else {
                    tv_count_female_49plus_age.setText("" + counter_female3);
                }
            }
        });
        rl_sub_female_49plus_age.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (counter_female3 > 0) {
                    counter_female3 -= 1;
                    tv_count_female_49plus_age.setText("" + counter_female3);
                } else {
                    tv_count_female_49plus_age.setText("" + counter_female3);
                }
            }
        });

        //Counter Male Community Leaders
        rl_add_male_communityleaders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (counter_male4 < 10) {
                    counter_male4 += 1;
                    tv_count_male_communityleaders.setText("" + counter_male4);
                } else {
                    tv_count_male_communityleaders.setText("" + counter_male4);
                }
            }
        });
        rl_sub_male_communityleaders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (counter_male4 > 0) {
                    counter_male4 -= 1;
                    tv_count_male_communityleaders.setText("" + counter_male4);
                } else {
                    tv_count_male_communityleaders.setText("" + counter_male4);
                }
            }
        });

        //Counter Female Community Leaders
        rl_add_female_communityleaders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (counter_female4 < 10) {
                    counter_female4 += 1;
                    tv_count_female_communityleaders.setText("" + counter_female4);
                } else {
                    tv_count_female_communityleaders.setText("" + counter_female4);
                }
            }
        });
        rl_sub_female_communityleaders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (counter_female4 > 0) {
                    counter_female4 -= 1;
                    tv_count_female_communityleaders.setText("" + counter_female4);
                } else {
                    tv_count_female_communityleaders.setText("" + counter_female4);
                }
            }
        });

        btn_jamaa_kre.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (!checkbox_15to19_age.isChecked() && !checkbox_20to49_age.isChecked() && !checkbox_49plus.isChecked() && !checkbox_community_leaders.isChecked()) {

                    //Toast.makeText(ctx, "Please select age checkbox", Toast.LENGTH_SHORT).show();
                    Toast.makeText(ctx, " Please select the age checkbox.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (tv_count_male_15to19_age.getText().equals("0") && tv_count_female_15to19_age.getText().equals("0") &&
                        tv_count_male_20to49_age.getText().equals("0") && tv_count_female_20to49_age.getText().equals("0") &&
                        tv_count_male_49plus_age.getText().equals("0") && tv_count_female_49plus_age.getText().equals("0") &&
                        tv_count_male_communityleaders.getText().equals("0") && tv_count_female_communityleaders.getText().equals("0")) {

                    //Toast.makeText(ctx, "Please enter number of males and females", Toast.LENGTH_SHORT).show();
                    Toast.makeText(ctx, "Please enter the number of men and women.", Toast.LENGTH_SHORT).show();
                    return;
                }

         /*       if (serviceLocation.showCurrentLocation() == true) {
                    latitude = serviceLocation.getLatitude();
                    longitude = serviceLocation.getLongitude();
                    Log.d("000987", " latitude: " + latitude);
                    Log.d("000987", " longitude: " + longitude);
                } else {

                    try {
                        serviceLocation.doAsynchronousTask.cancel();
                    }catch (Exception e){}
                    try {
                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();

                        String[][] mData = ls.executeReader("SELECT max(added_on),data,count(*) from VIDEOS");

                        if (Integer.parseInt(mData[0][2]) >  0 ) {
                            JSONObject jsonObject = new JSONObject(mData[0][1]);
                            Log.d("000258", "  Last Latitude: " + jsonObject.getString("lat"));
                            Log.d("000258", "  Last Longitude: " + jsonObject.getString("lng"));

                            latitude = Double.parseDouble(jsonObject.getString("lat"));
                            longitude = Double.parseDouble(jsonObject.getString("lng"));

                            Toast.makeText(ctx, "Data GPS", Toast.LENGTH_SHORT).show();
                        } else {
                            latitude = Double.parseDouble("0.0");
                            longitude = Double.parseDouble("0.0");
                            Toast.makeText(ctx, "Not Data GPS", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Log.d("000258", "Read VIDEOS Error: " + e.getMessage());
                    }
                }*/


                try {

                    Lister ls = new Lister(VideoList_Activity.this);
                    ls.createAndOpenDB();

                    JSONObject jobj = new JSONObject();
                    String added_on = String.valueOf(System.currentTimeMillis());
                    SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Calendar c = Calendar.getInstance();
                    final String datetime = dates.format(c.getTime());

                    jobj.put("lat", "" + "0.0");
                    jobj.put("lng", "" + "0.0");
                    jobj.put("type", "" + "LHV");
                    jobj.put("tv_count_male_15to19_age", "" + tv_count_male_15to19_age.getText().toString());
                    jobj.put("tv_count_female_15to19_age", "" + tv_count_female_15to19_age.getText().toString());
                    jobj.put("tv_count_male_20to49_age", "" + tv_count_male_20to49_age.getText().toString());//spinner
                    jobj.put("tv_count_female_20to49_age", "" + tv_count_female_20to49_age.getText().toString());
                    jobj.put("tv_count_male_49plus_age", "" + tv_count_male_49plus_age.getText().toString());
                    jobj.put("tv_count_female_49plus_age", "" + tv_count_female_49plus_age.getText().toString());
                    jobj.put("tv_count_male_communityleaders", "" + tv_count_male_communityleaders.getText().toString());
                    jobj.put("tv_count_female_communityleaders", "" + tv_count_female_communityleaders.getText().toString());

                    jobj.put("AddedOn", "" + added_on);
                    jobj.put("Datetime", "" + datetime);
                    jobj.put("AddedBy", "" + login_useruid);


                    String ans1 = "insert into VIDEOS (video_name, record_date,metadata,added_by, is_synced,added_on,is_disable)" +
                            "values" +
                            "(" +
                            "'" + videoLink + "'," +
                            "'" + TodayDate + "'," +
                            "'" + jobj + "'," +
                            "'" + login_useruid + "'," +
                            "'0'," +
                            "'" + added_on + "'," +
                            "'0'" +
                            ")";

                    Boolean res = ls.executeNonQuery(ans1);
                    Log.d("000987", " Data: " + ans1);
                    Log.d("000987", "Query:" + res.toString());


                } catch (Exception e) {
                    alertD.dismiss();
                    Log.d("000987", "Error: " + e.getMessage());
                    Toast.makeText(getApplicationContext(), "Something wrong!", Toast.LENGTH_SHORT).show();
                } finally {
                    alertD.dismiss();

                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent i = new Intent(ctx, VideoPlay_Activity.class);
                            i.putExtra("KeyVideoLink", videoLink);
                            startActivity(i);
                        }
                    }, 1200);

                }


            }
        });


    }


    public class ADT extends BaseAdapter {

        Context ctx;
        ArrayList<String> arrayListPatient;
        LayoutInflater inflater;


        public ADT(Context ctx, ArrayList<String> arrayListPatient) {
            this.ctx = ctx;
            this.arrayListPatient = arrayListPatient;
            inflater = (LayoutInflater) ctx.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        }

        @Override
        public int getCount() {
            return arrayListPatient.size();
        }

        public Object getItem(int position) {
            return null;
        }

        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View view, ViewGroup parent) {

            ViewHolder holder;
            if (view == null) {
                holder = new ViewHolder();

                view = inflater.inflate(R.layout.custom_lv_item_video_list, null);
                holder.tvComments = (TextView) view.findViewById(R.id.tvComments);


                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();

            }
            holder.tvComments.setText(arrayListPatient.get(position));


            return view;
        }

    }

    public static class ViewHolder {

        protected TextView tvComments;
        RelativeLayout rl;
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent newIntent = new Intent(ctx, HomePage_Activity.class);
        newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(newIntent);
    }
}
