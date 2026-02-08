package com.wd.roomfinderapp;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class room_seekers_login extends AppCompatActivity {

    DatabaseHelper db;
    EditText etUser, etPass;
    Button btnLogin;
    TextView tvSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.room_seekers_login);

        db = new DatabaseHelper(this);
        etUser = findViewById(R.id.etUsernameSeeker);
        etPass = findViewById(R.id.etPasswordSeeker);
        btnLogin = findViewById(R.id.btnLoginSeeker);
        tvSignUp = findViewById(R.id.tvSignUpSeeker);

        // --- APPLY EXACT GRADIENT TO LOGIN BUTTON TEXT ---
        applyGradientToButton(btnLogin);

        // --- LOGIN LOGIC ---
        btnLogin.setOnClickListener(v -> {
            String u = etUser.getText().toString().trim();
            String p = etPass.getText().toString().trim();

            if (u.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Please enter your credentials", Toast.LENGTH_SHORT).show();
            } else {
                boolean isValid = db.checkUserLogin(u, p, DatabaseHelper.TABLE_SEEKERS);
                if (isValid) {
                    Toast.makeText(this, "Seeker Login Successful!", Toast.LENGTH_SHORT).show();

                    // ✅ ONLY ADDITION: GO TO SEEKERS HOME
                    Intent intent = new Intent(room_seekers_login.this, seekers_home.class);
                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(this, "Incorrect username or password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // --- NAVIGATION TO REGISTRATION PAGE ---
        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(room_seekers_login.this, room_seekers_register.class);
            startActivity(intent);
        });
    }

    // Method to apply the specific Purple-to-Blue gradient
    private void applyGradientToButton(Button button) {
        int startColor = Color.parseColor("#8E2DE2");
        int endColor = Color.parseColor("#3A7BD5");

        button.post(() -> {
            Shader textShader = new LinearGradient(
                    0, 0,
                    button.getPaint().measureText(button.getText().toString()), 0,
                    new int[]{startColor, endColor},
                    null,
                    Shader.TileMode.CLAMP
            );
            button.getPaint().setShader(textShader);
            button.invalidate();
        });
    }
}
