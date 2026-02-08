package com.wd.roomfinderapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log; // Add this import
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class seeker_room extends AppCompatActivity {

    private ImageButton btnBack;
    private View btnChat;
    private TextView tvPropertyTitle, tvPrice, tvLocation, tvRating, tvRooms;
    private ViewPager2 viewPagerImages;
    private LinearLayout dotIndicator;

    // Store property details as class variables
    private String name, rooms, rent, locationText, imagePath, rating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.seeker_room);

        // ---- find views ----
        btnBack = findViewById(R.id.btnBack);
        btnChat = findViewById(R.id.btnChat);
        tvPropertyTitle = findViewById(R.id.tvPropertyTitle);
        tvPrice = findViewById(R.id.tvPrices);
        tvLocation = findViewById(R.id.tvLocation);
        tvRating = findViewById(R.id.tvRating);
        tvRooms = findViewById(R.id.tvRooms);
        viewPagerImages = findViewById(R.id.viewPagerImages);
        dotIndicator = findViewById(R.id.dotIndicator);

        // ---- get intent extras ----
        Intent intent = getIntent();
        name = intent != null ? intent.getStringExtra("name") : null;
        rooms = intent != null ? intent.getStringExtra("rooms") : null;
        rent = intent != null ? intent.getStringExtra("rent") : null;
        locationText = intent != null ? intent.getStringExtra("location") : null;
        imagePath = intent != null ? intent.getStringExtra("imagePath") : null;
        rating = intent != null ? intent.getStringExtra("rating") : null;

        // ---- populate UI ----
        if (name != null) tvPropertyTitle.setText(name);
        if (rent != null) tvPrice.setText("₹ " + rent);
        if (locationText != null) tvLocation.setText(locationText);
        if (rating != null) tvRating.setText(rating);
        if (rooms != null) tvRooms.setText("Rooms: " + rooms);

        // Debug logs - check what data we received
        Log.d("SeekerRoom", "========== DEBUG INFO ==========");
        Log.d("SeekerRoom", "Name: " + (name != null ? name : "NULL"));
        Log.d("SeekerRoom", "Location: " + (locationText != null ? locationText : "NULL"));
        Log.d("SeekerRoom", "ImagePath: " + (imagePath != null ? imagePath : "NULL"));
        Log.d("SeekerRoom", "Rent: " + (rent != null ? rent : "NULL"));
        Log.d("SeekerRoom", "Rooms: " + (rooms != null ? rooms : "NULL"));
        Log.d("SeekerRoom", "Rating: " + (rating != null ? rating : "NULL"));
        Log.d("SeekerRoom", "=================================");

        // ---- images ----
        List<String> images = parseImagePaths(imagePath);
        Log.d("SeekerRoom", "Parsed images count: " + images.size());
        for (int i = 0; i < images.size(); i++) {
            Log.d("SeekerRoom", "Image " + i + ": " + images.get(i));
        }

        ImagePagerAdapter adapter = new ImagePagerAdapter(images);
        viewPagerImages.setAdapter(adapter);

        setupDots(images.size());
        viewPagerImages.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                setActiveDot(position);
            }
        });

        // ---- back ----
        btnBack.setOnClickListener(v -> finish());

        // ✅ FIXED: Pass property data to location activity
        btnChat.setOnClickListener(v -> {
            Log.d("SeekerRoom", "Calculate Distance button clicked");
            Log.d("SeekerRoom", "Passing to location activity:");
            Log.d("SeekerRoom", " - Name: " + name);
            Log.d("SeekerRoom", " - Location: " + locationText);
            Log.d("SeekerRoom", " - ImagePath: " + imagePath);

            Intent locationIntent = new Intent(seeker_room.this, location.class);

            // Pass ALL property data to location activity
            locationIntent.putExtra("name", name);
            locationIntent.putExtra("rooms", rooms);
            locationIntent.putExtra("rent", rent);
            locationIntent.putExtra("location", locationText);
            locationIntent.putExtra("imagePath", imagePath);
            locationIntent.putExtra("rating", rating);

            startActivity(locationIntent);
        });
    }

    // ---- helpers ----
    private List<String> parseImagePaths(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String[] parts = imagePath.split("\\s*[;,]+\\s*");
        return new ArrayList<>(Arrays.asList(parts));
    }

    private void setupDots(int count) {
        dotIndicator.removeAllViews();
        if (count <= 1) {
            dotIndicator.setVisibility(View.GONE);
            return;
        }
        dotIndicator.setVisibility(View.VISIBLE);
        for (int i = 0; i < count; i++) {
            ImageView dot = new ImageView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(8, 0, 8, 0);
            dot.setLayoutParams(lp);
            dot.setImageResource(android.R.drawable.presence_invisible);
            dotIndicator.addView(dot);
        }
        setActiveDot(0);
    }

    private void setActiveDot(int position) {
        for (int i = 0; i < dotIndicator.getChildCount(); i++) {
            ImageView dot = (ImageView) dotIndicator.getChildAt(i);
            dot.setImageResource(
                    i == position
                            ? android.R.drawable.presence_online
                            : android.R.drawable.presence_invisible
            );
        }
    }

    // ---- ViewPager Adapter ----
    private class ImagePagerAdapter extends RecyclerView.Adapter<ImagePagerAdapter.ImageViewHolder> {

        private final List<String> items;

        ImagePagerAdapter(List<String> items) {
            this.items = items == null ? new ArrayList<>() : items;
        }

        @NonNull
        @Override
        public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ImageView iv = new ImageView(parent.getContext());
            iv.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            return new ImageViewHolder(iv);
        }

        @Override
        public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
            ImageView iv = (ImageView) holder.itemView;
            Bitmap bmp = null;
            String path = items.size() > 0 ? items.get(position) : null;

            try {
                if (path != null) {
                    if (path.startsWith("content://") || path.startsWith("file://")) {
                        bmp = MediaStore.Images.Media.getBitmap(getContentResolver(), Uri.parse(path));
                    } else {
                        File f = new File(path);
                        if (f.exists()) {
                            bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                            Log.d("SeekerRoom", "Loaded image from: " + f.getAbsolutePath());
                        } else {
                            Log.d("SeekerRoom", "File not found: " + path);
                        }
                    }
                }
            } catch (IOException e) {
                Log.e("SeekerRoom", "Error loading image: " + e.getMessage());
            }

            if (bmp != null) {
                iv.setImageBitmap(bmp);
            } else {
                iv.setImageResource(R.drawable.room);
                Log.d("SeekerRoom", "Using default image");
            }
        }

        @Override
        public int getItemCount() {
            return Math.max(1, items.size());
        }

        class ImageViewHolder extends RecyclerView.ViewHolder {
            ImageViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }
    }
}