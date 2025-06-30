package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.Pharmacy;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.print.PrintHelper;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring.Child_GrowthMonitorRecordList_Activity;
import com.akdndhrc.outreach_app.NothingSelectedSpinnerAdapter;
import com.akdndhrc.outreach_app.R;
import com.akdndhrc.outreach_app.Utils;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class Child_PharmacyFormView_Activity extends AppCompatActivity {


    Context ctx = Child_PharmacyFormView_Activity.this;
    Button btn_submit;

    EditText etMedicinePrice, etSelectMedicine, etSelectDate;

    ImageView iv_delete, iv_receipt;

    String child_uid, TodayDate, login_useruid, added_on, child_name, child_age, child_gender;;

    ArrayList<String> arrayList_SelectedMedicine = new ArrayList<>();

    ArrayList<String> arrayList_PreviewMedicine = new ArrayList<>();
    ArrayList<String> arrayList_Rates = new ArrayList<>();

    ArrayAdapter<String> adapter;
    int amount = 0;

    String mData[][];
    JSONObject jsonObject;

    Lister ls;

    ProgressDialog progressdialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_form_view);

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this, Child_PharmacyFormView_Activity.class));


        child_uid = getIntent().getExtras().getString("u_id");
        added_on = getIntent().getExtras().getString("added_on");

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
        iv_delete = findViewById(R.id.iv_delete);
        iv_receipt = findViewById(R.id.iv_receipt);


        etSelectDate = findViewById(R.id.etSelectDate);
        etMedicinePrice = findViewById(R.id.etMedicinePrice);
        etSelectMedicine = findViewById(R.id.etSelectMedicine);

        //Button
        btn_submit = findViewById(R.id.btn_submit);
        btn_submit.setVisibility(View.GONE);

        iv_receipt.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.d("000123", "Receipt Clicked");
                        generateReceipt();
                    }
                }
        );

        iv_delete.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.d("000123", "Receipt Clicked");
                        deleteService();
                    }
                }
        );

    }

    void generateReceipt() {

        try {

            // Load logo into base64
            Bitmap bitmap = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.receipt_logo);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            byte[] imageBytes = baos.toByteArray();

            String base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP);

            // Dates and user info
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            Calendar calendar = Calendar.getInstance();

            String bill_date = dateFormat.format(calendar.getTime());
            String bill_time = timeFormat.format(calendar.getTime());

            String mData_Profile[][] = ls.executeReader("Select mr_no, name, dob from REGISTRATION where member_uid='" + child_uid + "'");
            String mData_UserName[][] = ls.executeReader("Select username from USERS where uid='" + login_useruid + "'");

            SimpleDateFormat printDateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.US);
            String printDate = printDateFormat.format(new Date());

            String[] names = jsonObject.getString("MedicineName").split(", ");
            String[] prices = jsonObject.getString("MedicinePrice").split(", ");
            String[] quantities = jsonObject.getString("MedicineQuantity").split(", ");

            // ------------------------------
            // Receipt for Bluetooth printer
            // ------------------------------
            StringBuilder printerReceipt = new StringBuilder();

            printerReceipt.append("<IMAGE>1#").append(base64Image).append(";");
            printerReceipt.append("<BAF>");
            printerReceipt.append("\u001B" + "E" + (char) 1);
            printerReceipt.append("                 Shoghore EFHC\n");
            printerReceipt.append("\u001B" + "E" + (char) 0);

            printerReceipt.append("         Pharmacy Cash Receipt-(Duplicate)\n\n\n");

            printerReceipt.append("Date: ").append(bill_date).append("\n");
            printerReceipt.append("Name: ").append(mData_Profile[0][1]).append("\n");
            printerReceipt.append("Type: Pharmacy\n\n");

            printerReceipt.append("-----------------------------------------------\n");
            printerReceipt.append("Item                      Qty    Price   Amt   \n");
            printerReceipt.append("-----------------------------------------------\n");

            for (int i = 0; i < names.length; i++) {
                if (names[i].trim().isEmpty()) continue;

                String name = names[i];
                String priceStr = (i < prices.length) ? prices[i].trim() : "0.0";
                String qtyStr = (i < quantities.length) ? quantities[i].trim() : "0";

                double price = Double.parseDouble(priceStr.isEmpty() ? "0.0" : priceStr);
                int qty = Integer.parseInt(qtyStr.isEmpty() ? "0" : qtyStr);
                double amount = price * qty;

                printerReceipt.append(formatLine(name, qty, price, amount));
            }
            printerReceipt.append("-----------------------------------------------\n");
            printerReceipt.append("Total Amount:                      ").append(jsonObject.getString("TotalPrice")).append("\n");
            printerReceipt.append("-----------------------------------------------\n\n\n");

            printerReceipt.append("Computer generated receipt signature not\nrequired\n");
            printerReceipt.append("Printed by: ").append(mData_UserName[0][0])
                    .append(" on ").append(printDate).append("\n");
            printerReceipt.append("* Drugs are dispensed at company approved\n  prices.\n");
            printerReceipt.append("* Medicine will not be return without cash\n  receipt\n\n");
            printerReceipt.append("A Unit of Aga Khan Health Service, Pakistan\n");
            printerReceipt.append("Licensed Under Section 42 of Companies Act 2017\n");
            printerReceipt.append("Registered Office: House # 7,8, and 9,\nNoorani Villas,");
            printerReceipt.append("227 Heigh Street, D-Cruze Road,\nGarden East Karachi.\n");
            printerReceipt.append("Phone: +92(021)32244591-97\n");

            printerReceipt.append((char) 0x1D);
            printerReceipt.append((char) 0x56);
            printerReceipt.append((char) 0x00);

            String dataToPrint = printerReceipt.toString();

            // ----------------------------------------
            // Receipt for HTML preview (WebView)
            // ----------------------------------------

            StringBuilder htmlReceipt = new StringBuilder();

            htmlReceipt.append("<html><body style='font-family: monospace;'>");

            // Add logo in HTML as <img>
            htmlReceipt.append("<div style='text-align: center;'>")
                    .append("<img src=\"data:image/png;base64,")
                    .append(base64Image)
                    .append("\" width=\"80\" />")
                    .append("</div>");

            htmlReceipt.append("<pre>");
            htmlReceipt.append("              Shoghore EFHC\n");
            htmlReceipt.append("         Pharmacy Cash Receipt-(Duplicate)\n\n\n");

            htmlReceipt.append("Date: ").append(bill_date).append("\n");
            htmlReceipt.append("Name: ").append(mData_Profile[0][1]).append("\n");
            htmlReceipt.append("Type: Pharmacy\n\n");

            htmlReceipt.append("-----------------------------------------------\n");
            htmlReceipt.append("Item                      Qty    Price   Amt   \n");
            htmlReceipt.append("-----------------------------------------------\n");

            for (int i = 0; i < names.length; i++) {
                if (names[i].trim().isEmpty()) continue;

                String name = names[i];
                String priceStr = (i < prices.length) ? prices[i].trim() : "0.0";
                String qtyStr = (i < quantities.length) ? quantities[i].trim() : "0";

                double price = Double.parseDouble(priceStr.isEmpty() ? "0.0" : priceStr);
                int qty = Integer.parseInt(qtyStr.isEmpty() ? "0" : qtyStr);
                double amount = price * qty;

                htmlReceipt.append(formatLine(name, qty, price, amount));
            }

            htmlReceipt.append("-----------------------------------------------\n");
            htmlReceipt.append("Total Amount:                      ").append(jsonObject.getString("TotalPrice")).append("\n");
            htmlReceipt.append("-----------------------------------------------\n\n\n");

            htmlReceipt.append("Computer generated receipt signature not\nrequired\n");
            htmlReceipt.append("Printed by: ").append(mData_UserName[0][0])
                    .append(" on ").append(printDate).append("\n");
            htmlReceipt.append("* Drugs are dispensed at company approved\n  prices.\n");
            htmlReceipt.append("* Medicine will not be return without cash\n  receipt\n\n");
            htmlReceipt.append("A Unit of Aga Khan Health Service, Pakistan\n");
            htmlReceipt.append("Licensed Under Section 42 of Companies Act 2017\n");
            htmlReceipt.append("Registered Office: House # 7,8, and 9,\nNoorani Villas,");
            htmlReceipt.append("227 Heigh Street, D-Cruze Road,\nGarden East Karachi.\n");
            htmlReceipt.append("Phone: +92(021)32244591-97\n");

            htmlReceipt.append("</pre>");
            htmlReceipt.append("</body></html>");

            String dataToShowInWebView = htmlReceipt.toString();

            // Show the HTML preview instead of printing directly
            showPrintPreviewDialog(dataToShowInWebView, dataToPrint);

        } catch (Exception e) {
            Log.d("000123", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something went wrong!", Toast.LENGTH_SHORT).show();
        }
    }
    private void showPrintPreviewDialog(String htmlData, String dataToPrint) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_receipt_preview, null);
        builder.setView(view);

        WebView webView = view.findViewById(R.id.receiptWebView);
        RelativeLayout btnPrint = view.findViewById(R.id.rl_Print);
        RelativeLayout btnCancel = view.findViewById(R.id.rl_Cancel);

        // load HTML receipt
        webView.loadDataWithBaseURL(
                null,
                htmlData,
                "text/html",
                "UTF-8",
                null
        );

        AlertDialog dialog = builder.create();

        btnPrint.setOnClickListener(v -> {
            printWithBluetoothApp(dataToPrint);
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
        });

        dialog.show();
    }

    private String formatLine(String name, int qty, double price, double amount) {
        // Limit name to 24 chars for receipt width
        if (name.length() > 24) {
            name = name.substring(0, 24);
        }

        return String.format("%-24s %3d %7.2f %6.2f\n", name, qty, price, amount);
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
    protected void onResume() {
        super.onResume();

        try {

            ls = new Lister(ctx);
            ls.createAndOpenDB();

            mData = ls.executeReader("Select metadata,record_date from PHARMACY where member_uid = '" + child_uid + "' and added_on = '" + added_on + "'");

            etSelectDate.setEnabled(false);
            etSelectDate.setTextColor(ctx.getResources().getColor(R.color.grey_color));

            etMedicinePrice.setEnabled(false);
            etMedicinePrice.setTextColor(ctx.getResources().getColor(R.color.grey_color));

            etSelectMedicine.setEnabled(false);
            etSelectMedicine.setTextColor(ctx.getResources().getColor(R.color.grey_color));

            jsonObject = new JSONObject(mData[0][0]);

            etSelectDate.setText(jsonObject.getString("SelectedDate"));
            etSelectMedicine.setText(jsonObject.getString("NameWithQuantity"));
            etMedicinePrice.setText("Rs " + jsonObject.getString("TotalPrice"));

            Log.d("000100", "mData: " + mData[0][0]);


        } catch (Exception e) {
            Log.d("000100", "Error: " + e.getMessage());
            Toast.makeText(ctx, "Something Wrong !!!", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

    private void deleteService() {
        android.app.AlertDialog.Builder dialogBuilder = new android.app.AlertDialog.Builder(ctx);
        dialogBuilder.setIcon(ctx.getResources().getDrawable(R.drawable.ic_exit_to_app_black_24dp));
        dialogBuilder.setMessage("Are you sure you want to delete this service?");
        dialogBuilder.setPositiveButton("Yes", null);
        dialogBuilder.setNegativeButton("No", null);

        final android.app.AlertDialog alertDialog = dialogBuilder.create();
        alertDialog.show();

        Button positiveButton = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
        // override the text color of positive button
        positiveButton.setTextColor(getResources().getColor(R.color.dark_blue_color));

        positiveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                try {
                    String delete = "DELETE from PHARMACY where member_uid='" + child_uid + "' and added_on='" + added_on + "'";
                    Boolean query = ls.executeNonQuery(delete);
                    Log.d("000444", "DELETED Query: " + query);

                    if (query == true) {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.pharmacy_layout), "Form deleted successfully", Snackbar.LENGTH_SHORT);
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
                                Intent returnIntent = new Intent();
                                setResult(RESULT_OK, returnIntent);
                                finish();

                            }
                        }, 1200);
                    } else {
                        alertDialog.dismiss();
                        final Snackbar snackbar = Snackbar.make(findViewById(R.id.pharmacy_layout), "Something wrong", Snackbar.LENGTH_SHORT);
                        View mySbView = snackbar.getView();
                        mySbView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                        mySbView.setBackgroundColor(ctx.getResources().getColor(android.R.color.black));
                        TextView textView = mySbView.findViewById(com.google.android.material.R.id.snackbar_text);
                        textView.setTextColor(Color.WHITE);
                        textView.setTextSize(15);
                        textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_close_black_24dp, 0);
                        textView.setCompoundDrawablePadding(10);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            textView.setCompoundDrawableTintList(ctx.getResources().getColorStateList(R.color.dark_blue_color));
                        }
                        snackbar.setDuration(2000);
                        snackbar.show();
                    }
                } catch (Exception e) {
                    Log.d("000444", "DELETED Err: " + e.getMessage());
                }
            }
        });

        Button negativeButton = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        // override the text color of negative button
        negativeButton.setTextColor(getResources().getColor(R.color.grey_color));
        // provides login_dialog_shape implementation to negative button click
        negativeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toast.makeText(getApplicationContext(),"Work ok Cancel",Toast.LENGTH_SHORT).show();
                alertDialog.dismiss();
            }
        });
    }

}