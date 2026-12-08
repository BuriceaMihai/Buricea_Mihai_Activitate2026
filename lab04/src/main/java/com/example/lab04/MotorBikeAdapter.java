package com.example.lab04;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.RatingBar;
import android.widget.TextView;

import java.util.List;

public class MotorBikeAdapter extends BaseAdapter {
    private final List<MotorBike> bikes;
    private final Context ctx;
    private final int resursaLayout;

    public MotorBikeAdapter(List<MotorBike> bikes, Context ctx, int resursaLayout) {
        this.bikes = bikes;
        this.ctx = ctx;
        this.resursaLayout = resursaLayout;
    }

    @Override
    public int getCount() {
        return bikes.size();
    }

    @Override
    public Object getItem(int position) {
        return bikes.get(position);
    }

    @Override
    public long getItemId(int position) {
        MotorBike bike = bikes.get(position);
        return bike.getId() > 0 ? bike.getId() : position;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        ViewHolder holder;
        if (v == null) {
            LayoutInflater inflater = LayoutInflater.from(ctx);
            v = inflater.inflate(resursaLayout, parent, false);
            holder = new ViewHolder();
            holder.tvBrand = v.findViewById(R.id.tvItemBrand);
            holder.tvCategory = v.findViewById(R.id.tvItemCategory);
            holder.tvSpecs = v.findViewById(R.id.tvItemSpecs);
            holder.rbRating = v.findViewById(R.id.rbItemRating);
            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }

        MotorBike bike = (MotorBike) getItem(position);

        if (bike != null) {
            holder.tvBrand.setText(bike.getBrand());
            holder.tvCategory.setText(bike.getCategory());

            String absText = bike.hasABS() ? "ABS" : "No ABS";
            String elecText = bike.isElectric() ? "Electric" : bike.getEngineCapacityCc() + " cm³";
            holder.tvSpecs.setText(elecText + " | " + bike.getWeightKg() + " kg | " + bike.getEngineType() + " | " + absText);

            holder.rbRating.setRating(bike.getRating());
        }

        return v;
    }

    private static class ViewHolder {
        TextView tvBrand;
        TextView tvCategory;
        TextView tvSpecs;
        RatingBar rbRating;
    }
}
