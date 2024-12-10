package com.akdndhrc.outreach_app.LHV_App.DashboardActivities.SearchActivities;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

import static com.akdndhrc.outreach_app.Login_Activity.RequestPermissionCodeLogin;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;


import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.R;
import com.google.zxing.Result;



import me.dm7.barcodescanner.zxing.ZXingScannerView;

public class Search_QRCode_Activity extends AppCompatActivity implements ZXingScannerView.ResultHandler {

    Context ctx = Search_QRCode_Activity.this;

    private ZXingScannerView mScannerView;
    ImageView iv_navigation_drawer, iv_home;
    String[][] mData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_qrcode);

        // Programmatically initialize the scanner view
       /* mScannerView = new ZXingScannerView(this);
        setContentView(mScannerView);*/

        //ScannerView
        mScannerView = findViewById(R.id.qr_scanner);

        //ImageView
        iv_home = findViewById(R.id.iv_home);
        iv_navigation_drawer = findViewById(R.id.iv_navigation_drawer);
        iv_navigation_drawer.setVisibility(View.GONE);

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });


        if (checkPermission()) {

        } else {
            requestPermission();
        }

    }

    private boolean checkPermission() {


            int cameraPermission = ContextCompat.checkSelfPermission(this, CAMERA);


            return
                    cameraPermission == PackageManager.PERMISSION_GRANTED;

    }

     private void requestPermission() {

       ActivityCompat.requestPermissions(
               this,
               new String[]{CAMERA},
               RequestPermissionCodeLogin
       );
   }


    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {

            case RequestPermissionCodeLogin:

                if (grantResults.length > 0) {

                    boolean CameraPermission = grantResults[0] == PackageManager.PERMISSION_GRANTED;

                    if (CameraPermission) {
                        Log.d("000147", "All Permission Allowed");
                    }
                }

                break;
        }
    }


    @Override
    public void handleResult(final Result rawResult) {
        // Do something with the result here
        Log.v("Search_code", rawResult.getText()); // Prints scan results
        // Prints the scan format (qrcode, pdf417 etc.)
        Log.v("Search_code", rawResult.getBarcodeFormat().toString());
        mScannerView.stopCamera();

        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(Search_QRCode_Activity.this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_scan_qrcode_layout, null);
        view.setMinimumHeight(10);
        dialogBuilder.setCustomTitle(view);
        dialogBuilder.setMessage(rawResult.getText());
        dialogBuilder.setPositiveButton("Continue", null);
        dialogBuilder.setNegativeButton("Cancel", null);
        dialogBuilder.setNeutralButton("Scaen again",null);

            final AlertDialog alertDialog = dialogBuilder.create();
            alertDialog.setCancelable(false);
            alertDialog.setCanceledOnTouchOutside(false);
            alertDialog.show();

        Button positiveButton = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
        Button negativeButton = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        Button neutral_button = alertDialog.getButton(DialogInterface.BUTTON_NEUTRAL);

        // override the text color of positive button
        positiveButton.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

        positiveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                try {
                    Lister ls = new Lister(Search_QRCode_Activity.this);
                    ls.createAndOpenDB();

                    mData = ls.executeReader("Select count(*) from REGISTRATION where qr_code LIKE '%" + rawResult.getText().toString()+ "%'");

                    if (Integer.parseInt(mData[0][0]) > 0) {
                        Log.d("000777", "IF Count QR: " + mData[0][0]);

                        SharedPreferences settings = getSharedPreferences("shared_preference", MODE_PRIVATE);
                        // Writing data to SharedPreferences
                        SharedPreferences.Editor editor = settings.edit();
                        editor.putString("qrcode_value", rawResult.getText().toString());
                        editor.putString("type", "qrcode");
                        editor.commit();
                        Log.d("000777", "work");

                        Intent intent = new Intent(ctx, Search_MemberList_Activity.class);
                        startActivity(intent);
                        alertDialog.dismiss();

                    } else {
                        Log.d("000777", "ELSE Count QR: " + mData[0][0]);
                        Toast.makeText(ctx, "No Member found for this QR Code.", Toast.LENGTH_LONG).show();
                    }


                } catch (Exception e) {
                    Toast.makeText(ctx, "No record found for this QR Code.", Toast.LENGTH_LONG).show();
                    Log.d("000777", "ERROR: " + e.getMessage());

                }
            }

        });

        negativeButton.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        negativeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                alertDialog.dismiss();
                onBackPressed();
            }
        });


        neutral_button.setTextColor(getResources().getColor(R.color.grey_color));
        neutral_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                alertDialog.dismiss();
                mScannerView.startCamera();
            }
        });


        // If you would like to resume scanning, call this method below:
        mScannerView.resumeCameraPreview(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Register ourselves as a handler for scan results.
        mScannerView.setResultHandler(this);
        // Start camera on resume
        mScannerView.startCamera();
    }


    @Override
    public void onPause() {
        super.onPause();
        // Stop camera on pause
        mScannerView.stopCamera();
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }
}