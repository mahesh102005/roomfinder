package com.wd.roomfinderapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class seeker_search extends AppCompatActivity {

    RecyclerView recyclerView;
    OwnerAddDatabase db;
    OwnerListAdapter adapter;

    ArrayList<PropertyModel> allProperties = new ArrayList<>();
    ArrayList<PropertyModel> propertyList = new ArrayList<>();

    EditText etSearchLocation;
    LinearLayout navHome, navFavorites, navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.seekers_search);

        // ================= Views =================
        recyclerView = findViewById(R.id.recyclerView);
        etSearchLocation = findViewById(R.id.etSearch);

        navHome = findViewById(R.id.navHome);
        navFavorites = findViewById(R.id.navFavorites);
        navProfile = findViewById(R.id.bottomNavLayout); // ✅ FIXED

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        db = new OwnerAddDatabase(this);

        // ================= Adapter (CLICK ENABLED) =================
        adapter = new OwnerListAdapter(
                propertyList,
                true,   // ⭐ enable click for seeker
                property -> {
                    Intent intent = new Intent(seeker_search.this, seeker_room.class);
                    intent.putExtra("name", property.getName());
                    intent.putExtra("rooms", property.getRooms());
                    intent.putExtra("rent", property.getRent());
                    intent.putExtra("location", property.getLocation());
                    intent.putExtra("imagePath", property.getImagePath());
                    startActivity(intent);
                }
        );

        recyclerView.setAdapter(adapter);

        // ================= Search =================
        etSearchLocation.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProperties(s.toString().trim());
            }
        });

        etSearchLocation.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                filterProperties(etSearchLocation.getText().toString().trim());
                etSearchLocation.clearFocus();
                return true;
            }
            return false;
        });

        // ================= Bottom Nav =================
        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, seekers_home.class));
            finish();
        });

        navFavorites.setOnClickListener(v ->
                startActivity(new Intent(this, owner_add.class)));

        navProfile.setOnClickListener(v -> {
            // future profile
        });
    }

    // ================= FILTER =================
    private void filterProperties(String query) {
        propertyList.clear();

        if (query.isEmpty()) {
            propertyList.addAll(allProperties);
        } else {
            query = query.toLowerCase();
            for (PropertyModel p : allProperties) {
                if (p.getLocation().toLowerCase().contains(query) ||
                        p.getName().toLowerCase().contains(query)) {
                    propertyList.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    // ================= AUTO REFRESH =================
    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        allProperties.clear();
        allProperties.addAll(db.getAllProperties());

        String currentQuery = etSearchLocation.getText().toString().trim();
        filterProperties(currentQuery);
    }
}
