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


public class Adt_BillingRecordList extends BaseAdapter {
    private Context ctx;
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    private LayoutInflater inflater = null;

    // Constructor
    public Adt_BillingRecordList(Context ctx, ArrayList<HashMap<String, String>> hashMapArrayList) {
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

            row = inflater.inflate(R.layout.custom_lv_billing_layout, null);
            holder.tvType = row.findViewById(R.id.tvType);
            holder.tvProvidedBy = row.findViewById(R.id.tvProvidedBy);
            holder.tvServiceName = row.findViewById(R.id.tvServiceName);
            holder.tvRate = row.findViewById(R.id.tvRate);
            holder.tvQuantity = row.findViewById(R.id.tvQuantity);
            holder.tvTotal = row.findViewById(R.id.tvTotal);
            holder.tvSubTotal = row.findViewById(R.id.tvSubTotal);
            holder.tvDiscount = row.findViewById(R.id.tvDiscount);


            row.setTag(holder);

        } else {
            holder = (ViewHolder) row.getTag();
        }

            holder.tvType.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("type")));
            holder.tvProvidedBy.setText(Html.fromHtml("Conducted by: " + hashMapArrayList.get(pos).get("provided_by")));
            holder.tvServiceName.setText(Html.fromHtml("Servcie Name: " + hashMapArrayList.get(pos).get("service_name")));
            holder.tvRate.setText(Html.fromHtml("Rate Per Visit: " + hashMapArrayList.get(pos).get("rate")));
            holder.tvQuantity.setText(Html.fromHtml("Number of Services: " + hashMapArrayList.get(pos).get("quantity")));
            holder.tvTotal.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("total")));
            holder.tvSubTotal.setText(Html.fromHtml("Sub Total: " + hashMapArrayList.get(pos).get("sub_total")));
            holder.tvDiscount.setText(Html.fromHtml("Discount: " + hashMapArrayList.get(pos).get("discount")));
         //   holder.tvDateTime.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("record_date")));


        return row;
    }


    static class ViewHolder {
        TextView tvType, tvProvidedBy,tvRate,tvServiceName,tvTotal,tvQuantity,tvDiscount,tvSubTotal;


    }


}
