package com.wd.roomfinderapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class room_seekers_register extends AppCompatActivity {
    DatabaseHelper db;
    EditText etUserSeeker, etPassSeeker, etConfirmSeeker;
    Button btnRegSeeker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.room_seekers_register);

        // Initialize Database and Views with Seeker IDs
        db = new DatabaseHelper(this);
        etUserSeeker = findViewById(R.id.etUsernameSeekerReg);
        etPassSeeker = findViewById(R.id.etPasswordSeekerReg);
        etConfirmSeeker = findViewById(R.id.etConfirmPasswordSeekerReg);
        btnRegSeeker = findViewById(R.id.btnRegisterSeeker);

        btnRegSeeker.setOnClickListener(v -> {
            String u = etUserSeeker.getText().toString().trim();
            String p = etPassSeeker.getText().toString().trim();
            String cp = etConfirmSeeker.getText().toString().trim();

            // Validation Logic
            if (u.isEmpty() || p.isEmpty() || cp.isEmpty()) {
                Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            } else if (!p.equals(cp)) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                etConfirmSeeker.setError("Mismatch");
            } else if (p.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters!", Toast.LENGTH_SHORT).show();
            } else {
                // Insert into Seeker Table specifically
                boolean success = db.registerUser(u, p, DatabaseHelper.TABLE_SEEKERS);
                if (success) {
                    Toast.makeText(this, "Seeker Registered Successfully!", Toast.LENGTH_LONG).show();

                    // Explicitly navigate to Seeker Login Screen
                    Intent intent = new Intent(room_seekers_register.this, room_seekers_login.class);
                    startActivity(intent);

                    // Close registration activity
                    finish();
                } else {
                    Toast.makeText(this, "Registration Failed. Try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}