package com.example.lab04;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class GalleryAdapter extends BaseAdapter {
    private final List<BikeGalleryItem> items;
    private final Context ctx;
    private final int resursaLayout;

    public GalleryAdapter(List<BikeGalleryItem> items, Context ctx, int resursaLayout) {
        this.items = items;
        this.ctx = ctx;
        this.resursaLayout = resursaLayout;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        ViewHolder holder;
        if (v == null) {
            LayoutInflater inflater = LayoutInflater.from(ctx);
            v = inflater.inflate(resursaLayout, parent, false);
            holder = new ViewHolder();
            holder.ivImage = v.findViewById(R.id.ivGalleryImage);
            holder.tvDesc = v.findViewById(R.id.tvGalleryDescription);
            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }

        BikeGalleryItem item = (BikeGalleryItem) getItem(position);

        if (item != null) {
            holder.tvDesc.setText(item.getDisplayedText());
            if (item.getImage() != null) {
                holder.ivImage.setImageBitmap(item.getImage());
            } else {
                holder.ivImage.setImageBitmap(null);
            }
        }

        return v;
    }

    private static class ViewHolder {
        ImageView ivImage;
        TextView tvDesc;
    }
}
