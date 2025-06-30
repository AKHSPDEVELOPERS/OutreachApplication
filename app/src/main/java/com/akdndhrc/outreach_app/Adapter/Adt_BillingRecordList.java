package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.text.Html;
import android.util.Log;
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


    // Define view types
    private static final int TYPE_PHARMACY = 0;
    private static final int TYPE_OTHER = 1;

    @Override
    public int getItemViewType(int position) {
        HashMap<String, String> item = hashMapArrayList.get(position);
        String category = item.get("category");
        return "Pharmacy".equals(category) ? TYPE_PHARMACY : TYPE_OTHER;
    }
    @Override
    public int getViewTypeCount() {
        return 2; // Pharmacy and Other
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        int viewType = getItemViewType(position);
        ViewHolder holder;

        if (convertView == null) {
            holder = new ViewHolder();
            switch (viewType) {
                case TYPE_PHARMACY:
                    convertView = inflater.inflate(R.layout.custom_lv_pharma_billing_layout, parent, false);
                    holder.tvType = convertView.findViewById(R.id.tvType);
                    holder.tvServiceName = convertView.findViewById(R.id.tvServiceName);
                    holder.tvTotal = convertView.findViewById(R.id.tvTotal);
                    break;
                case TYPE_OTHER:
                    convertView = inflater.inflate(R.layout.custom_lv_billing_layout, parent, false);
                    holder.tvType = convertView.findViewById(R.id.tvType);
                    holder.tvProvidedBy = convertView.findViewById(R.id.tvProvidedBy);
                    holder.tvServiceName = convertView.findViewById(R.id.tvServiceName);
                    holder.tvRate = convertView.findViewById(R.id.tvRate);
                    holder.tvQuantity = convertView.findViewById(R.id.tvQuantity);
                    holder.tvTotal = convertView.findViewById(R.id.tvTotal);
                    holder.tvSubTotal = convertView.findViewById(R.id.tvSubTotal);
                    holder.tvDiscount = convertView.findViewById(R.id.tvDiscount);
                    break;
            }
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        // Bind data to views
        HashMap<String, String> item = hashMapArrayList.get(position);
        switch (viewType) {
            case TYPE_PHARMACY:
                holder.tvType.setText(Html.fromHtml(item.get("category")));
                holder.tvServiceName.setText(Html.fromHtml("Service Name: " + item.get("medicine_name")));
                holder.tvTotal.setText(Html.fromHtml(item.get("medicine_price")));
                break;
            case TYPE_OTHER:
                holder.tvType.setText(Html.fromHtml(item.get("type")));
                holder.tvProvidedBy.setText(Html.fromHtml("Conducted by: " + item.get("provided_by")));
                holder.tvServiceName.setText(Html.fromHtml("Service Name: " + item.get("service_name")));
                holder.tvRate.setText(Html.fromHtml("Rate Per Visit: " + item.get("rate")));
                holder.tvQuantity.setText(Html.fromHtml("Number of Services: " + item.get("quantity")));
                holder.tvTotal.setText(Html.fromHtml(item.get("total")));
                holder.tvSubTotal.setText(Html.fromHtml("Sub Total: " + item.get("sub_total")));
                holder.tvDiscount.setText(Html.fromHtml("Discount: " + item.get("discount")));
                break;
        }

        return convertView;
    }


    static class ViewHolder {
        TextView tvType, tvProvidedBy, tvRate, tvServiceName, tvTotal, tvQuantity, tvDiscount, tvSubTotal;


    }


}
