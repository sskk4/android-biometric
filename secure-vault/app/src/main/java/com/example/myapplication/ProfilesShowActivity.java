package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Aktywność ta występuje po MainActivity, oraz pomyślnym uwierzytelnieniu przy pomocy biometrii
// Wyświetla stworzone profile w klasie ProfilesAddActivity,
// jako przyciski, które po kliknięciu przenoszą do formularza z logowaniem


public class ProfilesShowActivity extends AppCompatActivity {

    private List<UserData> userDataList;
    private LinearLayout buttonContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profiles_show);

        buttonContainer = findViewById(R.id.buttonContainer);
        userDataList = new ArrayList<>();

        loadUserData();
        createButtonsFromData();

        ImageButton buttonNavigateToProfileAddActivity = findViewById(R.id.imageButton);
        buttonNavigateToProfileAddActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ProfilesShowActivity.this, ProfileAddActivity.class);
                startActivity(intent);
            }
        });

        ImageButton buttonNavigateToMainActivity = findViewById(R.id.imageButton2);
        buttonNavigateToMainActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ProfilesShowActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });


        ImageButton deleteButton = findViewById(R.id.imageButton3);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clearUserDataFile();
                Toast.makeText(ProfilesShowActivity.this, "User data file content cleared", Toast.LENGTH_SHORT).show();
                ActivityUtils.vibrate(ProfilesShowActivity.this);
                ActivityUtils.reloadActivity(ProfilesShowActivity.this);
            }
        });

    }

    private void createButtonsFromData() {
        for (UserData userData : userDataList) {
            createButton(userData.getLogin());
        }
    }

    private void createButton(String login) {
        Button newButton = new Button(this);
        newButton.setId(View.generateViewId());
        newButton.setText(login);
        newButton.setBackgroundResource(R.drawable.button_background);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        int marginInPixels = getResources().getDimensionPixelSize(R.dimen.button_margin);
        params.setMargins(0, marginInPixels, 0, marginInPixels);
        newButton.setLayoutParams(params);

        newButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ProfilesShowActivity.this, ProfileEntryActivity.class);
                intent.putExtra("profileName", login);
                startActivity(intent);
            }
        });

        buttonContainer.addView(newButton);
    }

    private void clearUserDataFile() {
        File file = new File(getFilesDir(), "profiles.txt");
        try {
            FileWriter fileWriter = new FileWriter(file, false);
            fileWriter.write("");
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadUserData() {
        userDataList = new ArrayList<>();

        File file = new File(getFilesDir(), "profiles.txt");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            String login = null;

            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    if (line.startsWith("Login:")) {
                        if (login != null) {
                            userDataList.add(new UserData(login));
                            login = null;
                        }
                        login = line.replace("Login:", "").trim();
                    }  else {
                        Log.e("LoadDataError", "Incorrect line format: " + line);
                    }
                }
            }

            if (login != null) {
                userDataList.add(new UserData(login));
            }

        } catch (IOException e) {
            e.printStackTrace();
            Log.e("LoadDataError", "Error loading user data", e);
        }

    }

    public class UserData {
        private String login;
        public UserData(String login) {
            this.login = login;
        }
        public String getLogin() {
            return login;
        }
    }


}