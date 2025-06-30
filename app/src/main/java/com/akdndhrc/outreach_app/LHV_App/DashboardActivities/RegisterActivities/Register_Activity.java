package com.akdndhrc.outreach_app.LHV_App.DashboardActivities.RegisterActivities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;

import com.google.android.material.snackbar.Snackbar;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;


import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class Register_Activity extends Activity {

    Context ctx = Register_Activity.this;

    EditText et_registerName, et_registerDOB, et_registerAge, et_registerPhoneNumber, et_registerCNICNumber, et_registerMRNumber;
    Spinner spGender, spUnit, spArea;
    Button btn_submit;
    Switch switch_qrcode;
    ImageView iv_home;


    String member_uid, TodayDate, login_useruid, qr_code_text;
    private int mYear, mMonth, mDay;
    String selected_month, selected_day, selected_year = "null";
    int age;
   /* double latitude;
    double longitude;
   ServiceLocation serviceLocation;*/

    public static String var_registerform = "0";

    boolean isDateSelectedFromCal = false;
    String mrNumber = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Register_Activity.class));

        Register_QRCode_Activity.switch_qr_code_values = "0";
        var_registerform = "0";

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;
            // Log.d("reg", "USER UID: " + login_useruid);

        } catch (Exception e) {
            Log.d("reg", "Shared Err:" + e.getMessage());
        }


      /*  try {
            serviceLocation = new ServiceLocation(ctx);
            serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocation.callAsynchronousTask();
        } catch (Exception e) {
            Log.d("reg", "GPS Service Err:  " + e.getMessage());
        }*/


        //ImageView
        iv_home = findViewById(R.id.iv_home);

        //EditText
        et_registerName = findViewById(R.id.register_Name);
        et_registerDOB = findViewById(R.id.register_DOB);
        et_registerAge = findViewById(R.id.register_Age);
        et_registerPhoneNumber = findViewById(R.id.register_PhoneNumber);
        et_registerCNICNumber = findViewById(R.id.register_CNICNumber);
        et_registerMRNumber = findViewById(R.id.register_MRNumber);

        //Spinner
        spGender = findViewById(R.id.spGender);
        spUnit = findViewById(R.id.spUnit);
        spArea = findViewById(R.id.spArea);


        spUnit.setEnabled(true);
        spArea.setEnabled(false);

        //Button
        btn_submit = findViewById(R.id.btn_submit);

        //Switch
        switch_qrcode = findViewById(R.id.switch_qrcode);


        spinner_data();


        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });

        switch_qrcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(ctx, Register_QRCode_Activity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.putExtra("class_id", "0");
                startActivity(intent);
            }
        });

        //Edit Person CNIC
        et_registerCNICNumber.addTextChangedListener(new TextWatcher() {
            int prev = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                prev = et_registerCNICNumber.getText().toString().length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
                if ((prev < length) && (length == 5 || length == 13)) {
                    String data = et_registerCNICNumber.getText().toString();
                    et_registerCNICNumber.setText(data + "-");
                    et_registerCNICNumber.setSelection(length + 1);
                }
            }
        });


        //Edit Person CNIC
        et_registerMRNumber.addTextChangedListener(new TextWatcher() {
            int prev = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                prev = et_registerMRNumber.getText().toString().length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
                if ((prev < length) && (length == 3 || length == 6 || length == 10)) {
                    String data = et_registerMRNumber.getText().toString();
                    et_registerMRNumber.setText(data + "-");
                    et_registerMRNumber.setSelection(length + 1);
                }
            }
        });

        et_registerDOB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_RegisterDOB();
            }
        });


        ////Mobile Number
        et_registerPhoneNumber.addTextChangedListener(new TextWatcher() {
            int previous = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                previous = et_registerPhoneNumber.getText().toString().length();
                Log.d("000987", "LENGTH" + previous);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
                Log.d("000987", "lenght" + length);

                if ((previous < length) && (length == 4)) {
                    String data = et_registerPhoneNumber.getText().toString();
                    et_registerPhoneNumber.setText(data + "-");
                    et_registerPhoneNumber.setSelection(length + 1);
                }
            }
        });

        ////Register Age

        et_registerAge.addTextChangedListener(new TextWatcher() {
            int pre = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                pre = et_registerAge.getText().toString().length();
                Log.d("000987", "PREVIOUS LENGTH:" + pre);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {


              /*  if ( isDateSelectedFromCal== true)
                {
                    Log.d("000987", "NO ACTION PER");
                    Log.d("000987", "NO ACTION PER" +count);
                    Log.d("000987", "NO ACTION PER" +start);
                    Log.d("000987", "NO ACTION PER" +before);
                    Log.d("000987", "NO ACTION PER" +s);
                }
                else {
                    find_dob();
                    Log.d("000987", " ACTION PER");

                }*/
            }

            @Override
            public void afterTextChanged(Editable s) {

                int length = s.length();
                //Log.d("000987", "AFTER TEXT LENGTH:" + length);

                if (isDateSelectedFromCal == true) {
                    //  Log.d("000987", "NO ACTION PER");
                    if (pre < length) {
                        //    Log.d("000987", "IFF");
                        isDateSelectedFromCal = false;
                    } else {
                        find_dob();
                        //  Log.d("000987", "ELSE");
                    }

                } else {
                    find_dob();
                    //Log.d("000987", " ACTION PER");

                }

            }
        });


        //////// Buttton
        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                saveForm(v);
            }
        });

    }

    private void saveForm(View v) {
        if (et_registerName.getText().toString().isEmpty()) {
            final Snackbar snackbar = Snackbar.make(v, "Please Enter Name", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (et_registerDOB.getText().toString().isEmpty()) {
            final Snackbar snackbar = Snackbar.make(v, "Please Select Date of Birth", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (spGender.getSelectedItemPosition() == 0) {
            final Snackbar snackbar = Snackbar.make(v, "Please Select Gender", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        /*if (et_registerMRNumber.getText().toString().length() > 0) {
            if (et_registerMRNumber.getText().toString().length() < 9) {
                final Snackbar snackbar = Snackbar.make(v, "Please Enter a valid MR Number", Snackbar.LENGTH_SHORT);
                snackbar.setDuration(2000);
                snackbar.show();
                return;
            }
        }*/

        if (et_registerCNICNumber.getText().toString().length() > 0) {
            if (et_registerCNICNumber.getText().toString().length() < 15) {
                final Snackbar snackbar = Snackbar.make(v, "Please Enter a valid CNIC Number", Snackbar.LENGTH_SHORT);
                snackbar.setDuration(2000);
                snackbar.show();
                return;
            }
        }


        if (et_registerPhoneNumber.getText().toString().length() > 0) {
            if (et_registerPhoneNumber.getText().toString().length() < 12) {
                final Snackbar snackbar = Snackbar.make(v, "Please Enter a valid Phone Number", Snackbar.LENGTH_SHORT);
                snackbar.setDuration(2000);
                snackbar.show();
                return;
            }
        } else {
            Log.d("000987", "ELSE Mobile NUMBER");
        }


        if (spUnit.getSelectedItemPosition() == 0) {
            final Snackbar snackbar = Snackbar.make(v, "Please Select Unit", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

        if (spArea.getSelectedItemPosition() == 0) {
            final Snackbar snackbar = Snackbar.make(v, "Please Select Area", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();
            return;
        }

              /*  if (serviceLocation.showCurrentLocation() == true) {
                    latitude = serviceLocation.getLatitude();
                    longitude = serviceLocation.getLongitude();
                    Log.d("reg", " latitude: " + latitude);
                    Log.d("reg", " longitude: " + longitude);
                } else {

                    serviceLocation.doAsynchronousTask.cancel();
                    try {
                        Lister ls = new Lister(ctx);
                        ls.createAndOpenDB();

                        String[][] mData = ls.executeReader("SELECT max(added_on),metadata,count(*) from REGISTRATION");

                        if (Integer.parseInt(mData[0][2]) > 0) {
                            JSONObject jsonObject = new JSONObject(mData[0][1]);
                            Log.d("reg", "  Last Latitude: " + jsonObject.getString("lat"));
                            Log.d("reg", "  Last Longitude: " + jsonObject.getString("lng"));

                            latitude = Double.parseDouble(jsonObject.getString("lat"));
                            longitude = Double.parseDouble(jsonObject.getString("lng"));

                            Toast.makeText(ctx, "Data GPS", Toast.LENGTH_SHORT).show();
                        } else {
                            latitude = Double.parseDouble("0.0");
                            longitude = Double.parseDouble("0.0");
                            Toast.makeText(ctx, "Not Data GPS", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {

                        Log.d("reg", "Read OPD Error Catch: " + e.getMessage());
                    }
                }*/

        try {
            Lister ls = new Lister(Register_Activity.this);
            ls.createAndOpenDB();
            member_uid = UUID.randomUUID().toString().replace("-", "");

            SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Calendar c = Calendar.getInstance();
            final String datetime = dates.format(c.getTime());

            if (Register_QRCode_Activity.switch_qr_code_values.equalsIgnoreCase("1")) {

                SharedPreferences settings = getSharedPreferences("shared_QR_Value", MODE_PRIVATE);
                SharedPreferences.Editor editor = settings.edit();
                // Reading from SharedPreferences
                qr_code_text = settings.getString("qr_code", "");
                editor.apply();
                Log.d("000987", "IF: " + qr_code_text);

            } else {
                qr_code_text = "none";
                Log.d("000987", "ELSE: " + qr_code_text);
            }


           /* // Get the MR number from the EditText field
            String mrNumber = et_registerMRNumber.getText().toString();

                // Check if the MR number is not null and not empty
            if (mrNumber != null && !mrNumber.isEmpty()) {
                // Define the query to count the number of entries with the given MR number
                String query = "SELECT COUNT(*) FROM REGISTRATION WHERE mr_no = ?";

                // Execute the query with the MR number as a parameter
                String[][] mData = ls.executeReader(query, new String[]{mrNumber});

                // Check if the query returned any results
                if (mData.length > 0 && mData[0][0] != null) {
                    // Convert the count to an integer
                    int count = Integer.parseInt(mData[0][0]);

                    if (count > 0) {
                        // MR number already exists
                        Log.d("Query Result", "MR Number already exists: " + mrNumber);
                        // Show a message to the user (optional)
                        final Snackbar snackbar = Snackbar.make(v, "MR Number already exists", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(2000);
                        snackbar.show();
                        return;
                    } else {
                        // MR number does not exist, proceed with further logic
                        Log.d("Query Result", "MR Number does not exist: " + mrNumber);
                        // You can proceed with the registration logic here
                    }
                } else {
                    Log.e("Query Error", "Error fetching result or no data.");
                }
            } else {
                // MR number input is empty or invalid
                Log.e("Input Error", "Please enter a valid MR Number.");
                Toast.makeText(ctx, "Please enter a valid MR Number.", Toast.LENGTH_SHORT).show();
            }*/


            String added_on = String.valueOf(System.currentTimeMillis());


            JSONObject jobj = new JSONObject();
            jobj.put("lat", "" + "0.0");
            jobj.put("lng", "" + "0.0");
            jobj.put("MemberUID", "" + member_uid);
            jobj.put("MRNumber", "" + "");
            jobj.put("Name", "" + et_registerName.getText().toString());
            jobj.put("DOB", "" + et_registerDOB.getText().toString());
            jobj.put("Age", "" + et_registerAge.getText().toString());
            jobj.put("CNICNumber", "" + et_registerCNICNumber.getText().toString());
            jobj.put("PhoneNumber", "" + et_registerPhoneNumber.getText().toString());
            jobj.put("QRCode", "" + qr_code_text);
            jobj.put("Gender", "" + String.valueOf(spGender.getSelectedItem()));
            jobj.put("Gender_pos", "" + String.valueOf(spGender.getSelectedItemPosition() - 1));
            jobj.put("Unit", "" + String.valueOf(spUnit.getSelectedItem()));
            jobj.put("Unit_pos", "" + String.valueOf(spUnit.getSelectedItemPosition() - 1));
            jobj.put("Area", "" + String.valueOf(spArea.getSelectedItem()));
            jobj.put("Area_pos", "" + String.valueOf(spArea.getSelectedItemPosition() - 1));
            jobj.put("Datetime", "" + datetime);
            jobj.put("AddedOn", "" + added_on);
            jobj.put("AddedBy", "" + login_useruid);


            String[][] mData_manualId = ls.executeReader("SELECT substr('000' || (SELECT count(*)+1 FROM REGISTRATION), -3, 3)");
            //Log.d("000987", "Manual ID:  " + mData_manualId[0][0]);

            String manual_Id = TodayDate + "-" + mData_manualId[0][0];

            String ans1 = "insert into REGISTRATION (member_uid, manual_id, mr_no, name, cnic_number, phone_number, dob, age, gender, metadata, bio_code, qr_code,unit_id,area_id,record_date,added_by,is_synced,added_on,is_disable)" +
                    "values" +
                    "(" +
                    "'" + member_uid + "'," +
                    "('" + TodayDate + "' || '-' || substr('000' || (SELECT count(*)+1 FROM REGISTRATION WHERE manual_id LIKE '" + TodayDate + "%'), -3, 3)) ," +
                    //"('" + TodayDate + "' || '-' || substr('000' || (SELECT count(*)+1 FROM REGISTRATION WHERE manual_id LIKE '" + TodayDate + "%'), -3, 3)) ," +
                    "'0'," +
                    "'" + et_registerName.getText().toString() + "'," +
                    "'" + et_registerCNICNumber.getText().toString() + "'," +
                    "'" + et_registerPhoneNumber.getText().toString() + "'," +
                    "'" + et_registerDOB.getText().toString() + "'," +
                    "'" + et_registerAge.getText().toString() + "'," +
                    "'" + String.valueOf(spGender.getSelectedItemPosition() - 1) + "'," +
                    "'" + jobj + "'," +
                    "'" + "bio_code" + "'," +
                    "'" + qr_code_text + "'," +
                    "(SELECT uid FROM LOC_UNIT WHERE name = '" + String.valueOf(spUnit.getSelectedItem()) + "' LIMIT 1)," +
                    "(SELECT uid FROM LOC_AREA WHERE name = '" + String.valueOf(spArea.getSelectedItem()) + "' LIMIT 1)," +
                    "'" + TodayDate + "'," +
                    "'" + login_useruid + "'," +
                    "'0'," +
                    "'" + added_on + "'," +
                    "'0'" +
                    ")";

            Boolean res = ls.executeNonQuery(ans1);
            //Log.d("000987", "Query: " + ans1);
            //Log.d("000987", "Register Data: " + res.toString());


            if (res.toString().equalsIgnoreCase("true")) {

                btn_submit.setVisibility(View.GONE);
                final Snackbar snackbar = Snackbar.make(v, "Profile created successfully", Snackbar.LENGTH_SHORT);
                View mySbView = snackbar.getView();
                mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                TextView textView = mySbView.findViewById(com.google.android.material.R.id.snackbar_text);
                textView.setTextColor(Color.WHITE);
                textView.setTextSize(15);
                textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_check_black_24dp, 0);
                textView.setCompoundDrawablePadding(10);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    textView.setCompoundDrawableTintList(ctx.getResources().getColorStateList(R.color.green_color));
                }
                snackbar.setDuration(2000);
                snackbar.show();

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent = new Intent(ctx, HomePage_Activity.class);
                        startActivity(intent);
                        Register_QRCode_Activity.switch_qr_code_values = "0";
                        var_registerform = "1";
                    }
                }, 1200);
            } else {
                btn_submit.setVisibility(View.VISIBLE);
                final Snackbar snackbar = Snackbar.make(v, "Something wrong", Snackbar.LENGTH_SHORT);
                View mySbView = snackbar.getView();
                mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                TextView textView = mySbView.findViewById(com.google.android.material.R.id.snackbar_text);
                textView.setTextColor(Color.WHITE);
                textView.setTextSize(15);
                textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_close_black_24dp, 0);
                textView.setCompoundDrawablePadding(10);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    textView.setCompoundDrawableTintList(ctx.getResources().getColorStateList(R.color.hp_listview_textview_redcolor));
                }
                snackbar.setDuration(2000);
                snackbar.show();
            }

            ls.closeDB();

        } catch (Exception e) {
            Log.d("000987", "Register Err: " + e.getMessage());
        }
    }

    private void find_dob() {
        try {

            final Calendar c = Calendar.getInstance();
            int current_year = c.get(Calendar.YEAR);

            int dob = current_year - Integer.parseInt(et_registerAge.getText().toString());

            et_registerDOB.setText(dob + "-" + "07" + "-" + "01");
            //Log.d("000123", "Current Year: " + current_year);
            //Log.d("000123", "dob: " + dob);
        } catch (Exception e) {
            et_registerDOB.getText().clear();
            Log.d("000123", "Register Age Err: " + e.getMessage());
        }
    }

    private void spinner_data() {

     /*   // Creating ArrayAdapter using the string array and default spinner layout
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.mobile_manufacturers, android.R.layout.simple_spinner_item);
        // Specify layout to be used when list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // Applying the adapter to our spinner
        spinner_search.setAdapter(adapter);

      /*  spinner_search.setAdapter(
                new NothingSelectedSpinnerAdapter(
                        adapter,
                        R.layout.sp_title_gender,
                        // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                        this));*/
      /*  spinner_search.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                Toast.makeText(ctx, ""+spinner_search.getSelectedItem(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }

        });*/

        ///////////////////////Select Gender ////////////////////////////////////
        try {

            //  Utils.setSpinnerGender(ctx, spGender);
            final ArrayAdapter<CharSequence> adptr_gender = ArrayAdapter.createFromResource(this, R.array.array_gender, android.R.layout.simple_spinner_item);
            adptr_gender.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            spGender.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_gender,
                            R.layout.sp_title_gender,
                            // R.layout.contact_spinner_nothing_selected_dropdown, // Optional
                            this));
            spGender.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000987", "Error Gender:  " + e.getMessage());
        }


        ///////////////////////Select Union Council //////////////////////////////////////
        try {

            Utils.setSpinnerUnit(getApplicationContext(), spUnit);
            spUnit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    try {
                        Lister ls = new Lister(getApplicationContext());
                        ls.createAndOpenDB();

                        String selUC = String.valueOf(spUnit.getSelectedItem());
                        String[][] mData_area = ls.executeReader("SELECT name FROM LOC_Area WHERE unit_id = ( SELECT uid FROM LOC_UNIT WHERE name = '" + selUC + "')");
                        if (mData_area == null) {

                        } else {
                            Utils.setSpinnerArea(Register_Activity.this, spArea, mData_area);
                            spArea.setEnabled(true);
                        }

                    } catch (Exception e) {
                        Log.d("000987", "Catch Unit:  " + e.getMessage());
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }

            });
        } catch (Exception e) {
            Log.d("000987", "Error Unit:  " + e.getMessage());
        }


        ///////////////////////Select Villagesssss ////////////////////////////////////
        try {

            Utils.setSpinnerAllArea(ctx, spArea);
            spArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000987", "Error Area:  " + e.getMessage());
        }

    }


    public void Dialog_RegisterDOB() {


        final Calendar c = Calendar.getInstance();
        mYear = c.get(Calendar.YEAR);
        mMonth = c.get(Calendar.MONTH);
        mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(Register_Activity.this, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {

                        if (monthOfYear <= 8) {

                            selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("000987", "IF Selected Month: " + selected_month);

                        } else {
                            selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("000987", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                            selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("000987", "IF Selected Day: " + selected_day);

                        } else {
                            selected_day = String.valueOf(dayOfMonth);
                            Log.d("000987", "ELSE Selected Day: " + selected_day);
                        }
                        selected_year = String.valueOf(year);
                        Log.d("000987", "Selected Year: " + selected_year);

                        isDateSelectedFromCal = true;
                        et_registerDOB.setText(selected_year + "-" + selected_month + "-" + selected_day);
                        Log.d("000987", "register DOB: " + et_registerDOB.getText().toString());

                        //////////// Calculate Age
                        Calendar dob = Calendar.getInstance();
                        Calendar today = Calendar.getInstance();
                        dob.set(year, monthOfYear, dayOfMonth);
                        age = today.get(Calendar.YEAR) - year;
                        Log.d("000987", " Age: " + age);

                        Integer ageInt = new Integer(age);
                        String ageS = ageInt.toString();
                        et_registerAge.setText(ageS);

                        Log.d("000987", "register Age: " + et_registerAge.getText().toString());


                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();


    }

    @Override
    protected void onResume() {
        super.onResume();

        Log.d("000987", "ONRESUME ");
        if (Register_QRCode_Activity.switch_qr_code_values.equalsIgnoreCase("1")) {
            switch_qrcode.setChecked(true);
            switch_qrcode.setEnabled(false);
            Log.d("000987", "QR IF !!!!!!!!!");
        } else {
            Log.d("000987", " QR ELSE !!!!!!!!!!!!!");
            switch_qrcode.setChecked(false);
        }


        generateMRCode();
    }

    private void generateMRCode() {


        Lister ls = new Lister(ctx);
        ls.createAndOpenDB();


        try {
            String day;
            String month;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                java.time.LocalDate currentDate = java.time.LocalDate.now();
                month = currentDate.format(java.time.format.DateTimeFormatter.ofPattern("MM"));
                day = currentDate.format(java.time.format.DateTimeFormatter.ofPattern("dd"));
            } else {
                Calendar calendar = Calendar.getInstance();
                day = new SimpleDateFormat("dd", Locale.getDefault()).format(calendar.getTime());
                month = new SimpleDateFormat("MM", Locale.getDefault()).format(calendar.getTime());
            }

           /* String currentPrefix = month + "-" + day;
            Log.d("000123", "currentPrefix: " + currentPrefix);

            String[][] lastCount = ls.executeReader("SELECT substr('000' || (SELECT count(*)+1 FROM REGISTRATION), -3, 3)");
            Log.d("000123", "Query: " + lastCount[0][0]);

            mrNumber =  lastCount[0][0] + "-" + currentPrefix;
            Log.d("000123", "Result: " + mrNumber);
            et_registerMRNumber.setText(mrNumber);*/

        } catch (Exception e) {
            Log.d("000123", "Catch:  " + e.getMessage());
            Toast.makeText(ctx, e.getMessage(), Toast.LENGTH_SHORT).show();

        }
    }

    @Override
    public void onBackPressed() {

        Register_QRCode_Activity.switch_qr_code_values = "0";
        var_registerform = "0";
        finish();

        super.onBackPressed();
    }
}
