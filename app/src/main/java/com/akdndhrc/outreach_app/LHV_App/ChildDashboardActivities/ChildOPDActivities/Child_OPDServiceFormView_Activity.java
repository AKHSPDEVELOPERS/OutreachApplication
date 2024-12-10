package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.ChildOPDActivities;

import android.content.Context;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;

import org.json.JSONException;
import org.json.JSONObject;

public class Child_OPDServiceFormView_Activity extends AppCompatActivity {

    Context ctx = Child_OPDServiceFormView_Activity.this;


    EditText etServiceName, etRate, etDiscount, etTotalAmount;
    Spinner spDoctor;


    String mother_uid, added_on;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child__opdservice_form_view);

        mother_uid = getIntent().getExtras().getString("u_id");
        added_on = getIntent().getExtras().getString("added_on");


        //EditText
        etRate = findViewById(R.id.et_Rate);
        etServiceName = findViewById(R.id.et_ServiceName);
        etDiscount = findViewById(R.id.et_Discount);
        etTotalAmount = findViewById(R.id.et_TotalAmount);


        //Spinner
        spDoctor = findViewById(R.id.sp_Doctor);


        spinner_data();

    }

    private void spinner_data() {

//////////////////////Select spPerformedBy  ////////////////////////////////////
        try {

            Utils.setSpinnerPerformedBy(ctx, spDoctor);
            spDoctor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000333", "Error spDoctor:  " + e.getMessage());
        }
    }


    @Override
    protected void onResume() {
        super.onResume();


        try {
            Lister ls = new Lister(ctx);
            ls.createAndOpenDB();
            String[][] mData = ls.executeReader("SELECT service_name,performed_by, metadata,total_amount from SERVICESPROVIDED" +
                    " where member_uid='" + mother_uid + "' AND added_on = '" + added_on + "'");
            Log.d("000256", "Length: " + mData.length);

            etServiceName.setEnabled(false);
            etDiscount.setEnabled(false);
            etRate.setEnabled(false);
            etTotalAmount.setEnabled(false);
            spDoctor.setEnabled(false);


            String selectedService = "";

            for (int i = 0; i < mData.length; i++) {

                Log.d("000256", "SERVICES NAME: " + mData[i][0]);

                if (selectedService == "") {
                    selectedService = mData[i][0];
                    Log.d("000256", "selectedService IF: " + selectedService);
                } else {
                    selectedService += "\n" + mData[i][0];
                    Log.d("000256", "selectedService  ELSE: " + selectedService);
                }
            }
            String rate, discount;

            // Check if metadata (JSON) exists
            if (mData[0][2] != null) {
                try {
                    // Parse the JSON string from the metadata column
                    JSONObject metadataJson = new JSONObject(mData[0][2]);


                    rate = metadataJson.optString("Rate", "");
                    Log.d("000888", "Rate: " + rate);

                    discount = metadataJson.optString("Discount", "");
                    Log.d("000888", "Discount: " + discount);


                } catch (JSONException e) {
                    e.printStackTrace();
                   rate = null;
                    discount = null;
                }
            } else {
                rate = null;
                discount = null;
            }


            etServiceName.setText(selectedService);
            etRate.setText(rate);
            etDiscount.setText(discount);
            etTotalAmount.setText(mData[0][3]);
            spDoctor.setSelection(Integer.parseInt(mData[0][1]) + 1);

        } catch (Exception e) {
            Log.d("000369", "Err: " + e.getMessage());
            Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
        }

    }
}
