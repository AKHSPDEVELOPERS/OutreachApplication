package com.akdndhrc.hayatpk_lhv;

import android.content.Context;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

public class AHS_Activity extends AppCompatActivity {

    Context ctx = AHS_Activity.this;

    EditText et_BMI, et_BP,et_BloodGlucoseLevel,et_CholesterolLevel,et_HBLevel;
    Spinner  spReferred, spFacilityName, spReferralReason;
    Button btn_submit;
    LinearLayout ll_FacilityName;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ahs);


        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, AHS_Activity.class));


        //EditText
        et_BMI = findViewById(R.id.et_BMI);
        et_BP = findViewById(R.id.et_BP);
        et_BloodGlucoseLevel = findViewById(R.id.et_BloodGlucoseLevel);
        et_CholesterolLevel = findViewById(R.id.et_CholesterolLevel);
        et_HBLevel = findViewById(R.id.et_HBLevel);

        //Spinner

        spReferred = findViewById(R.id.spReferred);
        spFacilityName = findViewById(R.id.spFacilityName);
        spReferralReason = findViewById(R.id.spReferralReason);

        //Button
        btn_submit = findViewById(R.id.btn_submit);

        //LinearLayout
        ll_FacilityName = findViewById(R.id.ll_FacilityName);



    }
}
