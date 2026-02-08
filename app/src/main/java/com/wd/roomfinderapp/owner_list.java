package com.wd.roomfinderapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class owner_list extends AppCompatActivity {

    RecyclerView recyclerView;
    OwnerAddDatabase db;
    OwnerListAdapter adapter;
    ArrayList<PropertyModel> list;

    LinearLayout navHome, navFavorites, navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_list);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new OwnerAddDatabase(this);
        list = db.getAllProperties();

        // ⭐ Click disabled here
        adapter = new OwnerListAdapter(list, false, null);
        recyclerView.setAdapter(adapter);

        navHome = findViewById(R.id.navHome);
        navFavorites = findViewById(R.id.navFavorites);
        navProfile = findViewById(R.id.navProfile);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, owner_home.class));
            finish();
        });

        navFavorites.setOnClickListener(v ->
                startActivity(new Intent(this, owner_add.class)));

        navProfile.setOnClickListener(v -> {
            // future profile
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        list.clear();
        list.addAll(db.getAllProperties());
        adapter.notifyDataSetChanged();
    }
}
