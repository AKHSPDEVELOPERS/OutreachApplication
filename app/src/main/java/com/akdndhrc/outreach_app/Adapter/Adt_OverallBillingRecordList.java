package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.akdndhrc.outreach_app.R;

import java.util.ArrayList;
import java.util.HashMap;


public class Adt_OverallBillingRecordList extends BaseAdapter {
    private Context ctx;
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    private LayoutInflater inflater = null;

    // Constructor
    public Adt_OverallBillingRecordList(Context ctx, ArrayList<HashMap<String, String>> hashMapArrayList) {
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

            row = inflater.inflate(R.layout.custom_lv_overall_billing_layout, null);
            holder.tv_OPDQuantity = row.findViewById(R.id.tv_OPDQuantity);
            holder.tv_OPDTotal = row.findViewById(R.id.tv_OPDTotal);
            holder.tv_SHSQuantity = row.findViewById(R.id.tv_SHSQuantity);
            holder.tv_SHSTotal = row.findViewById(R.id.tv_SHSTotal);
            holder.tv_AHSQuantity = row.findViewById(R.id.tv_AHSQuantity);
            holder.tv_AHSTotal = row.findViewById(R.id.tv_AHSTotal);
            holder.tv_RefQuantity = row.findViewById(R.id.tv_RefQuantity);
            holder.tv_RefTotal = row.findViewById(R.id.tv_RefTotal);
            holder.tvOverallTotalAmount = row.findViewById(R.id.tvOverallTotalAmount);



            row.setTag(holder);

        } else {
            holder = (ViewHolder) row.getTag();
        }

        if (hashMapArrayList.get(pos).get("type").equalsIgnoreCase("OPD"))
        {

            holder.tv_OPDQuantity.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("count_type")));
            holder.tv_OPDTotal.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("total_amount")));
        }
        else if (hashMapArrayList.get(pos).get("type").equalsIgnoreCase("SHS"))
        {

            holder.tv_SHSQuantity.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("count_type")));
            holder.tv_SHSTotal.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("total_amount")));
        }

        else if (hashMapArrayList.get(pos).get("type").equalsIgnoreCase("AHS"))
        {

            holder.tv_AHSQuantity.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("count_type")));
            holder.tv_AHSTotal.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("total_amount")));
        }
        else{

        }



        return row;
    }


    static class ViewHolder {
        TextView tv_OPDQuantity,tv_OPDTotal,tv_SHSQuantity,tv_SHSTotal,tv_AHSQuantity,tv_AHSTotal,tv_RefTotal,tv_RefQuantity,tvOverallTotalAmount;


    }


}
