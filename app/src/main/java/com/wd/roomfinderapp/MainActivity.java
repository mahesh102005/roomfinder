package com.wd.roomfinderapp;



import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnOwners = findViewById(R.id.seekers_home_btnRoomOwners);
        Button btnSeekers = findViewById(R.id.seekers_home_btnRoomSeekers);

        // Navigate to Room Owners Login
        btnOwners.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, room_owners_login.class);
                startActivity(intent);
            }
        });



        // Navigate to Room Seekers Login
        btnSeekers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, room_seekers_login.class);
                startActivity(intent);
            }
        });
    }
}

