package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

//

public class UserDataShowActivity extends AppCompatActivity {

    private LinearLayout buttonContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_data_show);

        buttonContainer = findViewById(R.id.buttonContainer);

        String profileName = getIntent().getStringExtra("profileName");
        TextView profileNameTextView = findViewById(R.id.textView4);
        profileNameTextView.setText(profileName);

        ImageButton buttonNavigateToSecondView = findViewById(R.id.imageButton);
        buttonNavigateToSecondView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(UserDataShowActivity.this, UserDataAddActivity.class);
                startActivity(intent);
            }
        });

        ImageButton buttonNavigateToFirstView = findViewById(R.id.imageButton2);
        buttonNavigateToFirstView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(UserDataShowActivity.this, ProfilesShowActivity.class);
                startActivity(intent);
            }
        });


        ImageButton deleteButton = findViewById(R.id.imageButton3);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(UserDataShowActivity.this, "User data file content cleared", Toast.LENGTH_SHORT).show();
                ActivityUtils.vibrate(UserDataShowActivity.this);
                ActivityUtils.reloadActivity(UserDataShowActivity.this);
            }
        });

    }


}

