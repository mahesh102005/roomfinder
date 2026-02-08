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

public class room_owners_login extends AppCompatActivity {

    DatabaseHelper db;
    EditText etUser, etPass;
    Button btnLogin;
    TextView tvSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.room_owners_login);

        // DB Init
        db = new DatabaseHelper(this);

        // View Init
        etUser = findViewById(R.id.etUsername);
        etPass = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);

        // Gradient Button Text
        applyGradientToButton(btnLogin);

        // LOGIN LOGIC
        btnLogin.setOnClickListener(v -> {
            String username = etUser.getText().toString().trim();
            String password = etPass.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter credentials", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isValid = db.checkUserLogin(
                    username,
                    password,
                    DatabaseHelper.TABLE_OWNERS
            );

            if (isValid) {
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(
                        room_owners_login.this,
                        owner_home.class
                );
                startActivity(intent);
                finish();

            } else {
                Toast.makeText(this, "Invalid Username or Password", Toast.LENGTH_SHORT).show();
            }
        });

        // SIGN UP NAVIGATION
        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(
                    room_owners_login.this,
                    room_owners_register.class
            );
            startActivity(intent);
        });
    }

    // Gradient text for button
    private void applyGradientToButton(Button button) {
        int startColor = Color.parseColor("#8E2DE2");
        int endColor = Color.parseColor("#3A7BD5");

        button.post(() -> {
            Shader shader = new LinearGradient(
                    0,
                    0,
                    button.getPaint().measureText(button.getText().toString()),
                    0,
                    new int[]{startColor, endColor},
                    null,
                    Shader.TileMode.CLAMP
            );
            button.getPaint().setShader(shader);
            button.invalidate();
        });
    }
}
