package com.wd.roomfinderapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class owner_add extends AppCompatActivity {

    // Form views
    private EditText etName, etRooms, etRent, etLocation;
    private LinearLayout imagePicker, uploadPlaceholder;
    private ImageView ivPreview;
    private Button btnSubmit;

    // Bottom navigation
    private LinearLayout navHome, navProfile;

    private String savedImagePath = "";
    private OwnerAddDatabase dbHelper;

    private static final int PICK_IMAGE_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.owner_add);

        // Database
        dbHelper = new OwnerAddDatabase(this);

        // Initialize form views
        etName = findViewById(R.id.etOwnerName);
        etRooms = findViewById(R.id.etRooms);
        etRent = findViewById(R.id.etRent);
        etLocation = findViewById(R.id.etLocation);
        imagePicker = findViewById(R.id.imagePickerLayout);
        ivPreview = findViewById(R.id.ivImagePreview);
        uploadPlaceholder = findViewById(R.id.uploadPlaceholderLayout);
        btnSubmit = findViewById(R.id.btnSubmit);

        // Bottom nav views
        navHome = findViewById(R.id.navHome);
        navProfile = findViewById(R.id.navProfile);

        // Image picker
        imagePicker.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        // Submit button
        btnSubmit.setOnClickListener(v -> saveData());

        // ===== Bottom Navigation Clicks =====

        // Home → owner_home.java
        navHome.setOnClickListener(v -> {
            startActivity(new Intent(owner_add.this, owner_home.class));
            finish();
        });

        // Profile → owner_list.java
        navProfile.setOnClickListener(v -> {
            startActivity(new Intent(owner_add.this, owner_list.class));
            finish();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);

                ivPreview.setImageBitmap(bitmap);
                ivPreview.setVisibility(View.VISIBLE);
                uploadPlaceholder.setVisibility(View.GONE);

                savedImagePath = saveToInternalStorage(bitmap);

            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String saveToInternalStorage(Bitmap bitmapImage) {
        File directory = getDir("property_images", MODE_PRIVATE);
        File mypath = new File(directory, "img_" + System.currentTimeMillis() + ".jpg");

        try (FileOutputStream fos = new FileOutputStream(mypath)) {
            bitmapImage.compress(Bitmap.CompressFormat.JPEG, 90, fos);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return mypath.getAbsolutePath();
    }

    private void saveData() {
        String name = etName.getText().toString().trim();
        String rooms = etRooms.getText().toString().trim();
        String rent = etRent.getText().toString().trim();
        String loc = etLocation.getText().toString().trim();

        if (name.isEmpty() || savedImagePath.isEmpty()) {
            Toast.makeText(this, "Please fill name and pick an image", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.insertProperty(name, rooms, rent, loc, savedImagePath);

        if (success) {
            Toast.makeText(this, "Property Added Successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Database Error!", Toast.LENGTH_SHORT).show();
        }
    }
}
