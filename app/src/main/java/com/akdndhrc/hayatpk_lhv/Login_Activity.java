package com.akdndhrc.hayatpk_lhv;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.support.design.widget.Snackbar;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.ViewCompat;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;

import net.sqlcipher.database.SQLiteDatabase;

import org.jsoup.Jsoup;

import java.io.File;
import java.io.IOException;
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
    AlertDialog alertDialog;
    Dialog dialog;
    TextView txt_app_version_name, txt_last_sync_datettime;
    public static String username, TodayDate;

    GPSTracker gps;
    double latitude;
    double longitude;
    Snackbar snackbar;
    ServiceLocation serviceLocation;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_login);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Login_Activity.class));

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());
        Log.d("000222", "Today Date : " + TodayDate);


        if (checkPermission()) {
            Log.d("000222", "All permission allowed now");

            init_Directories();


        } else {
            requestPermission();
            Log.d("000222", "Request Permission");
        }


        //TextVIew
        txt_last_sync_datettime = findViewById(R.id.txt_last_sync_datettime);
        txt_app_version_name = findViewById(R.id.txt_app_version_name);

        //Edittext
        et_username = findViewById(R.id.et_username);
        et_password = findViewById(R.id.et_password);
        /* et_username.setText("lhw1");*/
        et_password.setText("lhw1");

        //Button
        btn_Login = findViewById(R.id.btn_Login);


        PackageInfo pinfo = null;
        try {
            pinfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            int versionNumber = pinfo.versionCode;
            String versionName = pinfo.versionName;
            txt_app_version_name.setText("Version: " + versionName);
            Log.d("000222", "Ver Name : " + versionName);

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            Log.d("000222", "Ver Err:" + e.getMessage());
        }

        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_username = prefelse.getString("username", null); // getting String
            et_username.setText(shared_username);
            Log.d("000222", "Last UserName: " + shared_username);
        } catch (Exception e) {
            Log.d("000222", "Shared Err:" + e.getMessage());
        }


        /*btn_Login.performClick();
        startActivity(new Intent(ctx , HomePage_Activity.class));*/


        btn_Login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {
                startActivity(new Intent(ctx , HomePage_Activity.class));


            //    progressBar.setIndeterminateDrawable(ctx.getResources().getDrawable(R.drawable.rotate_animation));
                /*DialogCustomLoading dialogCustomLoading = new DialogCustomLoading(ctx);
                dialogCustomLoading.setCancelable(true);
                dialogCustomLoading.setCanceledOnTouchOutside(true);
                dialogCustomLoading.show();*/


              /*  ProgressDialog progressDialog = new ProgressDialog(ctx);
                progressDialog.setMessage("Please wait..");
                progressDialog.setIndeterminateDrawable(ctx.getResources().getDrawable(R.drawable.rotate_animation));

                progressDialog.show();*/

             /*  try {

                    Lister  ls = new Lister(getApplicationContext());
                    SQLiteDatabase.loadLibs(Login_Activity.this);
                    ls.createAndOpenDB(getApplicationContext().getResources().getString(R.string.database_password));

                    for (int i = 1; i < 5; i++) {


                        ls.executeNonQuery("insert into DICTIONARY (type,label) values" +
                                "(" +
                                "'" + "ReferralReason" + "'," +
                                "'" + "ReferralReason "+ i +"'" +
                                ")");


                        Toast.makeText(ctx, " Answer Saved in db.", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e1) {
                    //  Toast.makeText(ctx, "Faileed", Toast.LENGTH_SHORT).show();
                    Log.d("000999", "NA_Error:" + e1.getMessage());
                }*/

            }
        });
    }


    private void init_Directories() {

        try {

            String folder = Environment.getExternalStorageDirectory() + File.separator + "HayatPK_LHV";

            File directory = new File(folder);

            boolean success = true;
            if (!directory.exists()) {
                directory.mkdirs();
                Log.d("000222", " Video Folder Created");
            } else {
                Log.e("000222", "" + directory.getAbsolutePath());
                Log.d("000222", "Video Folder Exit");
            }
            if (success) {
                MediaScannerConnection.scanFile(this, new String[] {directory.toString()}, null, null);
                Log.d("000222", " IF Success");
            } else {
                Log.d("000222", "Else Success");
            }

        } catch (Exception e) {
            // Toast.makeText(this, "Faild to Create Folder", Toast.LENGTH_SHORT).show();
            Log.d("000222", "Failed" + e.getMessage());
        }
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

                        Log.d("000222", "All Permission Allowed");

                       /* serviceLocation = new ServiceLocation(ctx);
                        serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                        serviceLocation.callAsynchronousTask();*/

                        init_Directories();


                    } else {
                        Log.d("000222", "All Permission Not Allowed");

                    }
                }

                break;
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
                playstoreVersion = Jsoup.connect("https://play.google.com/store/apps/details?id=" + "com.akdndhrc.hayat_pk" + "&hl=en")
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

                final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "حیات ایپلیکیشن کو پلے اسٹور سے اپڈیٹ کریں", Snackbar.LENGTH_LONG);
                ViewCompat.setLayoutDirection(snackbar.getView(), ViewCompat.LAYOUT_DIRECTION_RTL);
                snackbar.show();


                snackbar.setAction("اپڈیٹ", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=com.akdndhrc.hayat_pk"));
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

        Log.d("000222", "ONResUME");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());
        Log.d("000222", "Today Date : " + TodayDate);

      /*  if (checkPermission()) {
            Log.d("000222", "All permission allowed now");
            serviceLocation = new ServiceLocation(ctx);
            serviceLocation.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            serviceLocation.callAsynchronousTask();

            init_Directories();

        } else {
            requestPermission();
            Log.d("000222", "Request Permission");
        }*/


        try {
            SharedPreferences preferences = getApplicationContext().getSharedPreferences("MyPreferences", 0); // 0 - for private mode
            SharedPreferences.Editor editor = preferences.edit();

            String last_sync_time = preferences.getString("last_sync_time", "");
            txt_last_sync_datettime.setText(last_sync_time);
            Log.d("000222", "Last_sync_time : " + last_sync_time);

        } catch (Exception e) {
            Log.d("000222", "ERRRROR : " + e.getMessage());
        }

    }


    private boolean isConnectingToInternet() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        if (networkInfo != null && networkInfo.isConnected())
            return true;
        else
            return false;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (Integer.parseInt(android.os.Build.VERSION.SDK) > 5
                && keyCode == KeyEvent.KEYCODE_BACK
                && event.getRepeatCount() == 0) {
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
    }

}
