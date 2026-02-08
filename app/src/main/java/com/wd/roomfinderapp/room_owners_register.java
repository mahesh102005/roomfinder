package com.wd.roomfinderapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class room_owners_register extends AppCompatActivity {
    DatabaseHelper db;
    EditText etUser, etPass, etConfirm;
    Button btnReg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.room_owners_register);

        // Initialize Database and Views with Owner IDs
        db = new DatabaseHelper(this);
        etUser = findViewById(R.id.etUsernameOwnerReg);
        etPass = findViewById(R.id.etPasswordOwnerReg);
        etConfirm = findViewById(R.id.etConfirmPasswordOwnerReg);
        btnReg = findViewById(R.id.btnRegisterOwner);

        btnReg.setOnClickListener(v -> {
            String u = etUser.getText().toString().trim();
            String p = etPass.getText().toString().trim();
            String cp = etConfirm.getText().toString().trim();

            // Validation Logic
            if (u.isEmpty() || p.isEmpty() || cp.isEmpty()) {
                Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            } else if (!p.equals(cp)) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                etConfirm.setError("Mismatch");
            } else if (p.length() < 6) {
                Toast.makeText(this, "Password too short!", Toast.LENGTH_SHORT).show();
            } else {
                // Insert into Owner Table
                boolean success = db.registerUser(u, p, DatabaseHelper.TABLE_OWNERS);
                if (success) {
                    Toast.makeText(this, "Owner Registration Successful!", Toast.LENGTH_LONG).show();

                    // Explicitly navigate to Login Screen
                    Intent intent = new Intent(room_owners_register.this, room_owners_login.class);
                    startActivity(intent);

                    // Close registration activity so user can't "back" into it
                    finish();
                } else {
                    Toast.makeText(this, "Registration Failed. Try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}