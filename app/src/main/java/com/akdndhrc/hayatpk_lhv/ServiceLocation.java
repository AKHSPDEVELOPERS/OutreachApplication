package com.akdndhrc.hayatpk_lhv;

/**
 * Created by Usman on 09/09/2015.
 */

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Service;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.akdndhrc.hayatpk_lhv.R;

import java.util.Timer;
import java.util.TimerTask;

public class ServiceLocation extends Service {


    private final Context mContext;

    private static final long MINIMUM_DISTANCE_CHANGE_FOR_UPDATES = 1; // in Meters
    private static final long MINIMUM_TIME_BETWEEN_UPDATES = 10000; // in Milliseconds
    //String TAG = "000555";

    int mCount = 0;
    // flag for GPS status
    public boolean canGetLocation = false;
    Location location; // location
    double latitude; // latitude
    double longitude;

    public LocationManager locationManager;
    MyLocationListener myLocationListener = new MyLocationListener();

    String temp_var = "0";
    String temp_toast = "0";

    AlertDialog alertDialog;
    Dialog dialog;
    TimerTask doAsynchronousTask;

    public ServiceLocation(Context context) {
        this.mContext = context;

        Log.d("000555", "CTXXXXXXXX ");
    }

    @Override
    public IBinder onBind(Intent intent) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void onCreate() {

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        callAsynchronousTask();

        Log.d("000555", "Service On Create: ");
    }

    @Override
    public void onStart(Intent intent, int startId) {
        Log.d("000555", "Service Start ");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("000555", "Service Start command");
        return super.onStartCommand(intent, flags, startId);

    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        Log.d("000555", "Destroy Called ");
    }

    public void callAsynchronousTask() {

        dialog = new Dialog(mContext);
        LayoutInflater layout = LayoutInflater.from(mContext);
        //final View dialogView = layout.inflate(R.layout.lay_dialog_loading2, null);
        //dialog.setContentView(dialogView);
       dialog.setCanceledOnTouchOutside(false);
       dialog.setCancelable(false);
       dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
       dialog.show();


        final Handler handler = new Handler();
        final Timer timer = new Timer();
        doAsynchronousTask = new TimerTask() {
            @Override
            public void run() {
                handler.post(new Runnable() {
                    public void run() {

                        mCount = mCount + 1;
                        Log.d("000555", "count: " + mCount);

                        try {
                            if (mCount == 1) {
                                locationManager.requestLocationUpdates(
                                        LocationManager.GPS_PROVIDER,
                                        MINIMUM_TIME_BETWEEN_UPDATES,
                                        MINIMUM_DISTANCE_CHANGE_FOR_UPDATES,
                                        myLocationListener
                                );

                                if (!showCurrentLocation()) {
                                    Log.d("000555", "!showCurrentLocation");
                                    mCount = 0;
                                } else {
                                    locationManager.removeUpdates(myLocationListener);
                                    doAsynchronousTask.cancel();
                                    timer.cancel();
                                    mCount = 0;
                                    Log.d("000555", "Timer Stop");
                                }

                            } else if (mCount > 300) {
                                // 30 x 10 = 300
                                // 1min x 10min = 10min
                                mCount = 0;
                            }

                        } catch (Exception e) {
                            timer.cancel();
                            doAsynchronousTask.cancel();
                            dialog.dismiss();
                            // TODO Auto-generated catch block
                            Log.d("000555", "Exp: " + e.getMessage());
                        }

                    }
                });
            }
        };
        timer.schedule(doAsynchronousTask, 0, 2000);
    }


    public boolean showCurrentLocation() {

        location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

        // Log.d("000555", "Called: ");

        if (location != null) {
            String message = String.format(
                    "Current Location \n Longitude: %1$s \n Latitude: %2$s",
                    location.getLongitude(), location.getLatitude()
            );
            latitude = location.getLatitude();
            longitude = location.getLongitude();

            Log.d("0005555", "Ser-Lat: " + location.getLatitude());
            Log.d("0005555", "Ser-Longi: " + location.getLongitude());

            getLatitude();
            getLongitude();

            dialog.dismiss();
            if (temp_toast.equalsIgnoreCase("1")) {
                Log.d("000555", "IFFFFFFFFFFFF");
                Toast.makeText(mContext, "جی پی ایس پوزیشن آن ہے", Toast.LENGTH_SHORT).show();
               temp_toast="0";
            }else{
                Log.d("000555", "ELSEEEEEEEEEEEEEEEEE");
                Log.d("000555", "جی پی ایس پوزیشن آن ہے");
            }

            onDestroy();

            //Log.d(TAG, "" + message);
            //Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show();
            return true;

        } else {
            temp_toast ="1";

            Log.d("000555", "Location Null");
           // Toast.makeText(mContext, "برائے مہربانی جی پی ایس پوزیشن کا انتظار کریں", Toast.LENGTH_SHORT).show();
            //Toast.makeText(ctx, "Null", Toast.LENGTH_SHORT).show();
            return false;
        }

    }


