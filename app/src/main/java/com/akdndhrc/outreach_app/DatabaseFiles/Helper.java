package com.akdndhrc.outreach_app.DatabaseFiles;

import android.content.Context;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Environment;
import android.util.Log;


import java.io.File;



public class Helper extends SQLiteOpenHelper {

    public static final int     DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "OutreachDB";
    private static final String DATABASE_NAMEFORDATA = ".OutreachDB";


    public static String CREATE_TABLE_ASSESSMENT = "CREATE TABLE IF NOT EXISTS DIC_ASSESSMENT (" +
            "id VARCHAR(10) PRIMARY KEY NOT NULL," +
            "assessment_id	VARCHAR(10) NOT NULL," +
            "assessment_name	VARCHAR(20) NOT NULL," +
            "detail_id	varchar(10) NOT NULL," +
            "detail_name	varchar(20) NOT NULL" +
            ")";


    public static String CREATE_TABLE_CONSULTANT_TYPE = "CREATE TABLE IF NOT EXISTS DIC_CONSULTANT_TYPE (" +
            "id VARCHAR(10) PRIMARY KEY NOT NULL," +
            "type	VARCHAR(50) NOT NULL" +
            ")";


    public static String CREATE_TABLE_DISEASES = "CREATE TABLE IF NOT EXISTS DIC_DISEASES (" +
            "id VARCHAR(10) PRIMARY KEY NOT NULL," +
            "name	VARCHAR(100) NOT NULL," +
            "type	VARCHAR(2) NOT NULL" +
            ")";

    public static String CREATE_TABLE_REFERFACILITIES = "CREATE TABLE IF NOT EXISTS DIC_REFERFACILITIES (" +
            "uid	varchar(10) NOT NULL PRIMARY KEY," +
            "unit_id	varchar(10) NOT NULL," +
            "name	VARCHAR(150) NOT NULL" +
            ")";

    public static String CREATE_TABLE_REFERRAL_TYPE = "CREATE TABLE IF NOT EXISTS DIC_REFERRAL_TYPE (" +
            "id VARCHAR(10) PRIMARY KEY NOT NULL," +
            "type VARCHAR(100) NOT NULL" +
            ")";

    public static String CREATE_TABLE_REFERREASON = "CREATE TABLE IF NOT EXISTS DIC_REFERREASON (" +
            "id VARCHAR(10) PRIMARY KEY NOT NULL," +
            "reason VARCHAR(150) NOT NULL" +
            ")";



    public static String CREATE_TABLE_SERVICERATES = "CREATE TABLE IF NOT EXISTS DIC_SERVICERATES (" +
            "uid VARCHAR(10) PRIMARY KEY NOT NULL," +
            "name	VARCHAR(150) NOT NULL," +
            "rate decimal(6 , 2) NOT NULL," +
            "form_code	INTEGER NOT NULL," +
            "active	INTEGER NOT NULL" +
            ")";

    public static String CREATE_TABLE_UNIT = "CREATE TABLE IF NOT EXISTS LOC_UNIT (" +
            "uid VARCHAR(10) PRIMARY KEY NOT NULL," +
            "name	VARCHAR(150) NOT NULL" +
            ")";


    public static String CREATE_TABLE_AREA = "CREATE TABLE IF NOT EXISTS LOC_AREA (" +
            "uid VARCHAR(10) PRIMARY KEY NOT NULL," +
            "unit_id	VARCHAR(10) NOT NULL," +
            "name	VARCHAR(150) NOT NULL" +
            ")";



    public static String CREATE_TABLE_USERS = "CREATE TABLE IF NOT EXISTS USERS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "uid varchar(50) NOT NULL," +
            "privilege varchar(50) NOT NULL," +
            "username varchar(50) NOT NULL," +
            "password varchar(150) NOT NULL," +
            "salt varchar(50) NOT NULL," +
            "unit_id varchar(50) NOT NULL," +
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
            "unit_id varchar(20) NOT NULL," +                                         //dictionary
            "area_id varchar(20) NOT NULL," +                                //dictionary
            "record_date varchar(20) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced INTEGER NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";


    public static String CREATE_TABLE_OPD = "CREATE TABLE IF NOT EXISTS OPD( " +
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


    public static String CREATE_TABLE_AdultHealthScreening = "CREATE TABLE IF NOT EXISTS AHS( " +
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


    public static String CREATE_TABLE_SchoolHealthScreening = "CREATE TABLE IF NOT EXISTS SHS( " +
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


    /*public static String CREATE_TABLE_SERVICESPROVIDED = "CREATE TABLE IF NOT EXISTS SERVICESPROVIDED (" +
            "bill_id VARCHAR(20) PRIMARY KEY NOT NULL,"+
            "member_uid varchar(128) PRIMARY KEY NOT NULL," +
            "service_code varchar(10) PRIMARY KEY NOT NULL," +
            "service_name varchar(100) NOT NULL," +
            "service_rate decimal(6,2) NOT NULL," +
            "type varchar(5) NOT NULL," +
            "performed_by varchar(50) NOT NULL," +
            "total_amount INTEGER(5) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";*/

