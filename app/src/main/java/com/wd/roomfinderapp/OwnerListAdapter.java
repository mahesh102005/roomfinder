package com.wd.roomfinderapp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;

public class OwnerListAdapter extends RecyclerView.Adapter<OwnerListAdapter.ViewHolder> {

    private ArrayList<PropertyModel> list;
    private OnItemClickListener listener;
    private boolean isClickable;   // ⭐ controls click behavior

    // Interface
    public interface OnItemClickListener {
        void onItemClick(PropertyModel property);
    }

    // Constructor
    public OwnerListAdapter(ArrayList<PropertyModel> list,
                            boolean isClickable,
                            OnItemClickListener listener) {
        this.list = list;
        this.isClickable = isClickable;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.owner_list, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        PropertyModel p = list.get(position);

        h.name.setText(p.getName());
        h.rent.setText("₹" + p.getRent());
        h.location.setText(p.getLocation());
        h.rooms.setText(p.getRooms() + " Room");

        // Image
        String imagePath = p.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                if (bitmap != null) {
                    h.image.setImageBitmap(bitmap);
                }
            }
        }

        // ⭐ Card click control
        h.itemView.setOnClickListener(v -> {
            if (isClickable && listener != null) {
                listener.onItemClick(p);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, rent, location, rooms;

        ViewHolder(View v) {
            super(v);
            image = v.findViewById(R.id.ivPropertyImage);
            name = v.findViewById(R.id.tvOwnerNameDisplay);
            rent = v.findViewById(R.id.tvRentDisplay);
            location = v.findViewById(R.id.tvLocationDisplay);
            rooms = v.findViewById(R.id.tvRoomsDisplay);
        }
    }
}
