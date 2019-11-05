package com.akdndhrc.hayatpk_lhv;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.akdndhrc.hayatpk_lhv.DatabaseFiles.Lister;

import net.sqlcipher.database.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by Usman on 10/02/2017.
 */
public class Utils {


    public static void setSpinnerGender(Context ctx, Spinner spUC) {

        try {

            Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

            String[][] mData = ls.executeReader("select label from DICTIONARY where type = 'gender'");

            List a = new ArrayList();
            for(int i=0; i<mData.length; i++){
                a.add(mData[i][0]);
            }

            Log.d("000222", "SpGender name: "+a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spUC.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_gender,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception Gender:  "+ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerUC(Context ctx, Spinner spUC) {

        try {

            Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

            String[][] mData = ls.executeReader("select name from UNIONCOUNCIL order by name ");

            List a = new ArrayList();
            for(int i=0; i<mData.length; i++){
                a.add(mData[i][0]);
            }

            Log.d("000222", "SpUC name: "+a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spUC.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_uc,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception UC:  "+ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerVillage(Context ctx, Spinner spVillage,String[][] dataArray ) {

        try {

            List a = new ArrayList();
            for(int i=0; i<dataArray.length; i++){
                a.add(dataArray[i][0]);
            }

            Log.d("000222", "spVillage Name:"+a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spVillage.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_village,
                            ctx));



        } catch (Exception ex) {
            Log.d("0000999", "Exception spVillage: "+ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerAllVillage(Context ctx, Spinner spHealthFacility) {

        try {

            Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

            String[][] mData = ls.executeReader("select name from VILLAGES  order by name ");

            List a = new ArrayList();

            for(int i=0; i<mData.length; i++){
                a.add(mData[i][0]);
            }

            Log.d("000222", "spVillge Name: "+a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spHealthFacility.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_village,
                            ctx));



        } catch (Exception ex) {
            Log.d("000222", "Exception spVillage: "+ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerMorbidity(Context ctx, Spinner spMorbidity) {

        try {

            Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

            String[][] mData = ls.executeReader("select label from DICTIONARY where type = 'Morbidity'");

            List a = new ArrayList();
            for(int i=0; i<mData.length; i++){
                a.add(mData[i][0]);
            }

            Log.d("000222", "spMorbidity name: "+a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spMorbidity.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_morbidity,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception spMorbidity:  "+ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerFacilityName(Context ctx, Spinner spFacility) {

        try {

            Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

            String[][] mData = ls.executeReader("select label from DICTIONARY where type = 'FacilityName'");

            List a = new ArrayList();
            for(int i=0; i<mData.length; i++){
                a.add(mData[i][0]);
            }

            Log.d("000222", "SpFacility name: "+a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spFacility.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_facilityname,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception SpFacility:  "+ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerReferralReason(Context ctx, Spinner spReferralReason) {

        try {

            Lister ls = new Lister(ctx);
            SQLiteDatabase.loadLibs(ctx);
            ls.createAndOpenDB(ctx.getResources().getString(R.string.database_password));

            String[][] mData = ls.executeReader("select label from DICTIONARY where type = 'ReferralReason'");

            List a = new ArrayList();
            for(int i=0; i<mData.length; i++){
                a.add(mData[i][0]);
            }

            Log.d("000222", "spReferralReason name: "+a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spReferralReason.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_referralreason,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception spReferralReason:  "+ex);
            ex.printStackTrace();
        }

    }


  public static int haveNetworkConnection(Context ctx) {

        int status =0;

        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo[] netInfo = cm.getAllNetworkInfo();
        for (NetworkInfo ni : netInfo) {
            if (ni.getTypeName().equalsIgnoreCase("WIFI"))
                if (ni.isConnected())
                    status = 1;
         //   Log.d("000333","WIFI");
            if (ni.getTypeName().equalsIgnoreCase("MOBILE"))
                if (ni.isConnected())
                    status = 2;
          //  Log.d("000333","Mobie");
        }

        return status;
    }

}