    public static String CREATE_TABLE_SERVICESPROVIDED = "CREATE TABLE IF NOT EXISTS SERVICESPROVIDED (" +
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


    public static String CREATE_TABLE_REFERRAL= "CREATE TABLE IF NOT EXISTS REFERRAL( " +
            "uid varchar(20)  NOT NULL PRIMARY KEY," +
            "member_uid varchar(128)  NOT NULL," +
            "bill_id varchar(20)  NOT NULL,"+
            "refer_to NUMERIC NOT NULL,"+
            "refer_type varchar(10) NOT NULL," +
            "refer_reason varchar(150) NOT NULL," +
            "refer_by varchar(10) NOT NULL," +
            "metadata text NOT NULL," +
            "record_date varchar(10) NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";


    public static String CREATE_TABLE_VIDEOS = "CREATE TABLE IF NOT EXISTS VIDEOS( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "video_name varchar(128) NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "metadata text NOT NULL," +
            "added_by varchar(128) NOT NULL," +
            "is_synced varchar(1) NOT NULL," +
            "added_on varchar(30) NOT NULL," +
            "is_disable INTEGER NOT NULL" +
            ")";

    public static String CREATE_TABLE_LOGINS = "CREATE TABLE IF NOT EXISTS LOGINS( " +
            "uid varchar(128) NOT NULL," +
            "latitude varchar(20) NOT NULL," +
            "longitude varchar(20) NOT NULL," +
            "record_date varchar(15) NOT NULL," +
            "metadata text NOT NULL," +
            "added_on varchar(30) NOT NULL" +
            ")";

    public static String CREATE_TABLE_GROWTH_MONITORING = "CREATE TABLE IF NOT EXISTS GROWTH_MONITORING( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "bill_id varchar(20) NOT NULL," +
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

    public static String CREATE_TABLE_MR_VACCINE = "CREATE TABLE IF NOT EXISTS MR_VACCINE( " +
            "code VARCHAR(10) PRIMARY KEY NOT NULL," +
            "vaccine VARCHAR(100) NOT NULL," +
            "active VARCHAR(2) NOT NULL," +
            "epi VARCHAR(2) NOT NULL" +
            ")";

    public static String CREATE_TABLE_VACCINATION = "CREATE TABLE IF NOT EXISTS VACCINATION( " +
            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "bill_id varchar(20) NOT NULL," +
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


    public static String CREATE_TABLE_CSHOP_ITEM = "CREATE TABLE IF NOT EXISTS CSHOP_ITEM( " +
            "item_code VARCHAR(10) PRIMARY KEY NOT NULL," +
            "item_name VARCHAR(100) NOT NULL," +
            "item_unit VARCHAR(20) NOT NULL," +
            "price VARCHAR(10) NOT NULL," +
            "batch_number VARCHAR(20) NOT NULL," +
            "expiry_date VARCHAR(20) NOT NULL," +
            "active VARCHAR(2) NOT NULL," +
            "uid TEXT NOT NULL"+
            ")";


    public static String CREATE_TABLE_PHARMACY = "CREATE TABLE IF NOT EXISTS PHARMACY( " +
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



    public Helper(final Context context)
    {
        super(context, Environment.getExternalStorageDirectory()
                + File.separator + "Outreach"
                + File.separator + DATABASE_NAME, null, DATABASE_VERSION);
    }

    /*public Helper(final Context context) {
        super(context, context.getExternalFilesDir(null) + File.separator + "Outreach" + File.separator + DATABASE_NAME, null, DATABASE_VERSION);
        //super(context, new File(context.getExternalFilesDir(null), DATABASE_NAME).getPath(), null, DATABASE_VERSION);
    }*/

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(CREATE_TABLE_AREA);
        db.execSQL(CREATE_TABLE_ASSESSMENT);
        db.execSQL(CREATE_TABLE_AdultHealthScreening);

        db.execSQL(CREATE_TABLE_CONSULTANT_TYPE);
        db.execSQL(CREATE_TABLE_DISEASES);
        db.execSQL(CREATE_TABLE_LOGINS);
        db.execSQL(CREATE_TABLE_OPD);

        db.execSQL(CREATE_TABLE_REFERFACILITIES);
        db.execSQL(CREATE_TABLE_REFERREASON);
        db.execSQL(CREATE_TABLE_REFERRAL_TYPE);
        db.execSQL(CREATE_TABLE_REFERRAL);
        db.execSQL(CREATE_TABLE_REGISTER);

        db.execSQL(CREATE_TABLE_SERVICERATES);
        db.execSQL(CREATE_TABLE_SERVICESPROVIDED);
        db.execSQL(CREATE_TABLE_SchoolHealthScreening);

        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_UNIT);

        db.execSQL(CREATE_TABLE_VIDEOS);

        db.execSQL(CREATE_TABLE_GROWTH_MONITORING);
        db.execSQL(CREATE_TABLE_MR_VACCINE);
        db.execSQL(CREATE_TABLE_VACCINATION);
        db.execSQL(CREATE_TABLE_CSHOP_ITEM);
        db.execSQL(CREATE_TABLE_PHARMACY);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d("000222", "onUpgrade:" + oldVersion);

    }
}