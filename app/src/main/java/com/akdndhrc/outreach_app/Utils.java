package com.akdndhrc.outreach_app;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;


import java.util.ArrayList;
import java.util.List;

public class Utils {

    public static String[] unit, area, allArea, morbidity, referTo, performedBy, referType, whatProblem, referBy, referReason;

    public static Lister ls;

    public static void setSpinnerGender(Context ctx, Spinner spUC) {

        try {

            ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select label from DICTIONARY where type = 'gender'");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

           // Log.d("000222", "SpGender name: " + a);

            String[] area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spUC.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_gender,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception Gender:  " + ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerUnit(Context ctx, Spinner spUC) {

        try {

            ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select name from LOC_UNIT order by name ");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

           // Log.d("000222", "SpUnit name: " + a);

            unit = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, unit); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spUC.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_uc,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception Unit:  " + ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerArea(Context ctx, Spinner spVillage, String[][] dataArray) {

        try {

            List a = new ArrayList();
            for (int i = 0; i < dataArray.length; i++) {
                a.add(dataArray[i][0]);
            }

           // Log.d("000222", "spArea Name:" + a);

            area = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, area); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spVillage.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_village,
                            ctx));


        } catch (Exception ex) {
            Log.d("0000999", "Exception spArea: " + ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerAllArea(Context ctx, Spinner spHealthFacility) {

        try {

             ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select name from LOC_AREA  order by name ");

            List<String> a = new ArrayList<>();
            a.add("All");

            for (int i = 0; i < mData.length; i++) {

                a.add(mData[i][0]);
            }

            //Log.d("000222", "spArea Name: " + a);

            allArea = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, allArea); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spHealthFacility.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_village,
                            ctx));


        } catch (Exception ex) {
            Log.d("000222", "Exception spArea: " + ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerMorbidity(Context ctx, Spinner spMorbidity) {

        try {

             ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select label from DICTIONARY where type = 'DISEASE'");

            List a = new ArrayList();
            a.add("Select an option");
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

            //Log.d("000222", "spMorbidity name: " + a);

            morbidity = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, R.layout.sp_title_morbidity, morbidity); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spMorbidity.setAdapter(spinnerArrayAdapter);
            /*spMorbidity.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_morbidity,
                            ctx));*/

        } catch (Exception ex) {
            Log.d("000222", "Exception spMorbidity:  " + ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerReferTo(Context ctx, Spinner spFacility) {

        try {

             ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select name from DIC_REFERFACILITIES order by name");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

            //Log.d("000222", "SpFacility name: " + a);

            referTo = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, referTo); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spFacility.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_facilityname,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception SpFacility:  " + ex);
            ex.printStackTrace();
        }

    }

    public static void setSpinnerReferType(Context ctx, Spinner spReferType) {

        try {

             ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select type from DIC_REFERRAL_TYPE order by upper(type)");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

            //Log.d("000222", "spReferralReason name: " + a);

            referType = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, referType); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spReferType.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_referralreason,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception spReferralReason:  " + ex);
            ex.printStackTrace();
        }

    }


    public static void setSpinnerReferralReason(Context ctx, Spinner spReferReason) {

        try {

             ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select reason from DIC_REFERREASON order by upper(reason)");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

           // Log.d("000222", "spReferReason name: " + a);

            referReason = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, referReason); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spReferReason.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_referralreason,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception spReferReason:  " + ex);
            ex.printStackTrace();
        }

    }


    public static String[] setSpinnerPerformedBy(Context ctx, Spinner spPerformedBy) {

        try {

             ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select type from DIC_CONSULTANT_TYPE order by type ");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

          //  Log.d("000222", "spPerformedBy name: " + a);

            performedBy = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, performedBy); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spPerformedBy.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_referralreason,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception spPerformedBy:  " + ex);
            ex.printStackTrace();
        }

        return new String[0];
    }

    public static String[] setSpinnerReferBy(Context ctx, Spinner spReferBy) {

        try {

             ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select type from DIC_CONSULTANT_TYPE order by type ");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

            //Log.d("000222", "spPerformedBy name: " + a);

            referBy = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, referBy); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spReferBy.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_referralreason,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception spPerformedBy:  " + ex);
            ex.printStackTrace();
        }

        return new String[0];
    }

    public static String[] setSpinnerWhatProblem(Context ctx, Spinner spWhatProblem) {

        try {

             ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData_problems = ls.executeReader("Select assessment_name from DIC_ASSESSMENT GROUP  BY UPPER(assessment_name)");

            List a = new ArrayList();
            for (int i = 0; i < mData_problems.length; i++) {
                a.add(mData_problems[i][0]);
            }

           // Log.d("000222", "spWhatProblem name: " + a);

            whatProblem = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, whatProblem); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spWhatProblem.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_referralreason,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception spWhatProblem:  " + ex);
            ex.printStackTrace();
        }

        return new String[0];
    }

    public static void setSpinneerMRVaccine(Context ctx, Spinner spVaccineName) {

        try {

            ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("select vaccine from MR_VACCINE where active = 1 order by vaccine");

            List a = new ArrayList();
            for (int i = 0; i < mData.length; i++) {
                a.add(mData[i][0]);
            }

            String[] vaccineName = (String[]) a.toArray(new String[0]);

            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, vaccineName); //selected item will look like a spinner set from XML
            spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spVaccineName.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            spinnerArrayAdapter,
                            R.layout.sp_title_vaccine_name,
                            ctx));

        } catch (Exception ex) {
            Log.d("000222", "Exception SpVaccineName:  " + ex);
            ex.printStackTrace();
        }

    }


    public static int haveNetworkConnection(Context ctx) {

        int status = 0;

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
