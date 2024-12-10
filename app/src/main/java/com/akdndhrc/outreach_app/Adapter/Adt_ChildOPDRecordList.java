package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;
import java.util.HashMap;



public class Adt_ChildOPDRecordList extends BaseAdapter {
    private Context ctx;
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();

    private LayoutInflater inflater = null;

    // Constructor
    public Adt_ChildOPDRecordList(Context ctx, ArrayList<HashMap<String, String>> hashMapArrayList) {
        this.ctx = ctx;
        this.hashMapArrayList = hashMapArrayList;
        inflater = (LayoutInflater) ctx.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }


    public int getCount() {
        return hashMapArrayList.size();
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

            row = inflater.inflate(R.layout.custom_lv_child_opd_record_list_layout, null);
            holder.cnn_lv_tvNaam = row.findViewById(R.id.cnn_lv_tvNaam);
            holder.cnn_lv_tvFormCode = row.findViewById(R.id.cnn_lv_tvFormCode);
            holder.cnn_lv_tvDateTime = row.findViewById(R.id.cnn_lv_tvDateTime);
            holder.cnn_lv_rl_background = row.findViewById(R.id.cnn_lv_rl_background);

            row.setTag(holder);

        } else {
            holder = (ViewHolder) row.getTag();
        }

        if (pos % 2 == 0) {
            holder.cnn_lv_tvNaam.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("i")));
            holder.cnn_lv_tvDateTime.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("record_date")));

            if(hashMapArrayList.get(pos).get("form_code") == null) {
                holder.cnn_lv_tvFormCode.setText("");
            } else {
                holder.cnn_lv_tvFormCode.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("form_code")));
            }

        } else {


            holder.cnn_lv_tvNaam.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("i")));
            holder.cnn_lv_tvDateTime.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("record_date")));
            if(hashMapArrayList.get(pos).get("form_code") == null) {
                holder.cnn_lv_tvFormCode.setText("");
            } else {
                holder.cnn_lv_tvFormCode.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("form_code")));
            }
            holder.cnn_lv_rl_background.setBackgroundColor(ctx.getResources().getColor(R.color.color_white));

        }


        return row;
    }


    static class ViewHolder {
        TextView cnn_lv_tvNaam, cnn_lv_tvDateTime,cnn_lv_tvFormCode;
        RelativeLayout cnn_lv_rl_background;

    }


}