    public double getLatitude() {
        if (location != null) {
            latitude = location.getLatitude();
            Log.d("000555", "Get Latitude: " + latitude);
        }
        // return latitude
        return latitude;
    }

    public double getLongitude() {
        if (location != null) {
            longitude = location.getLongitude();
            Log.d("000555", "Get longitude: " + longitude);
        }
        // return longitude
        return longitude;
    }

    public boolean canGetLocation() {
        return this.canGetLocation();
    }

    private class MyLocationListener implements android.location.LocationListener {


        public void onLocationChanged(Location location) {
            String message = String.format(
                    "Current Location \n Longitude: %1$s \n Latitude: %2$s",
                    location.getLongitude(), location.getLatitude()
            );

        }

        public void onStatusChanged(String s, int i, Bundle b) {
            //Toast.makeText(ctx, "Provider status changed",Toast.LENGTH_LONG).show();
            Log.d("000555", "status changed:" + "");


            // Toast.makeText(mContext, "جی پی ایس پوزیشن اب آن ہے", Toast.LENGTH_LONG).show();

        }

        public void onProviderDisabled(String s) {
//            Toast.makeText(ServiceLocation.this,"Please turn on GPS",Toast.LENGTH_SHORT).show();


            if (temp_var.equalsIgnoreCase("0")) {
                showSettingsAlert();

                Log.d("000555", "Turn on GPS: ");
            } else {
                Log.d("000555", "Turn on GPS 2: ");
            }
        }

        public void onProviderEnabled(String s) {

            alertDialog.dismiss();

            Log.d("000555", "onProviderEnabled: ");

            //Toast.makeText(mContext, "جی پی ایس پوزیشن کا انتظار کریں", Toast.LENGTH_LONG).show();

            //Toast.makeText(ctx,"Provider enabled by the user. GPS turned on",Toast.LENGTH_LONG).show();

        }

    }


    public void showSettingsAlert() {
        temp_var = "1";

        android.app.AlertDialog.Builder dialogBuilder = new android.app.AlertDialog.Builder(mContext);
        //dialogBuilder.setTitle("جی پی ایس");
        dialogBuilder.setMessage("برائے مہربانی اپنے موبائل کے جی پی ایس کو فعال کریں؟");
        dialogBuilder.setPositiveButton("سیٹنگ", null);
        dialogBuilder.setNegativeButton("منسوخ کریں", null);


        alertDialog = dialogBuilder.create();
        alertDialog.setCancelable(false);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.show();

        Button positiveButton = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
        Button negativeButton = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);

        // override the text color of positive button
        positiveButton.setTextColor(mContext.getResources().getColor(R.color.pink_color));
        positiveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                alertDialog.dismiss();
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                mContext.startActivity(intent);

            }
        });

        negativeButton.setTextColor(mContext.getResources().getColor(R.color.pink_color));
        negativeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                alertDialog.dismiss();
                temp_var = "0";
            }
        });


          /*alertDialog = new AlertDialog.Builder(mContext);

        // Setting Dialog Title
        alertDialog.setTitle("جی پی ایس");

        // Setting Dialog Message
        alertDialog.setMessage("برائے مہربانی اپنے موبائل کے جی پی ایس کو فعال کریں۔");

        // On pressing Settings button
        alertDialog.setPositiveButton("سیٹنگ", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialogInterface, int which) {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                mContext.startActivity(intent);
            }
        });

        // on pressing cancel button
        alertDialog.setNegativeButton("منسوخ کریں", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialogInterface, int which) {
                dialogInterface.cancel();
                temp = "0";
            }
        });

        // Showing Alert Message
        alertDialog.show();*/

    }
}
   /* LayoutInflater li = LayoutInflater.from(mContext);
    View promptsView = li.inflate(R.layout.lay_dialog_loading4, null);

    final AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(mContext);
        alertDialogBuilder.setView(promptsView);

                alertDialog2 = alertDialogBuilder.create();


                // show it
                alertDialog2.show();

                alertDialog2.setCancelable(false);
                alertDialog2.setCanceledOnTouchOutside(false);
                alertDialog2.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));*/

