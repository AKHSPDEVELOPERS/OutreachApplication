package com.akdndhrc.outreach_app.Adapter;

import android.content.Context;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.akdndhrc.outreach_app.CustomClass.Custom;
import com.akdndhrc.outreach_app.R;
import com.rey.material.widget.CheckBox;

import java.util.ArrayList;
import java.util.HashMap;


public class Adt_CustomList extends BaseAdapter {
    private Context ctx;
   /* ArrayList<HashMap<String, String>> hashMapArrayList = new ArrayList<HashMap<String, String>>();
    public static HashMap<String, String> hashMap_1 = new HashMap<>();
    public static ArrayList<HashMap<String, String>> mapArrayHash_1 = new ArrayList<>();
    ArrayList<String> arrayList  = new ArrayList<>();*/


    ArrayList<Custom> actorList;
    private LayoutInflater inflater = null;

    // Constructor
    public Adt_CustomList(Context ctx, ArrayList<Custom> objects) {
        this.ctx = ctx;
        this.actorList = objects;
        inflater = (LayoutInflater) ctx.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }


    public int getCount() {
        return actorList.size();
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
            holder.checkBox = row.findViewById(R.id.checkbox);

            row.setTag(holder);

        } else {
            holder = (ViewHolder) row.getTag();
        }




      /*  holder.tvName.setText(Html.fromHtml("" + hashMapArrayList.get(pos).get("name")));

       /*Log.d("000999", "HASH_MAP SIXE: " + mapArrayHash_1.size());
        Log.d("000999", "HASH_MAP SSSSSSSSSS: " + hashMap_1.size());    */

     /*   Log.d("000999", "HASH_MAP SIXE: " + holder.checkBox.getTag());
        Log.d("000999", "HASH_MAP SSSSSSSSSS: " + arrayList.toString());*/





        Log.d("000999", "NAME: " + actorList.get(pos).getName());


        holder.checkBox.setText("Checkbox "+pos);
        holder.tvName.setText(actorList.get(pos).getName());

        holder.checkBox.setChecked(actorList.get(pos).getSelected());


        holder.checkBox.setTag(pos);
        holder.checkBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                Integer pos = (Integer)  holder.checkBox.getTag();
                Toast.makeText(ctx, "Checkbox "+pos+" clicked!", Toast.LENGTH_SHORT).show();

                if(actorList.get(pos).getSelected()){
                    actorList.get(pos).setSelected(false);
                }else {
                    actorList.get(pos).setSelected(true);
                }

            }
        });


        return row;
    }


    static class ViewHolder {
        TextView tvName, cnn_lv_tvDateTime;
      CheckBox checkBox;

    }

   /* public ArrayList<Custom> getSelectActorList(){
        ArrayList<Custom> list = new ArrayList<>();
        for(int i=0;i<actorList.size();i++){
            if(actorList.get(i).isSelected())
                list.add(actorList.get(i));
        }
        return list;
    }*/

}