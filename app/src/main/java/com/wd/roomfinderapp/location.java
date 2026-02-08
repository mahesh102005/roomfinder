package com.wd.roomfinderapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class location extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST = 1001;

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    private LatLng currentLatLng;
    private LatLng destinationLatLng;

    private TextView ownerNameTextView, locationNameTextView;
    private Button btnShowDirections;
    private ImageButton backBtn;

    private String ownerName;
    private String locationText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.location);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        ownerNameTextView = findViewById(R.id.ownerlocation);
        locationNameTextView = findViewById(R.id.locationid);
        btnShowDirections = findViewById(R.id.btnShowDirections);
        backBtn = findViewById(R.id.backbtnn);

        getIntentData();

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapView);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        backBtn.setOnClickListener(v -> finish());

        btnShowDirections.setOnClickListener(v -> {
            if (locationText != null && !locationText.isEmpty()) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Destination not found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔹 GET DATA FROM CARD
    private void getIntentData() {
        Intent intent = getIntent();
        ownerName = intent.getStringExtra("name");
        locationText = intent.getStringExtra("location");

        ownerNameTextView.setText(ownerName);
        locationNameTextView.setText(locationText);

        // REQUIRED LOG
        Log.d("SeekerRoom", " - Location: " + locationText);
    }

    // 🔹 CURRENT LOCATION
    private void getCurrentLocation() {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                getDestinationLatLng(locationText);
            } else {
                Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔹 DESTINATION FROM TEXT
    private void getDestinationLatLng(String addressText) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> list = geocoder.getFromLocationName(addressText, 1);

            if (list != null && !list.isEmpty()) {
                Address address = list.get(0);
                destinationLatLng =
                        new LatLng(address.getLatitude(), address.getLongitude());
                drawRoute();
            } else {
                Toast.makeText(this, "Invalid destination address", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 DRAW ROUTE
    private void drawRoute() {

        mMap.clear();

        mMap.addMarker(new MarkerOptions()
                .position(currentLatLng)
                .title("Your Location"));

        mMap.addMarker(new MarkerOptions()
                .position(destinationLatLng)
                .title("Destination"));

        String url = getDirectionsUrl(currentLatLng, destinationLatLng);
        new DownloadTask().execute(url);

        LatLngBounds bounds = new LatLngBounds.Builder()
                .include(currentLatLng)
                .include(destinationLatLng)
                .build();

        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 120));
    }

    // 🔹 GOOGLE DIRECTIONS URL
    private String getDirectionsUrl(LatLng origin, LatLng dest) {

        return "https://maps.googleapis.com/maps/api/directions/json?"
                + "origin=" + origin.latitude + "," + origin.longitude
                + "&destination=" + dest.latitude + "," + dest.longitude
                + "&mode=driving"
                + "AIzaSyDLU_5A0Z7QhXGorGIEFmcVNvePLs6DwK0";
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
    }

    // ✅ FIXED PERMISSION CALLBACK
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            getCurrentLocation();
        }
    }

    // 🔹 DOWNLOAD ROUTE
    private class DownloadTask extends AsyncTask<String, Void, String> {

        protected String doInBackground(String... urls) {
            String data = "";
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.connect();

                InputStream is = conn.getInputStream();
                BufferedReader br = new BufferedReader(new InputStreamReader(is));

                String line;
                StringBuilder sb = new StringBuilder();

                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }

                data = sb.toString();
                br.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
            return data;
        }

        protected void onPostExecute(String result) {
            try {
                JSONObject json = new JSONObject(result);
                DirectionsJSONParser parser = new DirectionsJSONParser();

                List<List<HashMap<String, String>>> routes = parser.parse(json);

                for (List<HashMap<String, String>> path : routes) {
                    PolylineOptions polylineOptions =
                            new PolylineOptions().width(10).color(Color.BLUE);

                    for (HashMap<String, String> point : path) {
                        polylineOptions.add(
                                new LatLng(
                                        Double.parseDouble(point.get("lat")),
                                        Double.parseDouble(point.get("lng"))
                                ));
                    }
                    mMap.addPolyline(polylineOptions);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
