package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;


public class Adt_WhatProblem extends BaseAdapter {
    private Context ctx;
    ArrayList<String> arrayList_PreviewItems = new ArrayList<String>();
    ArrayList<String> arrayList_SpWhatProblem = new ArrayList<String>();
    private LayoutInflater inflater = null;

    // Constructor
    public Adt_WhatProblem(Context ctx, ArrayList<String> arrayList_PreviewItems, ArrayList<String> arrayList_SpWhatProblem) {
        this.ctx = ctx;
        this.arrayList_PreviewItems = arrayList_PreviewItems;
        this.arrayList_SpWhatProblem = arrayList_SpWhatProblem;
        inflater = (LayoutInflater) ctx.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }


    public int getCount() {
        return arrayList_PreviewItems.size();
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

            row = inflater.inflate(R.layout.custom_lv_whatproblem_layout, null);
            holder.tvProblemName = row.findViewById(R.id.tvProblemName);
            holder.tvSpName = row.findViewById(R.id.tvSpName);

            row.setTag(holder);

        } else {
            holder = (ViewHolder) row.getTag();
        }

            holder.tvProblemName.setText(arrayList_PreviewItems.get(pos));
        holder.tvSpName.setText(arrayList_SpWhatProblem.get(pos));



        return row;
    }


    static class ViewHolder {
        TextView tvProblemName, tvSpName;


    }


}
