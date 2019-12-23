package com.akdndhrc.outreach_app.Adapter;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.akdndhrc.outreach_app.R;
import com.rey.material.widget.CheckBox;

import java.util.ArrayList;

public class Listview_Adapter extends BaseAdapter {
    private Context ctx;
    //    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    ArrayList<String> arrayListDate;
    ArrayList<String> activity;
    ArrayList<Integer> position;
    ArrayList<String> activity_id;
    ArrayList<String> activity_month;
    ArrayList<String> activity_year;
    ArrayList<String> activity_status;
    String uid;
    Dialog alertDialog;
    boolean mFlag;
    static public ArrayList<String> arrayList;
    static public ArrayList<Integer> arrayPos = null;
    private LayoutInflater inflater = null;

    ProgressBar pb;
    TextView tvTitle;
    ImageView iv_success;

    // Constructor
    public Listview_Adapter(Context ctx, ArrayList<String> activity, ArrayList<Integer> position) {
        this.ctx = ctx;
        this.activity = activity;
        this.position = position;

        inflater = (LayoutInflater) ctx.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }


    public int getCount() {
        return activity.size();
    }

    public Object getItem(int position) {
        return null;
    }

    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(final int pos, View row, ViewGroup viewGroup) {

        final ViewHolder holder;
        if (row == null) {
            holder = new ViewHolder();

            row = inflater.inflate(R.layout.custom_lv_layout, null);
            holder.list_background = row.findViewById(R.id.rl_background);
            holder.activities_lv = row.findViewById(R.id.activityname);
            holder.checkbox = row.findViewById(R.id.checkbox);



            if(position != null) {
                Log.d("000888", "if: "+position);
                for (int i = 0; i < position.size(); i++) {
                    if (pos == position.get(i)) {
                        holder.checkbox.setChecked(true);
                        Log.d("000888", "getView: "+position);
                    }
                }
            }
            else{
                Log.d("000888", "else: "+position);
            }

            arrayList= new ArrayList<>();
           arrayPos= new ArrayList<>();


           for(int i=0; i<getCount(); i++) {
               holder.checkbox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                   @Override
                   public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                       if (b) {
                           arrayList.add(activity.get(pos));
                           arrayPos.add(pos);
                           Log.d("000999", "onClick: " + activity.get(pos));
                           Log.d("000999", "getView: " + arrayList);
                           Log.d("000999", "getView: " + arrayPos);
                       } else if (!b) {
                           arrayList.remove(activity.get(pos));
                           arrayPos.remove(((Integer.valueOf(pos))));
                           Log.d("000999", "getView: " + arrayList);
                           Log.d("000999", "getView: " + arrayPos);

                       }
                   }
               });
           }





            row.setTag(holder);

        } else {
            holder = (ViewHolder) row.getTag();
        }

        holder.activities_lv.setText(activity.get(pos));



        return row;
    }




    static class ViewHolder {
        TextView activities_lv;
        RelativeLayout list_background;
        CheckBox checkbox;
    }

}

