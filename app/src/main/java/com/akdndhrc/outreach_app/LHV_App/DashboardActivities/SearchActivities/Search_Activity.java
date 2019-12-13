package com.akdndhrc.outreach_app.LHV_App.DashboardActivities.SearchActivities;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.LHV_App.HomePage_Activity;
import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.R;




public class Search_Activity extends AppCompatActivity {

    Context ctx = Search_Activity.this;
    ImageView iv_idcard, iv_smartphone, iv_close, iv_qrcode;
    EditText et_idcard_number, et_phone_number;
    Button btnContinue;
    ImageView iv_navigation_drawer, iv_home;
    String[][] mData;
    public Dialog alertDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        //ImageView
        iv_idcard = findViewById(R.id.iv_idcard);
        iv_smartphone = findViewById(R.id.iv_smartphone);
        iv_qrcode = findViewById(R.id.iv_qrcode);


        //ImageView
        iv_navigation_drawer = findViewById(R.id.iv_navigation_drawer);
        iv_home = findViewById(R.id.iv_home);
        //  iv_home.setVisibility(View.GONE);
        iv_navigation_drawer.setVisibility(View.GONE);


        iv_idcard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_SearchWithIDCard();
            }
        });


        iv_qrcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                startActivity(new Intent(ctx,Search_QRCode_Activity.class));
            }
        });


        iv_smartphone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_SearchWithPhoneNumber();
            }
        });


        iv_navigation_drawer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ctx, "Navigation", Toast.LENGTH_SHORT).show();
            }
        });

        iv_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent = new Intent(ctx, HomePage_Activity.class);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(newIntent);
            }
        });

    }

    public void Dialog_SearchWithIDCard() {
        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View promptView = layoutInflater.inflate(R.layout.dialog_search_with_idcard_layout, null);

        final AlertDialog alertD = new AlertDialog.Builder(this).create();

        et_idcard_number = (EditText) promptView.findViewById(R.id.et_idcard_number);
        iv_close = (ImageView) promptView.findViewById(R.id.iv_close);
        btnContinue = (Button) promptView.findViewById(R.id.btnContinue);

        et_idcard_number.addTextChangedListener(new TextWatcher() {
            int prev = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                prev = et_idcard_number.getText().toString().length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
                if ((prev < length) && (length == 5 || length == 13)) {
                    String data = et_idcard_number.getText().toString();
                    et_idcard_number.setText(data + "-");
                    et_idcard_number.setSelection(length + 1);
                }
            }
        });

        alertD.setView(promptView);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();


        iv_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertD.dismiss();

               // et_idcard_number.onEditorAction(EditorInfo.IME_ACTION_DONE);

            }
        });

      /*  et_idcard_number.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                boolean handled = false;
                if (actionId == EditorInfo.IME_ACTION_SEND) {
                    Toast.makeText(ctx, "OKKK", Toast.LENGTH_SHORT).show();
                    handled = true;
                }
                return handled;
            }
        });
*/

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {

                et_idcard_number.onEditorAction(EditorInfo.IME_ACTION_DONE);

                if (et_idcard_number.getText().toString().isEmpty()) {
                    Toast.makeText(ctx, "Please enter the CNIC Number.", Toast.LENGTH_SHORT).show();
                    return;
                }

//                try {
//                    InputMethodManager imm = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
//                    imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
//                } catch (Exception e) {
//                    // TODO: handle exception
//                }

                alertD.dismiss();
                try {
                    Log.d("000777", "ON BACkGROUND: ");
                    alertDialog = new Dialog(ctx);
                    LayoutInflater layout = LayoutInflater.from(ctx);
                    final View dialogView = layout.inflate(R.layout.loading_dialog_layout, null);

                    alertDialog.setContentView(dialogView);
                    alertDialog.setCanceledOnTouchOutside(false);
                    alertDialog.setCancelable(false);
                    alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                    alertDialog.show();

                    Thread.sleep(500);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        Log.d("Search_code", "work");
                        try {
                            Lister ls = new Lister(Search_Activity.this);
                            ls.createAndOpenDB();

                            mData = ls.executeReader("Select count(*) from REGISTRATION where cnic_number LIKE '%" + et_idcard_number.getText().toString().trim() + "%'");

                            /*for (int i = 0; i < mData.length; i++) {
                                Log.d("000777", "FULL NAME: " + mData[i][0]);
                            }*/

                            if (Integer.parseInt(mData[0][0]) > 0) {
                                Log.d("000777", "IF Count NicNO: " + mData[0][0]);
                                SharedPreferences settings = getSharedPreferences("shared_preference", MODE_PRIVATE);
                                // Writing data to SharedPreferences
                                SharedPreferences.Editor editor = settings.edit();
                                editor.putString("nic_number", et_idcard_number.getText().toString());
                                editor.putString("type", "srch_nicnumber");
                                editor.commit();

                                Log.d("000777", "work");

                                Intent intent = new Intent(ctx, Search_MemberList_Activity.class);
                                startActivity(intent);
                                alertDialog.dismiss();

                            } else {
                                Log.d("000777", "ELSE Count NicNO: " + mData[0][0]);
                                alertDialog.dismiss();
                                alertD.show();
                             Toast.makeText(ctx, "No Member found for this CNIC Number.", Toast.LENGTH_LONG).show();
                               /* final Snackbar snackbar = Snackbar.make(findViewById(R.id.search_activity), "No Member found for this CNIC Number.", Snackbar.LENGTH_LONG);
                                snackbar.show();*/

                            }

                        } catch (Exception e) {
                            alertDialog.dismiss();
                            alertD.show();
                            Toast.makeText(ctx, "Please enter the correct CNIC Number.", Toast.LENGTH_LONG).show();
                            Log.d("000777", "ERROR: " + e.getMessage());

                        }
                    }
                }, 2000);

            }
        });


    }


    public void Dialog_SearchWithPhoneNumber() {

        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View promptView = layoutInflater.inflate(R.layout.dialog_search_with_phonenumber_layout, null);

        final AlertDialog alertD = new AlertDialog.Builder(this).create();

        et_phone_number = (EditText) promptView.findViewById(R.id.et_phone_number);
        iv_close = (ImageView) promptView.findViewById(R.id.iv_close);
        btnContinue = (Button) promptView.findViewById(R.id.btnContinue);

        et_phone_number.addTextChangedListener(new TextWatcher() {
            int previous = 0;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                previous = et_phone_number.getText().toString().length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
                if ((previous < length) && (length == 4)) {
                    String data = et_phone_number.getText().toString();
                    et_phone_number.setText(data + "-");
                    et_phone_number.setSelection(length + 1);
                }
            }
        });


        alertD.setView(promptView);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();


        iv_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertD.dismiss();
            }
        });

        btnContinue.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                et_phone_number.onEditorAction(EditorInfo.IME_ACTION_DONE);
                if (et_phone_number.getText().toString().isEmpty()) {
                    Toast.makeText(ctx, "Please enter the Phone Number.", Toast.LENGTH_SHORT).show();
                    return;
                }

                alertD.dismiss();
                try {
                    Log.d("000777", "ON BACkGROUND: ");
                    alertDialog = new Dialog(ctx);
                    LayoutInflater layout = LayoutInflater.from(ctx);
                    final View dialogView = layout.inflate(R.layout.loading_dialog_layout, null);

                    alertDialog.setContentView(dialogView);
                    alertDialog.setCanceledOnTouchOutside(false);
                    alertDialog.setCancelable(false);
                    alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                    alertDialog.show();

                    Thread.sleep(500);
                } catch (Exception e) {
                    e.printStackTrace();
                }


                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        Log.d("Search_code", "work");
                        try {
                            Lister ls = new Lister(Search_Activity.this);
                            ls.createAndOpenDB();

                            mData = ls.executeReader("Select count(*) from REGISTRATION where phone_number LIKE '%" + et_phone_number.getText().toString().trim() + "%'");

                       /*    for (int i = 0; i < mData.length; i++) {
                                Log.d("000777", "FULL NAME: " + mData[i][0]);
                            }
*/

                            if (Integer.parseInt(mData[0][0]) > 0) {
                                Log.d("000777", "IF Count PhoneNo: " + mData[0][0]);
                                SharedPreferences settings = getSharedPreferences("shared_preference", MODE_PRIVATE);
                                // Writing data to SharedPreferences
                                SharedPreferences.Editor editor = settings.edit();
                                editor.putString("phone_number", et_phone_number.getText().toString());
                                editor.putString("type", "srch_phonenumber");
                                editor.commit();

                                Log.d("000777", "work");

                                Intent intent = new Intent(ctx, Search_MemberList_Activity.class);
                                startActivity(intent);
                                alertDialog.dismiss();

                            } else {
                                Log.d("000777", "ELSE Count PhoneNo: " + mData[0][0]);
                                alertDialog.dismiss();
                                alertD.show();
                                Toast.makeText(ctx, "No Member found for this Phone Number.", Toast.LENGTH_LONG).show();
                            }


                        } catch (Exception e) {
                            alertDialog.dismiss();
                            alertD.show();
                            Toast.makeText(ctx, "Please enter the correct Phone Number.", Toast.LENGTH_LONG).show();
                            Log.d("000777", "ERROR: " + e.getMessage());

                        }
                    }
                }, 2000);

            }
        });


    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();

//        ClassListener.mSlideMenu.close(false);
        startActivity(new Intent(ctx, HomePage_Activity.class));
    }


}
