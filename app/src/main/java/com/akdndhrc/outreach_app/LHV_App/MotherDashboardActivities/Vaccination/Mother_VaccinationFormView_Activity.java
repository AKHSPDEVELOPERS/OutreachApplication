package com.akdndhrc.outreach_app.LHV_App.MotherDashboardActivities.Vaccination;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;

import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Mother_VaccinationFormView_Activity extends AppCompatActivity {


    Context ctx = Mother_VaccinationFormView_Activity.this;
    ImageView iv_editform,iv_receipt;
    Lister ls;

    Spinner spVaccineName, spAdministeredInHC;
    Button btn_submit;

    EditText etAdministeredDate, etFollowUpDate;


    String mother_uid, TodayDate, login_useruid, added_on,bill_id;

    ProgressBar pbProgress;

    Dialog alertDialog;
    JSONObject jsonObject;
    String[][] mData_Vaccination;

    String[][] mData_billing;
    String selectedService, selectedRates, print_servicesNameAndRates;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccination_form_view);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Mother_VaccinationFormView_Activity.class));


        mother_uid = getIntent().getExtras().getString("u_id");
        added_on = getIntent().getExtras().getString("added_on");
        bill_id = getIntent().getExtras().getString("bill_id");

        SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd");
        final Calendar c = Calendar.getInstance();
        TodayDate = dates.format(c.getTime());


        //Get shared USer name
        try {
            SharedPreferences prefelse = getApplicationContext().getSharedPreferences("UserLogin", 0); // 0 - for private mode
            String shared_useruid = prefelse.getString("login_userid", null); // getting String
            login_useruid = shared_useruid;


        } catch (Exception e) {
            Log.d("000123", "Shared Err:" + e.getMessage());
        }

        //ImageView
        iv_editform = findViewById(R.id.iv_editform);
        iv_receipt = findViewById(R.id.iv_receipt);
        pbProgress = findViewById(R.id.pbProgress);


        spVaccineName = findViewById(R.id.spVaccineName);
        spAdministeredInHC = findViewById(R.id.spAdministeredInHC);
        etAdministeredDate = findViewById(R.id.etAdministeredDate);
        etFollowUpDate = findViewById(R.id.etFollowUpDate);



        //Button
        btn_submit = findViewById(R.id.btn_submit);
        btn_submit.setVisibility(View.GONE);

        iv_receipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                print_receipt();
            }
        });

        iv_editform.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pbProgress.setVisibility(View.VISIBLE);

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        etAdministeredDate.setEnabled(true);
                        etFollowUpDate.setEnabled(true);
                        spVaccineName.setEnabled(true);
                        spAdministeredInHC.setEnabled(true);


                        etAdministeredDate.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));
                        etFollowUpDate.setTextColor(ctx.getResources().getColor(R.color.dark_blue_color));


                        btn_submit.setVisibility(View.VISIBLE);
                        pbProgress.setVisibility(View.GONE);
                        iv_editform.setVisibility(View.GONE);

                    }
                }, 1500);

            }
        });

        etAdministeredDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_AdministeredDate();
            }
        });

        etFollowUpDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_FollowUpDate();
            }
        });

        spinner_data();

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (spVaccineName.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Vaccine Name", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (etAdministeredDate.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Administered Date", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }

                if (spAdministeredInHC.getSelectedItemPosition() == 0) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Select Administered In HC", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }


                if (etFollowUpDate.getText().toString().isEmpty()) {
                    final Snackbar snackbar = Snackbar.make(v, "Please Enter Follow Up Date", Snackbar.LENGTH_SHORT);
                    snackbar.setDuration(2000);
                    snackbar.show();
                    return;
                }
                update_data(v);
            }
        });
    }


    public void update_data(final View v) {


        alertDialog = new Dialog(ctx);
        LayoutInflater layout = LayoutInflater.from(ctx);
        final View dialogView = layout.inflate(R.layout.loading_dialog_layout, null);

        alertDialog.setContentView(dialogView);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setCancelable(false);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        alertDialog.show();


        try {

            final String updated_added_on = String.valueOf(System.currentTimeMillis());

            SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Calendar c = Calendar.getInstance();
            final String updated_datetime = dates.format(c.getTime());

            if (jsonObject.has("lat")) {


                String[][] mData = ls.executeReader("select code,active,epi from MR_VACCINE where vaccine='" + spVaccineName.getSelectedItem().toString() + "'");


                jsonObject.put("VaccineName", "" + spVaccineName.getSelectedItem().toString());
                jsonObject.put("VaccineName_pos", "" + String.valueOf(spVaccineName.getSelectedItemPosition() - 1));
                jsonObject.put("VaccineCode", "" + mData[0][0]);
                jsonObject.put("VaccineActive", "" + mData[0][1]);
                jsonObject.put("VaccineEPI", "" + mData[0][2]);
                jsonObject.put("AdministeredInHC", "" + spAdministeredInHC.getSelectedItem().toString());
                jsonObject.put("AdministeredInHC_pos", "" + String.valueOf(spAdministeredInHC.getSelectedItemPosition() - 1));
                jsonObject.put("AdministeredDate", "" + etAdministeredDate.getText().toString());
                jsonObject.put("FollowUpDate", "" + etFollowUpDate.getText().toString());
                jsonObject.put("Updated_datetime", "" + updated_datetime);
                jsonObject.put("Updated_added_on", "" + updated_added_on);
                jsonObject.put("updated_addedBy", "" + login_useruid);
            }

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    try {

                        String update_record = "UPDATE VACCINATION SET " +
                                "vaccine_name='" + spVaccineName.getSelectedItem().toString() + "'," +
                                "administered_date='" + etAdministeredDate.getText().toString() + "'," +
                                "administered_hc='" + String.valueOf(spAdministeredInHC.getSelectedItemPosition() - 1) + "'," +
                                "follow_up_date='" + etFollowUpDate.getText().toString() + "'," +
                                "metadata='" + jsonObject.toString() + "'" +
                                "WHERE member_uid = '" + mother_uid + "' AND added_on = '" + added_on + "'";
                        ls.executeNonQuery(update_record);

                        Boolean res = ls.executeNonQuery(update_record);
                        Log.d("000100", "Updated Vaccination DAta: " + update_record);
                        Log.d("000100", "Query: " + res.toString());

                        if (res == true) {
                            final Snackbar snackbar = Snackbar.make(v, "Data updated successfully", Snackbar.LENGTH_SHORT);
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

                            Handler handler = new Handler();
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    alertDialog.dismiss();
                                    finish();
                                }
                            }, 1200);

                        } else {
                            alertDialog.dismiss();
                            final Snackbar snackbar = Snackbar.make(v, "Something wrong.", Snackbar.LENGTH_SHORT);
                            View mySbView = snackbar.getView();
                            mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                            mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                            TextView textView = mySbView.findViewById(com.google.android.material.R.id.snackbar_text);
                            textView.setTextColor(Color.WHITE);
                            textView.setTextSize(15);
                            textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_close_black_24dp, 0);
                            textView.setCompoundDrawablePadding(10);
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                textView.setCompoundDrawableTintList(ctx.getResources().getColorStateList(R.color.graph_red_color));
                            }
                            snackbar.setDuration(2000);
                            snackbar.show();
                        }

                    } catch (Exception e) {
                        alertDialog.dismiss();
                        Log.d("000654", " Error" + e.getMessage());
                    }
                }
            }, 3000);

        } catch (Exception e) {
            alertDialog.dismiss();
            //  Toast.makeText(ctx, "Error", Toast.LENGTH_SHORT).show();
            Log.d("000654", " Error" + e.getMessage());
        }


    }
    private void spinner_data() {


        try {

            Utils.setSpinneerMRVaccine(ctx, spVaccineName);
            spVaccineName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000666", "Error spVaccineName:  " + e.getMessage());
        }


        //////////////////////Select spExclusive Breast Feeding  ////////////////////////////////////
        try {
            final ArrayAdapter<CharSequence> adptr_exbf = ArrayAdapter.createFromResource(this, R.array.array_exclusive_breast_feeding, android.R.layout.simple_spinner_item);
            adptr_exbf.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spAdministeredInHC.setAdapter(
                    new NothingSelectedSpinnerAdapter(
                            adptr_exbf,
                            R.layout.sp_title_referred,
                            this)
            );


            spAdministeredInHC.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

            });
        } catch (Exception e) {
            Log.d("000666", "Error spReferBy:  " + e.getMessage());
        }

    }

    public void Dialog_AdministeredDate() {


        final Calendar c = Calendar.getInstance();
        int mYear = c.get(Calendar.YEAR);
        int mMonth = c.get(Calendar.MONTH);
        int mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(ctx, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {
                        String selected_month, selected_day, selected_year = "null";
                        if (monthOfYear <= 8) {

                            selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("000987", "IF Selected Month: " + selected_month);

                        } else {
                            selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("000987", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                            selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("000987", "IF Selected Day: " + selected_day);

                        } else {
                            selected_day = String.valueOf(dayOfMonth);
                            Log.d("000987", "ELSE Selected Day: " + selected_day);
                        }
                        selected_year = String.valueOf(year);
                        Log.d("000987", "Selected Year: " + selected_year);

                        etAdministeredDate.setText(selected_year + "-" + selected_month + "-" + selected_day);
                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    public void Dialog_FollowUpDate() {

        String dateString = etFollowUpDate.getText().toString();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Parse the string into a Date object
        Date date = null;
        try {
            date = sdf.parse(dateString);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

        // Create a Calendar instance and set the parsed date
        Calendar c = Calendar.getInstance();
        if (date != null) {
            c.setTime(date);
        }

        int mYear = c.get(Calendar.YEAR);
        int mMonth = c.get(Calendar.MONTH);
        int mDay = c.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog datePickerDialog = new DatePickerDialog(ctx, R.style.DatePickerDialog,
                new DatePickerDialog.OnDateSetListener() {

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {
                        String selected_month, selected_day, selected_year = "null";
                        if (monthOfYear <= 8) {

                            selected_month = "0" + String.valueOf(monthOfYear + 1);

                            Log.d("000987", "IF Selected Month: " + selected_month);

                        } else {
                            selected_month = String.valueOf(monthOfYear + 1);
                            Log.d("000987", "ELSE Selected Month: " + selected_month);
                        }
                        if (dayOfMonth <= 9) {

                            selected_day = "0" + String.valueOf(dayOfMonth);
                            Log.d("000987", "IF Selected Day: " + selected_day);

                        } else {
                            selected_day = String.valueOf(dayOfMonth);
                            Log.d("000987", "ELSE Selected Day: " + selected_day);
                        }
                        selected_year = String.valueOf(year);
                        Log.d("000987", "Selected Year: " + selected_year);

                        etFollowUpDate.setText(selected_year + "-" + selected_month + "-" + selected_day);
                    }
                }, mYear, mMonth, mDay);
        // datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        try {

            ls = new Lister(ctx);
            ls.createAndOpenDB();

            mData_Vaccination = ls.executeReader("Select metadata,record_date from VACCINATION where member_uid = '" + mother_uid + "' and added_on = '" + added_on + "'");

            etAdministeredDate.setEnabled(false);
            etFollowUpDate.setEnabled(false);
            etAdministeredDate.setTextColor(ctx.getResources().getColor(R.color.grey_color));
            etFollowUpDate.setTextColor(ctx.getResources().getColor(R.color.grey_color));


            spVaccineName.setEnabled(false);
            spAdministeredInHC.setEnabled(false);

            Log.d("000100", "mData_GM: " + mData_Vaccination.toString());

            jsonObject = new JSONObject(mData_Vaccination[0][0]);

            etAdministeredDate.setText(jsonObject.getString("AdministeredDate"));
            etFollowUpDate.setText(jsonObject.getString("FollowUpDate"));
            spVaccineName.setSelection(Integer.parseInt(jsonObject.getString("VaccineName_pos")) + 1);
            spAdministeredInHC.setSelection(Integer.parseInt(jsonObject.getString("AdministeredInHC_pos")) + 1);

        } catch (Exception e) {
            Log.d("000100", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something Wrong !!!", Toast.LENGTH_SHORT).show();
        }
    }

    private void print_receipt() {
        final Dialog alertDialog = new Dialog(ctx);
        LayoutInflater layout = LayoutInflater.from(ctx);
        final View dialogView = layout.inflate(R.layout.dialog_receipt, null);
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        alertDialog.setContentView(dialogView);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setCancelable(false);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        alertDialog.show();

        //Relative Layout
        RelativeLayout rl_Print = dialogView.findViewById(R.id.rl_Print);
        RelativeLayout rl_Cancel = dialogView.findViewById(R.id.rl_Cancel);

        //TextView
        TextView tvBillingId = dialogView.findViewById(R.id.tvBillingId);
        TextView tvType = dialogView.findViewById(R.id.tvType);
        TextView tvServiceName = dialogView.findViewById(R.id.tvServiceName);
        TextView tvConductedBy = dialogView.findViewById(R.id.tvConductedBy);
        TextView tvTotalRate = dialogView.findViewById(R.id.tvTotalRate);
        TextView tvTotalDiscount = dialogView.findViewById(R.id.tvTotalDiscount);


        try {
            mData_billing = ls.executeReader("SELECT t0.bill_id,t0.type,t0.service_name,t0.performed_by,t0.total_amount,t0.metadata,t1.name,t1.mr_no,t1.dob,t0.service_rate from SERVICESPROVIDED t0 " +
                    " INNER JOIN REGISTRATION t1 ON t0.member_uid =t1.member_uid" +
                    " where t0.member_uid='" + mother_uid + "' AND t0.bill_id ='" + bill_id + "'");
            Log.d("000256", "Length: " + mData_billing.length);

            jsonObject = new JSONObject(mData_billing[0][5]);
            selectedService = "";
            selectedRates = "";
            print_servicesNameAndRates = "";


            for (int i = 0; i < mData_billing.length; i++) {

                if (selectedService == "") {
                    selectedService = mData_billing[i][2];
                    selectedRates = mData_billing[i][9];
//                    print_servicesNameAndRates=  mData_billing[i][2]+"      "+" Rs " +mData_billing[i][9];
//                    if (mData_billing[i][])
                    print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "\n";

                    Log.d("000256", "selectedService IF: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate IF: " + print_servicesNameAndRates);


                } else {
                    selectedService += "\n" + mData_billing[i][2];
                    selectedRates += "\n" + mData_billing[i][9];
//                    print_servicesNameAndRates += "\n" + mData_billing[i][2]+"                 "+" Rs. " +mData_billing[i][9];
                    print_servicesNameAndRates += padddString(mData_billing[i][2], mData_billing[i][9]) + "\n";

                    Log.d("000256", "selectedService  ELSE: " + selectedService);
                    Log.d("000256", "selectedServiceAndRate ELSE: " + print_servicesNameAndRates);
                }
            }
            tvBillingId.setText(mData_billing[0][0]);
            tvType.setText(mData_billing[0][1]);
            tvServiceName.setText(selectedService);
            tvConductedBy.setText(jsonObject.getString("ConductedBy"));
            tvTotalDiscount.setText(jsonObject.getString("Discount"));
            tvTotalRate.setText(mData_billing[0][4] + " Rs");

        } catch (Exception e) {
            Log.d("000369", "Err: " + e.getMessage());
            Toast.makeText(ctx, "Something wrong !!", Toast.LENGTH_SHORT).show();
        }

        rl_Cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        rl_Print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();

                generateReceipt();
            }
        });
    }

    public void generateReceipt() {
        try {
            // Get current date and time
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            Calendar calendar = Calendar.getInstance();

            String bill_date = dateFormat.format(calendar.getTime());
            String bill_time = timeFormat.format(calendar.getTime());

            String dataToPrint = "<BAF>" +
                    "Date: " + bill_date + "                    Time: " + bill_time + "\n\n" +
                    "               Outreach Application\n\n" +

                    // Bill Details
                    "Bill#: " + bill_id + "\n" +
                    "MR Number: " + mData_billing[0][7] + "\n" +
                    "Patient Name: " + mData_billing[0][6] + "\n" +
                    "DOB: " + mData_billing[0][8] + "\n\n" +
                    "Type: Vaccination\n\n" +

                    "-----------------------------------------------\n" +
                    "Item                                  Price\n" +
                    "-----------------------------------------------\n" +

                    print_servicesNameAndRates +

                    "-----------------------------------------------\n" +
                    padddString("Subtotal", jsonObject.getString("Rate")) + "\n" +
                    padddString("Discount", jsonObject.getString("Discount")) + "\n" +

                    "-----------------------------------------------\n" +
                    padddString("Total", mData_billing[0][4]) + "\n" +

                    "-----------------------------------------------\n\n" +
                    "                    Thank You\n\n\n\n";

            // Print the receipt
            printWithBluetoothApp(dataToPrint);

        } catch (Exception e) {
            Log.d("ReceiptError", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something went wrong!", Toast.LENGTH_SHORT).show();
        }
    }

    public static String padddString(String item, String price) {
        int maxLineLength = 48; // Total line length allowed
        int priceLength = 10;  // Fixed length for the price column, including "Rs." prefix
        int itemMaxLength = maxLineLength - priceLength; // Maximum length for the item column

        StringBuilder result = new StringBuilder();

        // If the item length exceeds its maximum, split it into multiple lines
        if (item.length() > itemMaxLength) {
            String[] words = item.split(" ");
            StringBuilder line = new StringBuilder();

            for (String word : words) {
                if (line.length() + word.length() + 1 > itemMaxLength) {
                    result.append(line.toString().trim()).append("\n");
                    line.setLength(0); // Clear the line
                }
                line.append(word).append(" ");
            }
            result.append(line.toString().trim()); // Append the remaining text
        } else {
            result.append(item);
        }

        // Pad the last line with spaces and append the price
        String lastLine = result.toString().split("\n")[result.toString().split("\n").length - 1];
        int spaces = maxLineLength - (lastLine.length() + priceLength);
        for (int i = 0; i < spaces; i++) {
            result.append(" ");
        }
        result.append("Rs.").append(price.trim());

        return result.toString();
    }

    private void printWithBluetoothApp(String dataToPrint) {
        String packageName = "mate.bluetoothprint"; // App's package name

        if (isAppInstalled(packageName)) {
            // App is installed, proceed to print
            try {
                Intent intentPrint = new Intent();
                intentPrint.setAction(Intent.ACTION_SEND);
                intentPrint.setPackage(packageName); // Target the specific app
                intentPrint.putExtra(Intent.EXTRA_TEXT, dataToPrint);
                intentPrint.setType("text/plain");
                ctx.startActivity(intentPrint);
            } catch (Exception e) {
                Log.d("PrintError", "Error: " + e.getMessage());
            }
        } else {
            // App is not installed, redirect to Play Store
            Toast.makeText(ctx, "aaa", Toast.LENGTH_SHORT).show();
            redirectToPlayStore(packageName);
        }
    }

    private boolean isAppInstalled(String packageName) {
        try {
            PackageManager pm = ctx.getPackageManager();
            pm.getPackageInfo(packageName, PackageManager.GET_META_DATA);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d("isAppInstalled", "App not found: " + packageName);
            return false;
        } catch (Exception e) {
            Log.d("isAppInstalled", "Error checking app: " + e.getMessage());
            return false;
        }
    }


    private void redirectToPlayStore(String packageName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("market://details?id=" + packageName));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Exception e) {
            // If Play Store is unavailable, open in a browser
            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(browserIntent);
        }
    }
    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

}