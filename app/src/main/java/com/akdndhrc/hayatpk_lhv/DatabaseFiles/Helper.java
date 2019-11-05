package com.akdndhrc.hayatpk_lhv.DatabaseFiles;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import net.sqlcipher.database.SQLiteDatabase;
import net.sqlcipher.database.SQLiteOpenHelper;

import java.io.File;

public class Helper extends SQLiteOpenHelper {

    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "HayatLHVDB";
    private static final String DATABASE_NAMEFORDATA = ".HayatLHVDB";



    public static String CREATE_TABLE_UNIONCOUNCIL = "CREATE TABLE IF NOT EXISTS UNIONCOUNCIL (" +
            " id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            " uid varchar(10) NOT NULL," +
            " name varchar(150) NOT NULL" +

            ")";

    public static String CREATE_TABLE_VILLAGES = "CREATE TABLE IF NOT EXISTS VILLAGES (" +
            " id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            " uid varchar(10) NOT NULL," +
            " uc_id varchar(10) NOT NULL," +
            " name varchar(150) NOT NULL" +

            ")";



    public static String CREATE_TABLE_DICTIONARY = "CREATE TABLE IF NOT EXISTS DICTIONARY (" +
            " id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            " type varchar(50) NOT NULL," +
            " label varchar(150) NOT NULL" +

            ")";


    public static String CREATE_TABLE_USERS = "CREATE TABLE IF NOT EXISTS USERS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "uid varchar(50) NOT NULL," +
            "privilege varchar(50) NOT NULL," +
            "username varchar(50) NOT NULL," +
            "password varchar(150) NOT NULL," +
            "salt varchar(50) NOT NULL," +
            "uc_id varchar(50) NOT NULL," +
            "metadata text DEFAULT NULL" +
            ")";


    public static String CREATE_TABLE_REGISTER = "CREATE TABLE IF NOT EXISTS REGISTRATION( " +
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
            "district_id varchar(128) NOT NULL," +                                   //dictionary
            "uc_id varchar(128) NOT NULL," +                                         //dictionary
            "village_id varchar(128) NOT NULL," +                                //dictionary
            "record_date varchar(20) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";


    public static String CREATE_TABLE_OPD = "CREATE TABLE IF NOT EXISTS OPD( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "patient_condition varchar(128) NOT NULL," +            //brief description
            "treatment_given varchar(128) NOT NULL," +          //brief description
            "morbidity varchar(32) NOT NULL," +                    //dictionary
            "referred INTEGER(2) NOT NULL," +                         //Yes/NO
            "facility_name varchar(128) NOT NULL," +                    //Referred to --dictionary
            "referral_reason varchar(32) NOT NULL," +                  //MRReferralType
            "metadata text NOT NULL," +
            "record_date varchar(20) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";


    public static String CREATE_TABLE_AdultHealthScreening = "CREATE TABLE IF NOT EXISTS AHS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "bmi varchar(20) NOT NULL," +            //Number with decimal
            "blood_pressure varchar(10) NOT NULL," +          //Intger
            "blood_glucose_level varchar(10) NOT NULL," +                    //Integer
            "cholesterol_level varchar(10) NOT NULL," +                         //number with decemial
            "hb_level varchar(10) NOT NULL," +                      //number with decemial
            "referred INTEGER(2) NOT NULL," +                         //Yes/NO
            "facility_name varchar(128) NOT NULL," +                    //Referred to --dictionary
            "referral_reason varchar(32) NOT NULL," +                  //MRReferralType
            "metadata text NOT NULL," +
            "record_date varchar(128) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";


    public static String CREATE_TABLE_SchoolHealthScreening = "CREATE TABLE IF NOT EXISTS SHS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "member_uid varchar(128) NOT NULL," +
            "bmi varchar(10) NOT NULL," +            //Number with decimal
            "problem_identified INTEGER(2) NOT NULL," +          //Yes/No
            "what_problem varchar(32) NOT NULL," +                    //dictionary
            "referred INTEGER(2) NOT NULL," +                        //Yes/NO
            "facility_name varchar(128) NOT NULL," +                    //Referred to --dictionary
            "referral_reason varchar(128) NOT NULL," +                  //MRReferralType
            "metadata text NOT NULL," +
            "record_date varchar(128) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";

    public static String CREATE_TABLE_VIDEOS = "CREATE TABLE IF NOT EXISTS VIDEOS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "video_name varchar(128) NOT NULL," +
            "record_date varchar(128) NOT NULL," +
            "metadata text NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced varchar(1) NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";


    public static String CREATE_TABLE_LOGINS = "CREATE TABLE IF NOT EXISTS LOGINS( " +
            "uid varchar(128) NOT NULL," +
            "latitude varchar(20) NOT NULL," +
            "longitude varchar(20) NOT NULL," +
            "record_date varchar(128) NOT NULL," +
            "data text NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";

    public Helper(final Context context) {
        super(context, Environment.getExternalStorageDirectory()
                + File.separator + "HayatPK_LHV"
                + File.separator + DATABASE_NAME, null, DATABASE_VERSION);
    }



    @Override
    public void onCreate(SQLiteDatabase db) {


        db.execSQL(CREATE_TABLE_UNIONCOUNCIL);
        db.execSQL(CREATE_TABLE_VILLAGES);
        db.execSQL(CREATE_TABLE_DICTIONARY);

        db.execSQL(CREATE_TABLE_USERS);


        db.execSQL(CREATE_TABLE_REGISTER);
        db.execSQL(CREATE_TABLE_OPD);
        db.execSQL(CREATE_TABLE_AdultHealthScreening);
        db.execSQL(CREATE_TABLE_SchoolHealthScreening);
        db.execSQL(CREATE_TABLE_VIDEOS);
        db.execSQL(CREATE_TABLE_LOGINS);






    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

                    Log.d("000222", "onUpgrade:" + oldVersion);

    }
}