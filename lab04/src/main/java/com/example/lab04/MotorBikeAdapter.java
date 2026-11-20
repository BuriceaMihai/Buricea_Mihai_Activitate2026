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
    private List<MotorBike> bikes;
    private Context ctx;
    private int resursaLayout;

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
        return 0;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(ctx);
        View v = inflater.inflate(resursaLayout, parent, false);

        TextView tvBrand = v.findViewById(R.id.tvItemBrand);
        TextView tvCategory = v.findViewById(R.id.tvItemCategory);
        TextView tvSpecs = v.findViewById(R.id.tvItemSpecs);
        RatingBar rbRating = v.findViewById(R.id.rbItemRating);

        MotorBike bike = (MotorBike) getItem(position);

        if (bike != null) {
            tvBrand.setText(bike.getBrand());
            tvCategory.setText(bike.getCategory());

            String absText = bike.hasABS() ? "ABS" : "No ABS";
            String elecText = bike.isElectric() ? "Electric" : bike.getEngineCapacityCc() + " cm³";
            tvSpecs.setText(elecText + " | " + bike.getWeightKg() + " kg | " + bike.getEngineType() + " | " + absText);

            rbRating.setRating(bike.getRating());
        }

        return v;
    }
}