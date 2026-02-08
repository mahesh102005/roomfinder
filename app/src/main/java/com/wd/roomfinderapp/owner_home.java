package com.wd.roomfinderapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class owner_home extends AppCompatActivity {

    private LinearLayout[] propertyCards;
    private TextView[] locationTextViews;
    private LinearLayout chipAll, chipHouse, chipApartment;
    private EditText etSearch;
    private String selectedCategory = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.owner_home);

        // Initialize all property cards
        propertyCards = new LinearLayout[]{
                findViewById(R.id.propertyCard1),
                findViewById(R.id.propertyCard2),
                findViewById(R.id.propertyCard3),
                findViewById(R.id.propertyCard4),
                findViewById(R.id.propertyCard5)
        };

        // Initialize all location TextViews
        locationTextViews = new TextView[]{
                findViewById(R.id.tvDetailLocation1),
                findViewById(R.id.tvDetailLocation2),
                findViewById(R.id.tvDetailLocation3),
                findViewById(R.id.tvDetailLocation4),
                findViewById(R.id.tvDetailLocation5)
        };

        // Initialize chips
        chipAll = findViewById(R.id.chipAll);
        chipHouse = findViewById(R.id.chipHouse);
        chipApartment = findViewById(R.id.chipApartment);

        // Initialize search EditText
        etSearch = findViewById(R.id.etSearch);

        // Setup search functionality
        setupSearch();

        // Setup chip click listeners
        setupChips();

        // We target the parent layouts (navFavorites/navProfile)
        // to make the clickable area larger and more responsive.
        LinearLayout navAdd = findViewById(R.id.navFavorites);
        LinearLayout navList = findViewById(R.id.navProfile);

        // Click to go to OwnerAdd
        navAdd.setOnClickListener(v -> {
            Intent intent = new Intent(owner_home.this, owner_add.class);
            startActivity(intent);
        });

        // Click to go to OwnerList
        navList.setOnClickListener(v -> {
            Intent intent = new Intent(owner_home.this, owner_list.class);
            startActivity(intent);
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProperties(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupChips() {
        // All chip
        chipAll.setOnClickListener(v -> {
            selectedCategory = "all";
            updateChipSelection();
            filterProperties(etSearch.getText().toString());
        });

        // House (PG) chip
        chipHouse.setOnClickListener(v -> {
            selectedCategory = "pg";
            updateChipSelection();
            filterProperties(etSearch.getText().toString());
        });

        // Apartment (Flats) chip
        chipApartment.setOnClickListener(v -> {
            selectedCategory = "flats";
            updateChipSelection();
            filterProperties(etSearch.getText().toString());
        });
    }

    private void updateChipSelection() {
        // Reset all chips to unselected state
        chipAll.setBackgroundResource(R.drawable.owner_bg_chip_unselected);
        chipHouse.setBackgroundResource(R.drawable.owner_bg_chip_unselected);
        chipApartment.setBackgroundResource(R.drawable.owner_bg_chip_unselected);

        TextView tvChipAll = findViewById(R.id.tvChipAll);
        TextView tvChipHouse = findViewById(R.id.tvChipHouse);
        TextView tvChipApartment = findViewById(R.id.tvChipApartment);

        tvChipAll.setTextColor(getResources().getColor(android.R.color.black));
        tvChipHouse.setTextColor(getResources().getColor(android.R.color.black));
        tvChipApartment.setTextColor(getResources().getColor(android.R.color.black));

        // Set selected chip
        switch (selectedCategory) {
            case "all":
                chipAll.setBackgroundResource(R.drawable.owner_bg_chip_selected);
                tvChipAll.setTextColor(getResources().getColor(android.R.color.white));
                break;
            case "pg":
                chipHouse.setBackgroundResource(R.drawable.owner_bg_chip_selected);
                tvChipHouse.setTextColor(getResources().getColor(android.R.color.white));
                break;
            case "flats":
                chipApartment.setBackgroundResource(R.drawable.owner_bg_chip_selected);
                tvChipApartment.setTextColor(getResources().getColor(android.R.color.white));
                break;
        }
    }

    private void filterProperties(String searchText) {
        // Define which property belongs to which category
        // Property 1: Radha Kunja - Let's assume it's a PG
        // Property 2: Modern Villa - Let's assume it's a Flat
        // Property 3: Sunrise Apartments - This is a Flat
        // Property 4: Green Valley PG - This is a PG
        // Property 5: Royal Suites - Let's assume it's a Room

        String[] propertyCategories = {"pg", "flats", "flats", "pg", "all"};

        for (int i = 0; i < propertyCards.length; i++) {
            boolean matchesSearch = matchesSearch(searchText, locationTextViews[i].getText().toString());
            boolean matchesCategory = matchesCategory(selectedCategory, propertyCategories[i]);

            if (matchesSearch && matchesCategory) {
                propertyCards[i].setVisibility(View.VISIBLE);
            } else {
                propertyCards[i].setVisibility(View.GONE);
            }
        }
    }

    private boolean matchesSearch(String searchText, String location) {
        if (searchText == null || searchText.isEmpty()) {
            return true;
        }
        return location.toLowerCase().contains(searchText.toLowerCase());
    }

    private boolean matchesCategory(String selectedCategory, String propertyCategory) {
        if (selectedCategory.equals("all")) {
            return true;
        }
        return selectedCategory.equals(propertyCategory);
    }
}