package com.wd.roomfinderapp;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class seekers_home extends AppCompatActivity {

    // Views
    private EditText etSearch;
    private ImageView ivSearchIcon;
    private TextView tvLocation;
    private LinearLayout chipAll, chipHouse, chipApartment;
    private LinearLayout[] propertyCards;
    private String currentFilter = "Rooms"; // default filter

    // Store original visibility states and data
    private boolean[] originalVisibility;
    private String[] propertyLocations;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.seekers_home);

        // --- find views ---
        etSearch = findViewById(R.id.etSearch);
        ivSearchIcon = findViewById(R.id.ivSearchIcon);
        tvLocation = findViewById(R.id.tvLocation);

        chipAll = findViewById(R.id.chipAll);
        chipHouse = findViewById(R.id.chipHouse);
        chipApartment = findViewById(R.id.chipApartment);

        // property cards
        LinearLayout p1 = findViewById(R.id.propertyCard1);
        LinearLayout p2 = findViewById(R.id.propertyCard2);
        LinearLayout p3 = findViewById(R.id.propertyCard3);
        LinearLayout p4 = findViewById(R.id.propertyCard4);
        LinearLayout p5 = findViewById(R.id.propertyCard5);

        propertyCards = new LinearLayout[]{p1, p2, p3, p4, p5};
        originalVisibility = new boolean[propertyCards.length];
        propertyLocations = new String[propertyCards.length];

        // --- Initialize property data ---
        // Property 1: Radha Kunja - Amravati
        TextView tvLocation1 = p1.findViewById(R.id.tvDetailLocation1);
        propertyLocations[0] = tvLocation1.getText().toString().toLowerCase();
        p1.setTag("Rooms");

        // Property 2: Modern Villa - Amravati
        TextView tvLocation2 = p2.findViewById(R.id.tvDetailLocation2);
        propertyLocations[1] = tvLocation2.getText().toString().toLowerCase();
        p2.setTag("Flats");

        // Property 3: Sunrise Apartments - Jalgaon
        TextView tvLocation3 = p3.findViewById(R.id.tvDetailLocation3);
        propertyLocations[2] = tvLocation3.getText().toString().toLowerCase();
        p3.setTag("Rooms");

        // Property 4: Green Valley PG - Nashik
        TextView tvLocation4 = p4.findViewById(R.id.tvDetailLocation4);
        propertyLocations[3] = tvLocation4.getText().toString().toLowerCase();
        p4.setTag("Pg");

        // Property 5: Royal Suites - Nagpur
        TextView tvLocation5 = p5.findViewById(R.id.tvDetailLocation5);
        propertyLocations[4] = tvLocation5.getText().toString().toLowerCase();
        p5.setTag("Rooms");

        // Save original visibility
        for (int i = 0; i < propertyCards.length; i++) {
            originalVisibility[i] = true;
        }

        // ensure initial chip selection state
        setChipSelected(chipAll, true);
        setChipSelected(chipHouse, false);
        setChipSelected(chipApartment, false);
        currentFilter = "Rooms";

        // --- click listeners for chips ---
        chipAll.setOnClickListener(v -> {
            currentFilter = "Rooms";
            applyFilterAndSearch();
            setChipSelected(chipAll, true);
            setChipSelected(chipHouse, false);
            setChipSelected(chipApartment, false);
        });

        chipHouse.setOnClickListener(v -> {
            currentFilter = "Pg";
            applyFilterAndSearch();
            setChipSelected(chipAll, false);
            setChipSelected(chipHouse, true);
            setChipSelected(chipApartment, false);
        });

        chipApartment.setOnClickListener(v -> {
            currentFilter = "Flats";
            applyFilterAndSearch();
            setChipSelected(chipAll, false);
            setChipSelected(chipHouse, false);
            setChipSelected(chipApartment, true);
        });

        // --- Search functionality ---
        ivSearchIcon.setOnClickListener(v -> performLocationSearch());

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                performLocationSearch();
                return true;
            }
            return false;
        });

        // Real-time search as user types
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performLocationSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // --- Bottom navigation ---
        ImageView ivNavProfile = findViewById(R.id.ivNavProfile);
        if (ivNavProfile != null) {
            ivNavProfile.setOnClickListener(v -> {
                Intent intent = new Intent(seekers_home.this, seeker_search.class);
                intent.putExtra("query", etSearch.getText().toString());
                intent.putExtra("location", tvLocation != null ? tvLocation.getText().toString() : "");
                intent.putExtra("filter", currentFilter);
                startActivity(intent);
            });
        }

        // Make property cards clickable
        for (LinearLayout card : propertyCards) {
            card.setOnClickListener(v -> {
                // Open property details activity
                // Intent d = new Intent(seekers_home.this, PropertyDetailActivity.class);
                // d.putExtra("property_name", ((TextView) card.findViewById(R.id.tvPropertyName1)).getText().toString());
                // startActivity(d);
            });
        }

        // Apply initial filter
        applyFilterAndSearch();
    }

    /**
     * Search and filter by location
     */
    private void performLocationSearch() {
        String searchText = "";
        if (etSearch != null) {
            searchText = etSearch.getText().toString().trim().toLowerCase();
        }

        applyFilterAndSearch(searchText);
    }

    /**
     * Apply both filter and search
     */
    private void applyFilterAndSearch() {
        String searchText = "";
        if (etSearch != null) {
            searchText = etSearch.getText().toString().trim().toLowerCase();
        }
        applyFilterAndSearch(searchText);
    }

    /**
     * Apply filter by type and search by location
     */
    private void applyFilterAndSearch(String searchQuery) {
        if (propertyCards == null) return;

        for (int i = 0; i < propertyCards.length; i++) {
            LinearLayout card = propertyCards[i];
            Object tag = card.getTag();
            if (tag == null) {
                card.setVisibility(View.GONE);
                continue;
            }
            String tagStr = tag.toString();

            // Check if card matches current filter
            boolean matchesFilter = false;
            if ("Rooms".equalsIgnoreCase(currentFilter)) {
                // Show only Rooms
                matchesFilter = "Rooms".equalsIgnoreCase(tagStr);
            } else {
                // Exact match for "Pg" / "Flats"
                matchesFilter = currentFilter.equalsIgnoreCase(tagStr);
            }

            // Check if card matches search query
            boolean matchesSearch = true;
            if (!TextUtils.isEmpty(searchQuery)) {
                // Search in property location
                String location = propertyLocations[i];
                matchesSearch = location.contains(searchQuery.toLowerCase());

                // Also search in property name if you want
                TextView tvPropertyName = null;
                switch (i) {
                    case 0: tvPropertyName = card.findViewById(R.id.tvPropertyName1); break;
                    case 1: tvPropertyName = card.findViewById(R.id.tvPropertyName2); break;
                    case 2: tvPropertyName = card.findViewById(R.id.tvPropertyName3); break;
                    case 3: tvPropertyName = card.findViewById(R.id.tvPropertyName4); break;
                    case 4: tvPropertyName = card.findViewById(R.id.tvPropertyName5); break;
                }
                if (tvPropertyName != null) {
                    String propertyName = tvPropertyName.getText().toString().toLowerCase();
                    matchesSearch = matchesSearch || propertyName.contains(searchQuery.toLowerCase());
                }
            }

            // Show card only if it matches both filter AND search
            if (matchesFilter && matchesSearch) {
                card.setVisibility(View.VISIBLE);
            } else {
                card.setVisibility(View.GONE);
            }
        }
    }

    /**
     * Toggle chip background to show selected/unselected state.
     */
    private void setChipSelected(LinearLayout chip, boolean selected) {
        if (chip == null) return;
        Drawable bg = selected
                ? ContextCompat.getDrawable(this, R.drawable.owner_bg_chip_selected)
                : ContextCompat.getDrawable(this, R.drawable.owner_bg_chip_unselected);
        chip.setBackground(bg);
    }

    /**
     * Collect search text and location then start SeekerSearch activity with extras.
     * This is kept for compatibility with your existing code.
     */
    private void performSearch() {
        String query = "";
        if (etSearch != null) query = etSearch.getText().toString().trim();

        String location = "";
        if (tvLocation != null) location = tvLocation.getText().toString().trim();

        Intent intent = new Intent(this, seeker_search.class);
        intent.putExtra("query", query);
        intent.putExtra("location", location);
        intent.putExtra("filter", currentFilter);
        startActivity(intent);
    }
}