package com.akdndhrc.hayatpk_lhv;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.location.LocationManager;
import android.media.MediaScannerConnection;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.support.design.widget.Snackbar;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.ViewCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.LHV_App.HomePage_Activity;
import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;

import org.json.JSONObject;
import org.jsoup.Jsoup;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

public class Login_Activity extends AppCompatActivity {

    Context ctx = Login_Activity.this;

    Button btn_Login;
    public String user_previlage, login_useruid, login_username;
    EditText et_username, et_password;
    public static final int RequestPermissionCodeLogin = 1;
    Dialog alertDialog;
    Dialog dialog;
    TextView txt_app_version_name, txt_last_sync_datettime;
    public static String username, TodayDate;

    double latitude;
    double longitude;
    Snackbar snackbar;
    ServiceLocation serviceLocation;
    ServiceLocation_Login serviceLocationLogin;
    static boolean btnLoginIsClicked = false;
    static boolean IsLoginSceen = false;
    String temp_gps_var = "0";
    int versionNumber;
    String versionName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_login);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Login_Activity.class));

        Log.d("000258", "ONCREATE");
        temp_gps_var = "1";

        final SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());
        Log.d("000147", "Today Date : " + TodayDate);

        IsLoginSceen = true;

        if (checkPermission()) {
            Log.d("000147", "All permission allowed now");

            serviceLocationLogin = new ServiceLocation_Login(ctx);
            serviceLocationLogin.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocationLogin.callAsynchronousTask();

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    serviceLocation = new ServiceLocation(ctx);
                    serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                    serviceLocation.callAsynchronousTask();

                }
            }, 1500);


            init_Directories();

        } else {
            requestPermission();
            Log.d("000147", "Request Permission");
        }


        //TextVIew
        txt_last_sync_datettime = findViewById(R.id.txt_last_sync_datettime);
        txt_app_version_name = findViewById(R.id.txt_app_version_name);

        //Edittext
        et_username = findViewById(R.id.et_username);
        et_password = findViewById(R.id.et_password);
        /* et_username.setText("lhw1");*/
             //   et_password.setText("co.view");

        //Button
        btn_Login = findViewById(R.id.btn_Login);


        PackageInfo pinfo = null;
        try {
            pinfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            versionNumber = pinfo.versionCode;
            versionName = pinfo.versionName;
            txt_app_version_name.setText("Version: " + versionName);
            Log.d("000147", "Ver Name : " + versionName);

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            Log.d("000147", "Ver Err:" + e.getMessage());
        }

        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_username = prefelse.getString("username", null); // getting String
            et_username.setText(shared_username);
            Log.d("000147", "Last UserName: " + shared_username);
        } catch (Exception e) {
            Log.d("000147", "Shared Err:" + e.getMessage());
        }


        btn_Login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {

            btnLoginIsClicked = true;
                IsLoginSceen = false;

                if (et_username.getText().toString().isEmpty()) {

                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Username.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_password.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Password.", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;

                }

                alertDialog = new Dialog(ctx);
                LayoutInflater layout = LayoutInflater.from(ctx);
                final View dialogView = layout.inflate(R.layout.login_dialog_loading, null);
                alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                alertDialog.setContentView(dialogView);
                alertDialog.setCanceledOnTouchOutside(false);
                alertDialog.setCancelable(false);
                alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                alertDialog.show();

                /*LayoutInflater li = LayoutInflater.from(ctx);
                View promptsView = li.inflate(R.layout.login_dialog_loading, null);

                final AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(ctx);
                alertDialogBuilder.setView(promptsView);

                alertDialog = alertDialogBuilder.create();


                // show it
                alertDialog.show();

                alertDialog.setCancelable(false);
                alertDialog.setCanceledOnTouchOutside(false);
                alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));*/

              try {

                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {

                            try {
                                checkLoginCreden(et_username.getText().toString(), et_password.getText().toString());
                            } catch (Exception e) {
                                alertDialog.dismiss();
                                Log.d("000258", "Er" + e.getMessage());
                            } finally {
                                alertDialog.dismiss();
                                Log.d("000258", "FINALLY !!!!!!!!!!!!!");
                            }
                        }

                    }, 3000);
                } catch (Exception e) {
                    Log.d("000258", "Er: " + e.getMessage());
                }

               /* try {
                    String dataToPrint="$bighw$Hayaat LHV$intro$" +
                            "$big$Bill#2019-10-10-000$intro$" +
                            "$intro$MR Number: 00-00-00-00$intro$" +
                            "Patient Name: John Doe$intro$" +
                            "DOB: 1990-01-01$intro$$intro$" +
                            "-------------------------------$intro$Item                                      Rate$intro$" +
                            "-------------------------------$intro$School Health Assessment          100$intro$" +
                            "OPD/LHV                               100$intro$-------------------------------$intro$" +
                            "Total                                      200$intro$-------------------------------$intro$$intro$" +
                            "$bigh$Thank You$intro$$intro$$intro$$intro$$intro$$intro$$intro$$intro$$cut$";

                    Intent intentPrint = new Intent();

                    intentPrint.setAction(Intent.ACTION_SEND);
                    intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
                    intentPrint.setType("text/plain");

                    startActivity(intentPrint);
                    Log.d("000258", "TRY: ");
                } catch (Exception e) {
                    Log.d("000258", "Er: " + e.getMessage());
                }*/


            }
        });
    }

    public void checkLoginCreden(String userName, String pass) {
        try {
            Lister ls = new Lister(getApplicationContext());
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("Select password, salt, uid, privilege from USERS where username = '" + userName + "' LIMIT 1");
            if (mData.length > 0) {
                String password = mData[0][0];
                String salt = mData[0][1];
                String salted = pass + salt;
                MessageDigest md = null;
                try {
                    md = MessageDigest.getInstance("SHA-1");
                    byte[] textBytes = salted.getBytes("iso-8859-1");
                    md.update(textBytes, 0, textBytes.length);
                    byte[] sha1hash = md.digest();
                    String vartodis = convertToHex(sha1hash);
                    Log.d("000258", "USER-cresalted: " + vartodis);
                    Log.d("000258", "USER-credsalt: " + salt);
                    Log.d("000258", "USER-creddb:" + password);
                    Log.d("000258", "USER-UID:" + mData[0][2]);
                    Log.d("000258", "USER-privilege:" + mData[0][3]);
                    user_previlage = mData[0][3];
                    if (vartodis.trim().equalsIgnoreCase(password.trim())) {

                        login_useruid = mData[0][2];
                        login_username = userName;
                        Log.d("000258", "LOGIN-USER-NAME:" + login_username);
                        Log.d("000258", "LOGIN-USER-UID:" + login_useruid);

                        check_login_user();

                        ////////////Save user name in shared pref
                        SharedPreferences prefw = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
                        SharedPreferences.Editor editorw = prefw.edit();
                        editorw.putString("username", userName);
                        editorw.putString("login_userid", login_useruid);

                        username = userName;
                        //  editorw.putString("password", mData[0][2]);
                        editorw.apply();
                    } else {
                        Log.d("000258", "USER CREDENTIALS FAILED");
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "Please Enter Correct Username And Password.", Snackbar.LENGTH_SHORT);
                        snackbar.setDuration(3000);
                        snackbar.show();

                    }
                } catch (Exception e) {
                    alertDialog.dismiss();
                    e.printStackTrace();
                    Log.d("000258", "FAILED" + e.getMessage());
                }
            } else {
                alertDialog.dismiss();
                Log.d("000258", "USER NOT FOUND");
            }

        } catch (Exception e) {
            alertDialog.dismiss();
            final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "Please Check Username And Password.", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(3000);
            snackbar.show();
            Log.d("000258", "Exception " + e.getMessage());

        }

    }

    private static String convertToHex(byte[] data) {
        StringBuilder buf = new StringBuilder();
        for (byte b : data) {
            int halfbyte = (b >>> 4) & 0x0F;
            int two_halfs = 0;
            do {
                buf.append((0 <= halfbyte) && (halfbyte <= 9) ? (char) ('0' + halfbyte) : (char) ('a' + (halfbyte - 10)));
                halfbyte = b & 0x0F;
            } while (two_halfs++ < 1);
        }
        return buf.toString();
    }

    private void check_login_user() {

        try {

            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            String[][] mData_logins = ls.executeReader("Select count(*) from LOGINS where uid = '" + login_useruid + "' and record_date = '" + TodayDate + "'");
            if (Integer.parseInt(mData_logins[0][0]) > 0) {
                Log.d("000258", "Login Record Date: " + mData_logins[0][0]);

                if (serviceLocationLogin.showCurrentLocation() == true) {
                    latitude = serviceLocationLogin.getLatitude();
                    longitude = serviceLocationLogin.getLongitude();
                    Log.d("000258", " IF Service latitude: " + latitude);
                    Log.d("000258", " If Service longitude: " + longitude);
                } else {
                    try {
                        ServiceLocation.doAsynchronousTask.cancel();
                        ServiceLocation_Login.doAsynchronousTask.cancel();
                    } catch (Exception e) {
                    }
                    try {
                        Lister lss = new Lister(ctx);
                        ls.createAndOpenDB();

                        String[][] mLogin_data = lss.executeReader("SELECT max(added_on),latitude, longitude,record_date,count(*) from LOGINS");

                        if (Integer.valueOf(mLogin_data[0][4]) > 0) {
                            Log.d("000258", " LHV IF User Last Latitude: " + mLogin_data[0][1]);
                            Log.d("000258", " LHV IF User Last Longitude: " + mLogin_data[0][2]);
                            Log.d("000258", " LHV IF User Last Login Date: " + mLogin_data[0][3]);

                            latitude = Double.parseDouble(mLogin_data[0][1]);
                            longitude = Double.parseDouble(mLogin_data[0][2]);

                        } else {
                            Log.d("000258", " ELSE  LHV Last Login Date!!!!!! less than 0");
                            latitude = Double.parseDouble("0.0");
                            longitude = Double.parseDouble("0.0");
                        }

                    } catch (Exception e) {
                        //Toast.makeText(ctx, "Login error !!", Toast.LENGTH_SHORT).show();
                        Log.d("000258", "LHV Read Login Error Catch: " + e.getMessage());
                    }
                }

                final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "User Logged In Successfully.", Snackbar.LENGTH_SHORT);
                snackbar.setDuration(1000);
                snackbar.show();

                temp_gps_var = "0";

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent1 = new Intent(ctx, HomePage_Activity.class);
                        intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent1.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        intent1.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent1);
                    }
                }, 1000);


                Log.d("000258", "IF LHV LOGIN");
            } else {

                insert_logins_db();

                Log.d("000258", "ELSE LHV LOGIN");
            }

        } catch (Exception e) {
            Log.d("000258", "Check Login Err:  " + e.getMessage());
        }

    }

    private void insert_logins_db() {
        try {


            if (serviceLocationLogin.showCurrentLocation() == true) {
                latitude = serviceLocationLogin.getLatitude();
                longitude = serviceLocationLogin.getLongitude();
                Log.d("000258", " IF Service latitude: " + latitude);
                Log.d("000258", " If Service longitude: " + longitude);
            } else {
                try {
                    ServiceLocation.doAsynchronousTask.cancel();
                } catch (Exception e) {
                }
                try {
                    Lister ls = new Lister(ctx);
                    ls.createAndOpenDB();

                    String[][] mLogin_data = ls.executeReader("SELECT max(added_on),latitude, longitude,record_date,count(*) from LOGINS");

                    if (Integer.valueOf(mLogin_data[0][4]) > 0) {
                        Log.d("000258", " IF User Last Latitude: " + mLogin_data[0][1]);
                        Log.d("000258", " IF User Last Longitude: " + mLogin_data[0][2]);
                        Log.d("000258", " IF User Last Login Date: " + mLogin_data[0][3]);

                        latitude = Double.parseDouble(mLogin_data[0][1]);
                        longitude = Double.parseDouble(mLogin_data[0][2]);

                        Toast.makeText(ctx, "Data GPS", Toast.LENGTH_SHORT).show();

                    } else {
                        Log.d("000258", " ELSE  Last Login Date");
                        latitude = Double.parseDouble("0.0");
                        longitude = Double.parseDouble("0.0");

                        Toast.makeText(ctx, "Not Data GPS", Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    Toast.makeText(ctx, "Login error", Toast.LENGTH_SHORT).show();
                    Log.d("000258", "Read Login Error Catch: " + e.getMessage());
                }
            }

            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            JSONObject jobj = new JSONObject();
            jobj.put("version_name", "" + versionName);
            jobj.put("version_number", "" + versionNumber);

            String ans1 = "insert into LOGINS (uid, latitude, longitude,record_date, metadata, added_on)" +
                    "values" +
                    "(" +
                    "'" + login_useruid + "'," +
                    "'" + String.valueOf(latitude) + "'," +
                    "'" + String.valueOf(longitude) + "'," +
                    "'" + TodayDate + "'," +
                    "'" + jobj.toString() + "'," +
                    "'" + System.currentTimeMillis() + "'" +
                    ")";

            Boolean res = ls.executeNonQuery(ans1);
            Log.d("000258", "Data: " + ans1);
            Log.d("000258", "Query: " + res.toString());


            final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "User Logged In Successfully.", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(2000);
            snackbar.show();

            temp_gps_var = "0";

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    Intent intent1 = new Intent(ctx, HomePage_Activity.class);
                    intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent1.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    intent1.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent1);
                }
            }, 1000);

            //  Toast.makeText(getApplicationContext(),String.valueOf(res)+String.valueOf(ans1),Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.d("000258", "Err: " + e.getMessage());
            //Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void init_Directories() {

        try {

            String folder = Environment.getExternalStorageDirectory() + File.separator + "HayatPK_LHV" + File.separator + "Videos";

            File directory = new File(folder);

            boolean success = true;
            if (!directory.exists()) {
                directory.mkdirs();
                Log.d("000147", " Video Folder Created");
            } else {
                Log.e("000147", "" + directory.getAbsolutePath());
                Log.d("000147", "Video Folder Exit");
            }
            if (success) {
                MediaScannerConnection.scanFile(this, new String[]{directory.toString()}, null, null);
                Log.d("000147", " IF Success");
            } else {
                Log.d("000147", "Else Success");
            }

        } catch (Exception e) {
            // Toast.makeText(this, "Faild to Create Folder", Toast.LENGTH_SHORT).show();
            Log.d("000147", "Failed" + e.getMessage());
        }
    }


    public boolean checkPermission() {


        //  int FirstPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), SEND_SMS);
        int SecondPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), READ_EXTERNAL_STORAGE);
        //  int ThirdPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), RECEIVE_SMS);
        //  int ForthPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), WRITE_SYNC_SETTINGS);
        int FifthPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), WRITE_EXTERNAL_STORAGE);
        // int SixthPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), CALL_PHONE);
        int SixthPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), CAMERA);
        int SeventhPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), ACCESS_FINE_LOCATION);
        //int EigthPermissionResult = ContextCompat.checkSelfPermission(getApplicationContext(), READ_PHONE_STATE);

        return
                SecondPermissionResult == PackageManager.PERMISSION_GRANTED &&
                        // ThirdPermissionResult == PackageManager.PERMISSION_GRANTED &&
                        //ForthPermissionResult == PackageManager.PERMISSION_GRANTED &&
                        FifthPermissionResult == PackageManager.PERMISSION_GRANTED &&
                        SixthPermissionResult == PackageManager.PERMISSION_GRANTED &&
                        SeventhPermissionResult == PackageManager.PERMISSION_GRANTED;
        //EigthPermissionResult == PackageManager.PERMISSION_GRANTED;

    }

    private void requestPermission() {


        ActivityCompat.requestPermissions(Login_Activity.this, new String[]
                {
                        // SEND_SMS,READ_PHONE_STATE,WRITE_SYNC_SETTINGS
                        WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE, CAMERA, ACCESS_FINE_LOCATION
                }, RequestPermissionCodeLogin);

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        switch (requestCode) {

            case RequestPermissionCodeLogin:

                if (grantResults.length > 0) {

                    boolean WriteEXtPermission = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                    boolean ReadExtPermission = grantResults[1] == PackageManager.PERMISSION_GRANTED;
                    boolean CameraPermission = grantResults[2] == PackageManager.PERMISSION_GRANTED;
                    boolean LocationStatePermission = grantResults[3] == PackageManager.PERMISSION_GRANTED;
                    //  boolean RecvMSGPermission = grantResults[1] == PackageManager.PERMISSION_GRANTED;
                    // boolean ReadPhoneStatePermission = grantResults[2] == PackageManager.PERMISSION_GRANTED;
                    //  boolean WritesyncPermission = grantResults[3] == PackageManager.PERMISSION_GRANTED;
                    //  boolean CallPhoneStatePermission = grantResults[5] == PackageManager.PERMISSION_GRANTED;
                    // boolean SendSMSStatePermission = grantResults[7] == PackageManager.PERMISSION_GRANTED;

                    if (WriteEXtPermission && ReadExtPermission && CameraPermission && LocationStatePermission) {


                        Log.d("000147", "All Permission Allowed");

                        serviceLocationLogin = new ServiceLocation_Login(ctx);
                        serviceLocationLogin.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                        serviceLocationLogin.callAsynchronousTask();

                        init_Directories();


                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                serviceLocation = new ServiceLocation(ctx);
                                serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                                serviceLocation.callAsynchronousTask();
                            }
                        }, 1500);


                    } else {
                        Log.d("000147", "All Permission Not Allowed");
                        serviceLocationLogin = new ServiceLocation_Login(ctx);
                        serviceLocationLogin.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                        serviceLocationLogin.callAsynchronousTask();


                        init_Directories();

                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                serviceLocation = new ServiceLocation(ctx);
                                serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                                serviceLocation.callAsynchronousTask();
                            }
                        }, 1500);

                    }
                }

                break;
        }
    }


    public void GooglePlayStoreUpdate() {
        PackageManager packageManager = this.getPackageManager();
        PackageInfo packageInfo = null;
        try {
            packageInfo = packageManager.getPackageInfo(getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String currentVersion = packageInfo.versionName;
        new ForceUpdateAsync(currentVersion, Login_Activity.this).execute();
    }

    public class ForceUpdateAsync extends AsyncTask<String, String, String> {

        private String playstoreVersion;
        private String currentVersion;
        private Context context;

        public ForceUpdateAsync(String currentVersion, Context context) {
            this.currentVersion = currentVersion;
            this.context = context;
        }

        @Override
        protected String doInBackground(String... params) {

            try {
                playstoreVersion = Jsoup.connect("https://play.google.com/store/apps/details?id=" + "com.akdndhrc.hayatpk_lhv" + "&hl=en")
                        .timeout(30000)
                        .userAgent("Mozilla/5.0 (Windows; U; WindowsNT 5.1; en-US; rv1.8.1.6) Gecko/20070725 Firefox/2.0.0.6")
                        .referrer("http://www.google.com")
                        .get()
                        .select("div.hAyfc:nth-child(4) > span > div:nth-child(1) > span:nth-child(1)")
                        .first()
                        .ownText();

                Log.d("123456", "playstore version " + playstoreVersion);
                Log.d("123456", "current version " + currentVersion);

            } catch (IOException e) {
                e.printStackTrace();

            }
            return "";
        }

        @Override
        protected void onPostExecute(String string) {
            if (currentVersion.equalsIgnoreCase(playstoreVersion)) {
            } else {
                //Toast.makeText(context, "برائے مہربانی ایپلیکیشن کو پلے اسٹور سے اپ ڈیٹ کریں", Toast.LENGTH_SHORT).show();

                final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "Please Update Hayat App from Play Store.", Snackbar.LENGTH_LONG);
                ViewCompat.setLayoutDirection(snackbar.getView(), ViewCompat.LAYOUT_DIRECTION_LTR);
                snackbar.show();


                snackbar.setAction("Update", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=com.akdndhrc.hayatpk_lhv"));
                        startActivity(intent);

//                        Intent intent = new Intent(ctx,UpdateScreen_Activity.class);
//                        startActivity(intent);
                    }
                });

                snackbar.setActionTextColor(ctx.getResources().getColor(R.color.pink_color));

            }

            super.onPostExecute(string);
        }

    }

    @Override
    protected void onResume() {
        super.onResume();

        if (temp_gps_var.equalsIgnoreCase("0")) {
            Log.d("000258", "ONRESUME");

            SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
            Calendar c = Calendar.getInstance();
            TodayDate = dates.format(c.getTime());
            Log.d("000258", "Today Date : " + TodayDate);

            if (checkPermission()) {
                Log.d("000258", "All permission allowed now");
                serviceLocationLogin = new ServiceLocation_Login(ctx);
                serviceLocationLogin.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                serviceLocationLogin.callAsynchronousTask();

                init_Directories();

            } else {
                requestPermission();
                Log.d("000258", "Request Permission");
            }
            Log.d("000258", "ONRESUME IFFFF");
        } else {
            Log.d("000258", "ONRESUME ELSEEEEE");
        }

      /*  try {
            SharedPreferences preferences = getApplicationContext().getSharedPreferences("MyPreferences", 0); // 0 - for private mode
            SharedPreferences.Editor editor = preferences.edit();

            String last_sync_time = preferences.getString("last_sync_time", "");
            txt_last_sync_datettime.setText(last_sync_time);
            Log.d("000258", "Last_sync_time : " + last_sync_time);

        } catch (Exception e) {
            Log.d("000258", "ERRRROR : " + e.getMessage());
        }*/

    }


    private boolean isConnectingToInternet() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isConnected();
    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (Integer.parseInt(android.os.Build.VERSION.SDK) > 5 && keyCode == KeyEvent.KEYCODE_BACK && event.getRepeatCount() == 0) {
            Log.d("000777", "onKeyDown Called");
            onBackPressed();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }


    @Override
    public void onBackPressed() {
        Log.d("000777", "onBackPressed Called");
        finishAffinity();
        temp_gps_var = "0";
    }

}
