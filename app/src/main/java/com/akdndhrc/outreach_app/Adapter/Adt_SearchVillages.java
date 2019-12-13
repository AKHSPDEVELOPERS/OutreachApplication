package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.RelativeLayout;
import android.widget.TextView;


import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;
import java.util.HashMap;


public class Adt_SearchVillages extends BaseAdapter {
    Context ctx;
    ArrayList<HashMap<String, String>> arrayList;
    LayoutInflater inflater;


    public Adt_SearchVillages(Context ctx, ArrayList<HashMap<String, String>> arrayList) {
        this.ctx = ctx;
        this.arrayList = arrayList;
        inflater = (LayoutInflater) ctx.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return arrayList.size();
    }

    public Object getItem(int position) {
        return null;
    }

    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(final int position, View view, ViewGroup parent) {

        ViewHolder holder;
        if (view == null) {
            holder = new ViewHolder();

            view = inflater.inflate(R.layout.custom_lv_item_sync_module, null);
            holder.tvID = (TextView) view.findViewById(R.id.tvID);
            holder.tvFullName = (TextView) view.findViewById(R.id.tvName);
            holder.tvDateTime = (TextView) view.findViewById(R.id.tvDateTime);


            view.setTag(holder);
        } else {

            holder = (ViewHolder) view.getTag();

        }

        holder.tvFullName.setText(arrayList.get(position).get("full_name"));
        holder.tvID.setText(arrayList.get(position).get("village_name"));
        holder.tvDateTime.setText(arrayList.get(position).get("gender"));

        return view;
    }

    public static class ViewHolder {

        protected TextView tvID, tvFullName, tvDateTime;
        RelativeLayout rl;
    }
}