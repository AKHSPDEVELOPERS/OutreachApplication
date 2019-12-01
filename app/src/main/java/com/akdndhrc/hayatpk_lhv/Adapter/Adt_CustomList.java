package com.akdndhrc.hayatpk_lhv.Adapter;

import android.content.Context;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.akdndhrc.hayatpk_lhv.R;

import java.util.ArrayList;
import java.util.HashMap;


public class Adt_CustomList extends BaseAdapter {
    private Context ctx;
    ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();

    private LayoutInflater inflater = null;

    // Constructor
    public Adt_CustomList(Context ctx, ArrayList<HashMap<String, String>> hashMapArrayList) {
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

            row = inflater.inflate(R.layout.custom_list, null);
            holder.tvName = row.findViewById(R.id.tvName);



            row.setTag(holder);

        } else {
            holder = (ViewHolder) row.getTag();
        }




            holder.tvName.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("label")));


        return row;
    }


    static class ViewHolder {
        TextView tvName, cnn_lv_tvDateTime;
        RelativeLayout cnn_lv_rl_background;

    }


}
