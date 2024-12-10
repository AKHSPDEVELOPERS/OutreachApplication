package com.akdndhrc.outreach_app;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaScannerConnection;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.Settings;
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

import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.READ_PHONE_STATE;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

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

    /* double latitude;
     double longitude;*/
    Snackbar snackbar;
    /*ServiceLocation serviceLocation;
    ServiceLocation_Login serviceLocationLogin;*/
    static boolean btnLoginIsClicked = false;
    static boolean IsLoginSceen = false;
    String temp_gps_var = "0";
    int versionNumber;
    String versionName;

    private static final int REQUEST_CODE_STORAGE_PERMISSION = 100; // For WRITE_EXTERNAL_STORAGE and READ_EXTERNAL_STORAGE
    private static final int REQUEST_CODE_MANAGE_STORAGE_PERMISSION = 101; // For MANAGE_EXTERNAL_STORAGE

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_login);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Login_Activity.class));

        temp_gps_var = "1";

        final SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());
        //Log.d("000147", "Today Date : " + TodayDate);

        IsLoginSceen = true;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {

            Log.d("000123", "Android > 11");

            if (!Environment.isExternalStorageManager()) {
                Log.d("000123", "111111111111");
                requestFileManagementPermission();
            } else {
                Log.d("000123", "2222222222");

                if (checkPermission()) {
                    Log.d("000123", "33333333");

                    createFolderInInternalStorage();
                } else {
                    Log.d("000123", "4444444444");

                    requestPermission();
                }
            }
        } else {
            // Handle for Android < 11, as MANAGE_EXTERNAL_STORAGE is not required
            Log.d("000123", "Android < 11");

            if (checkPermission()) {
                Log.d("000123", "5555555");

                createFolderInInternalStorage();
            } else {
                Log.d("000123", "666666666666");

                requestPermission();
            }
        }


        //createFolderInInternalStorage();

        //TextVIew
        txt_last_sync_datettime = findViewById(R.id.txt_last_sync_datettime);
        txt_app_version_name = findViewById(R.id.txt_app_version_name);

        //Edittext
        et_username = findViewById(R.id.et_username);
        et_password = findViewById(R.id.et_password);


        //et_username.setText("admin");
        //et_password.setText("admin");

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
            // Log.d("000147", "Last UserName: " + shared_username);
        } catch (Exception e) {
            Log.d("000147", "Shared Err:" + e.getMessage());
        }


        btn_Login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {

                if (checkPermission()) {
                    createFolderInInternalStorage();
                } else {
                    requestPermission();
                }


                btnLoginIsClicked = true;
                IsLoginSceen = false;

                if (et_username.getText().toString().isEmpty()) {

                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Username", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (et_password.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Password", Snackbar.LENGTH_SHORT);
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
                            }
                        }

                    }, 3000);
                } catch (Exception e) {
                    Log.d("000258", "Er: " + e.getMessage());
                }
            }
        });
    }

    private void requestFileManagementPermission() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
        intent.setData(Uri.parse("package:" + getApplicationContext().getPackageName()));
        startActivity(intent);
    }


    public void createFolderInInternalStorage() {

        try {
            // Get the root directory of the internal storage
            File rootDirectory = Environment.getExternalStorageDirectory();
            Log.d("000147", "rootDirectory: " + rootDirectory);

            // Specify the folder name
            File customFolder = new File(rootDirectory, "Outreach/Videos");
            Log.d("000147", "rootDirectory: " + customFolder);

            // Check if the folder exists, if not, create it
            if (!customFolder.exists()) {
                boolean isCreated = customFolder.mkdirs(); // Create the folder
                if (isCreated) {
                    Log.d("000147", "Folder created at: " + customFolder.getAbsolutePath());
                } else {
                    Log.d("000147", "Failed to create folder");
                }
            } else {
                Log.d("000147", "Folder already exists at: " + customFolder.getAbsolutePath());
            }
        } catch (Exception e) {
            Log.d("000147", "Er: " + e.getMessage());
        }

    }

    public void checkLoginCreden(String userName, String pass) {
        try {
            Lister ls = new Lister(getApplicationContext());
            ls.createAndOpenDB();

            //String[][] mData = ls.executeReader("Select password, salt, uid, privilege from USERS where username = '" + userName + "' LIMIT 1");

            String query = "SELECT password, salt, uid, privilege FROM USERS WHERE username = '" + userName + "' LIMIT 1";
            //Log.d("000258", "SQL Query: " + query);

            String[][] mData = ls.executeReader(query);

           /*if (mData != null) {
                Log.d("000258", "Query returned " + mData.length + " rows");
            } else {
                Log.d("000258", "Query returned null");
            }*/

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
                    //Log.d("000258", "USER-cresalted: " + vartodis);
                    //Log.d("000258", "USER-credsalt: " + salt);
                    //Log.d("000258", "USER-creddb:" + password);
                    //Log.d("000258", "USER-UID:" + mData[0][2]);
                    // Log.d("000258", "USER-privilege:" + mData[0][3]);
                    user_previlage = mData[0][3];
                    if (vartodis.trim().equalsIgnoreCase(password.trim())) {

                        login_useruid = mData[0][2];
                        login_username = userName;
                        // Log.d("000258", "LOGIN-USER-NAME:" + login_username);
                        // Log.d("000258", "LOGIN-USER-UID:" + login_useruid);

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
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "Please Enter Correct Username And Password", Snackbar.LENGTH_SHORT);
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
            final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "Please Check Username And Password", Snackbar.LENGTH_SHORT);
            snackbar.setDuration(3000);
            snackbar.show();
            Log.d("000258", "Exception ---->" + e.getMessage());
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
                //Log.d("000258", "Login Record Date: " + mData_logins[0][0]);

                final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "User Logged In Successfully", Snackbar.LENGTH_SHORT);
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
                }, 1200);

                Log.d("000258", "LHV ALREADY LOGIN FOR TODAY'S DATE !!!");
            } else {
                insert_logins_db();
                Log.d("000258", "LHV LOGIN FIRST TIME IN TODAY'S DATE !!!");
            }

        } catch (Exception e) {
            Log.d("000258", "Check Login Err:  " + e.getMessage());
            insert_logins_db();
        }
    }

    private void insert_logins_db() {
        try {

            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();

            JSONObject jobj = new JSONObject();
            jobj.put("version_name", "" + versionName);
            jobj.put("version_number", "" + versionNumber);

            String ans1 = "insert into LOGINS (uid, latitude, longitude,record_date, metadata, added_on)" +
                    "values" +
                    "(" +
                    "'" + login_useruid + "'," +
                    "'0.0'," +
                    "'0.0'," +
                    "'" + TodayDate + "'," +
                    "'" + jobj.toString() + "'," +
                    "'" + System.currentTimeMillis() + "'" +
                    ")";

            Boolean res = ls.executeNonQuery(ans1);
            //Log.d("000258", "Data: " + ans1);
            // Log.d("000258", "Query: " + res.toString());


            final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "User Logged In Successfully", Snackbar.LENGTH_SHORT);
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
            }, 1200);

            //  Toast.makeText(getApplicationContext(),String.valueOf(res)+String.valueOf(ans1),Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.d("000258", "Err: " + e.getMessage());
            //Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void init_Directories() {

        try {

            String folder = Environment.getExternalStorageDirectory() + File.separator + "Outreach" + File.separator + "Videos";
            // String folder = getExternalFilesDir(null) + File.separator + "Videos";

            File directory = new File(folder);


            boolean success = true;
            if (!directory.exists()) {
                directory.mkdirs();
                Log.d("000147", " Video Folder Created !!! " + directory.getAbsolutePath());
            } else {
                //Log.e("000147", "" + directory.getAbsolutePath());
                Log.d("000147", "Video Folder Exits !!!");
            }

        } catch (Exception e) {
            // Toast.makeText(this, "Faild to Create Folder", Toast.LENGTH_SHORT).show();
            Log.d("000147", "Failed to Create Folder:" + e.getMessage());
        }
    }


    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Check for MANAGE_EXTERNAL_STORAGE on Android 11+
            return Environment.isExternalStorageManager();
        } else {
            // Check for WRITE_EXTERNAL_STORAGE and READ_EXTERNAL_STORAGE
            int writePermission = ContextCompat.checkSelfPermission(this, WRITE_EXTERNAL_STORAGE);
            int readPermission = ContextCompat.checkSelfPermission(this, READ_EXTERNAL_STORAGE);
            int cameraPermission = ContextCompat.checkSelfPermission(this, CAMERA);


            return writePermission == PackageManager.PERMISSION_GRANTED &&
                    readPermission == PackageManager.PERMISSION_GRANTED &&
                    cameraPermission == PackageManager.PERMISSION_GRANTED;
        }
    }


    private void requestPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, REQUEST_CODE_MANAGE_STORAGE_PERMISSION);
            } catch (Exception e) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivityForResult(intent, REQUEST_CODE_MANAGE_STORAGE_PERMISSION);
            }
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            WRITE_EXTERNAL_STORAGE,
                            READ_EXTERNAL_STORAGE,
                            CAMERA
                    },
                    RequestPermissionCodeLogin
            );
        }
    }



   /* public boolean checkPermission() {

        int writeExtPermission = ContextCompat.checkSelfPermission(this, WRITE_EXTERNAL_STORAGE);
        int readExtPermission = ContextCompat.checkSelfPermission(this, READ_EXTERNAL_STORAGE);
        int cameraPermission = ContextCompat.checkSelfPermission(this, CAMERA);


        return writeExtPermission == PackageManager.PERMISSION_GRANTED &&
                readExtPermission == PackageManager.PERMISSION_GRANTED &&
                cameraPermission == PackageManager.PERMISSION_GRANTED;
    }*/

   /* private void requestPermission() {

        ActivityCompat.requestPermissions(
                this,
                new String[]{WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE, CAMERA},
                RequestPermissionCodeLogin
        );
    }*/


   /* @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == RequestPermissionCodeLogin) {
            boolean allPermissionsGranted = true;

            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    Log.d("PermissionCheck", "Granted: " + permissions[i]);
                } else {
                    allPermissionsGranted = false;
                    Log.d("PermissionCheck", "Denied: " + permissions[i]);
                }
            }

            // Handle MANAGE_EXTERNAL_STORAGE for Android 11+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (!Environment.isExternalStorageManager()) {
                    allPermissionsGranted = false;
                    Log.d("PermissionCheck", "MANAGE_EXTERNAL_STORAGE permission is not granted.");
                    requestFileManagementPermission();
                }
            }

            if (allPermissionsGranted) {
                Log.d("PermissionCheck", "All permissions granted!");
                createFolderInInternalStorage();
            } else {
                Log.d("PermissionCheck", "Some permissions were denied.");
            }
        }
    }*/


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CODE_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                createFolderInInternalStorage();
            } else {
                Toast.makeText(this, "Storage Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_MANAGE_STORAGE_PERMISSION) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
                createFolderInInternalStorage();
            } else {
                Toast.makeText(this, "Manage Storage Permission Denied", Toast.LENGTH_SHORT).show();
            }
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

                final Snackbar snackbar = Snackbar.make(findViewById(R.id.login_layout), "Please Update Hayat App from Play Store", Snackbar.LENGTH_LONG);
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

          /* if (checkPermission()) {
                //init_Directories();
                createFolderInInternalStorage();
            } else {
                requestPermission();
                Log.d("000258", "Request Permission");
            }*/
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
        super.onBackPressed();
        Log.d("000777", "onBackPressed Called");
        finishAffinity();
        temp_gps_var = "0";
    }


    /*Lister ls = new Lister(Login_Activity.this);
                ls.createAndOpenDB();

    String CREATE_TABLE_REGISTER = "CREATE TABLE IF NOT EXISTS REGISTRATION( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "member_uid varchar(128) NOT NULL UNIQUE," +
            "manual_id varchar(20) DEFAULT NULL," +
            "mr_no varchar(20) DEFAULT NULL," +
            "name varchar(128) NOT NULL," +
            "cnic_number varchar(20) NOT NULL," +
            "phone_number varchar(20) NOT NULL," +
            "dob TEXT NOT NULL," +
            "age INTEGER (2) NOT NULL," +
            "gender INTEGER NOT NULL," +                                     //dictionary
            "metadata text NOT NULL," +
            "bio_code TEXT NOT NULL," +
            "qr_code varchar(128) NOT NULL," +
            "unit_id varchar(20) NOT NULL," +                                         //dictionary
            "area_id varchar(20) NOT NULL," +                                //dictionary
            "record_date varchar(20) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";
                ls.executeNonQuery(CREATE_TABLE_REGISTER);
                Log.d("DB_LOG", "CREATE_TABLE_REGISTER table created dynamically");


    String CREATE_TABLE_OPD = "CREATE TABLE IF NOT EXISTS OPD( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "bill_id varchar(20) NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "patient_condition varchar(128) NOT NULL," +            //brief description
            "treatment_given varchar(128) NOT NULL," +          //brief description
            "morbidity varchar(32) NOT NULL," +                    //dictionary
            "performed_by varchar(50) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";
                ls.executeNonQuery(CREATE_TABLE_OPD);
                Log.d("DB_LOG", "CREATE_TABLE_OPD table created dynamically");

    String CREATE_TABLE_AdultHealthScreening = "CREATE TABLE IF NOT EXISTS AHS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "bill_id varchar(20) NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "bmi varchar(20) NOT NULL," +            //Number with decimal
            "blood_pressure varchar(10) NOT NULL," +          //Intger
            "blood_glucose_level varchar(10) NOT NULL," +                    //Integer
            "cholesterol_level varchar(10) NOT NULL," +                         //number with decemial
            "hb_level varchar(10) NOT NULL," +                      //number with decemial
            "performed_by varchar(50) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";
                ls.executeNonQuery(CREATE_TABLE_AdultHealthScreening);
                Log.d("DB_LOG", "CREATE_TABLE_AdultHealthScreening table created dynamically");

    String CREATE_TABLE_SchoolHealthScreening = "CREATE TABLE IF NOT EXISTS SHS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "bill_id varchar(20) NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "bmi varchar(10) NOT NULL," +            //Number with decimal
            "problem_identified INTEGER(2) NOT NULL," +          //Yes/No
            "what_problem varchar(32) NOT NULL," +                    //dictionary
            "performed_by varchar(50) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";

                ls.executeNonQuery(CREATE_TABLE_SchoolHealthScreening);
                Log.d("DB_LOG", "CREATE_TABLE_SchoolHealthScreening table created dynamically");

    String CREATE_TABLE_SERVICESPROVIDED = "CREATE TABLE IF NOT EXISTS SERVICESPROVIDED (" +
            "bill_id VARCHAR(20) NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "service_code varchar(10) NOT NULL," +
            "service_name varchar(100) NOT NULL," +
            "service_rate decimal(6,2) NOT NULL," +
            "type varchar(5) NOT NULL," +
            "performed_by varchar(50) NOT NULL," +
            "total_amount INTEGER(5) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_disable INTEGER NOT NULL," +
            "PRIMARY KEY (bill_id, member_uid, service_code)" +  // Composite primary key
            ")";

                ls.executeNonQuery(CREATE_TABLE_SERVICESPROVIDED);
                Log.d("DB_LOG", "CREATE_TABLE_SERVICESPROVIDED table created dynamically");

    String CREATE_TABLE_REFERRAL = "CREATE TABLE IF NOT EXISTS REFERRAL( " +
            "uid varchar(20)  NOT NULL PRIMARY KEY," +
            "member_uid varchar(128)  NOT NULL," +
            "bill_id varchar(20)  NOT NULL," +
            "refer_to NUMERIC NOT NULL," +
            "refer_type varchar(10) NOT NULL," +
            "refer_reason varchar(150) NOT NULL," +
            "refer_by varchar(10) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(10) NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";
                ls.executeNonQuery(CREATE_TABLE_REFERRAL);
                Log.d("DB_LOG", "CREATE_TABLE_REFERRAL table created dynamically");

    String CREATE_TABLE_VIDEOS = "CREATE TABLE IF NOT EXISTS VIDEOS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "video_name varchar(128) NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "metadata text NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced varchar(1) NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";

                ls.executeNonQuery(CREATE_TABLE_VIDEOS);
                Log.d("DB_LOG", "CREATE_TABLE_VIDEOS table created dynamically");

    String CREATE_TABLE_LOGINS = "CREATE TABLE IF NOT EXISTS LOGINS( " +
            "uid varchar(128) NOT NULL," +
            "latitude varchar(20) NOT NULL," +
            "longitude varchar(20) NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "metadata text NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";

                ls.executeNonQuery(CREATE_TABLE_LOGINS);
                Log.d("DB_LOG", "CREATE_TABLE_LOGINS table created dynamically");

    String CREATE_TABLE_GROWTH_MONITORING = "CREATE TABLE IF NOT EXISTS GROWTH_MONITORING( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "weight varchar(5) NOT NULL," +
            "height varchar(5) NOT NULL," +
            "exclusive_breast_feeding varchar(5) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";

                ls.executeNonQuery(CREATE_TABLE_GROWTH_MONITORING);
                Log.d("DB_LOG", "CREATE_TABLE_GROWTH_MONITORING table created dynamically");


    String CREATE_TABLE_VACCINATION = "CREATE TABLE IF NOT EXISTS VACCINATION( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "vaccine_name varchar(128) NOT NULL," +
            "administered_date varchar(15) NOT NULL," +
            "administered_hc varchar(3) NOT NULL," +
            "follow_up_date varchar(15) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";
                ls.executeNonQuery(CREATE_TABLE_VACCINATION);
                Log.d("DB_LOG", "CREATE_TABLE_VACCINATION table created dynamically");


    String CREATE_TABLE_PHARMACY = "CREATE TABLE IF NOT EXISTS PHARMACY( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "medicine_name varchar(128) NOT NULL," +
            "medicine_code varchar(15) NOT NULL," +
            "medicine_price varchar(10) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";

                ls.executeNonQuery(CREATE_TABLE_PHARMACY);

                Log.d("DB_LOG", "CREATE_TABLE_PHARMACY table created dynamically");*/

}