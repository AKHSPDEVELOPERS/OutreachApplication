package com.akdndhrc.outreach_app.LHV_App.ChildDashboardActivities.GrowthMonitoring;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.akdndhrc.outreach_app.DatabaseFiles.Lister;
import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;

public class ExtraActivity extends AppCompatActivity {

    private ArrayList<String> selectedItemsWithCategory;
    private ListView selectedItemsListView;
    private ArrayAdapter<String> selectedItemsAdapter;

    // Declare Lister object for database operations
    private Lister ls;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_extra);

        // Initialize Lister and open the database
        ls = new Lister(ExtraActivity.this);
        ls.createAndOpenDB();

        selectedItemsWithCategory = new ArrayList<>();

        Button openDialogButton = findViewById(R.id.open_dialog_button);
        selectedItemsListView = findViewById(R.id.selected_items_list);

        // Adapter for showing the selected items with category
        selectedItemsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, selectedItemsWithCategory);
        selectedItemsListView.setAdapter(selectedItemsAdapter);

        openDialogButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCustomDialog();
            }
        });
    }

    private void showCustomDialog() {
        // Create dialog
        AlertDialog alertD = new AlertDialog.Builder(ExtraActivity.this).create();
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_what_problem, null);
        alertD.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        alertD.setView(dialogView);

        alertD.setCanceledOnTouchOutside(false);
        alertD.setCancelable(false);
        alertD.show();


        alertD.setView(dialogView);

        Spinner spinner = dialogView.findViewById(R.id.spWhatProblem);
        ListView listView = dialogView.findViewById(R.id.lv);
        TextView doneButton = dialogView.findViewById(R.id.tvDone);
        TextView cancelButton = dialogView.findViewById(R.id.tvCancel);

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertD.dismiss();
            }
        });

        // Fetch categories from the database using the updated query
        final String[][] mData_service = ls.executeReader("SELECT assessment_name FROM DIC_ASSESSMENT GROUP BY UPPER(assessment_name)");

        // Prepare category names for the spinner
        ArrayList<String> categories = new ArrayList<>();
        for (int i = 0; i < mData_service.length; i++) {
            categories.add(mData_service[i][0]);  // mData_service[i][0] is 'assessment_name'
        }

        // Set Spinner Adapter
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        // Fetch initial items based on the first spinner selection
        updateListView(listView, categories.get(0));

        // Spinner item selected listener
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = categories.get(position);
                updateListView(listView, selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Done button click listener
        doneButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Update the main activity's listview with the selected items
                selectedItemsAdapter.notifyDataSetChanged();
                Toast.makeText(ExtraActivity.this, "Selected Items Saved", Toast.LENGTH_SHORT).show();
                alertD.dismiss();
            }
        });

    }

    private void updateListView(ListView listView, String selectedCategory) {
        // Fetch items based on the selected category using the updated query
        final String[][] mData = ls.executeReader("SELECT detail_name FROM DIC_ASSESSMENT WHERE assessment_name = '" + selectedCategory + "'");

        // Prepare items for the ListView
        ArrayList<String> items = new ArrayList<>();
        for (int i = 0; i < mData.length; i++) {
            items.add(mData[i][0]);  // mData[i][0] is 'detail_name'
        }

        ArrayAdapter<String> listAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, items);
        listView.setAdapter(listAdapter);
        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        // Restore previous selections
        for (int i = 0; i < items.size(); i++) {
            String itemWithCategory = items.get(i) + " (" + selectedCategory + ")";
            if (selectedItemsWithCategory.contains(itemWithCategory)) {
                listView.setItemChecked(i, true);
            }
        }

        // ListView item click listener
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = items.get(position);
                String itemWithCategory = selectedItem + " (" + selectedCategory + ")";

                if (selectedItemsWithCategory.contains(itemWithCategory)) {
                    selectedItemsWithCategory.remove(itemWithCategory); // Remove item if unselected
                } else {
                    selectedItemsWithCategory.add(itemWithCategory); // Add item if selected
                }
            }
        });
    }
}
