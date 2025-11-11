package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

// aktywność, która obsługuje logowanie do wcześniej utworzonego profilu z klasy ProfileAddActivity
// logowanie przebiega w taki sposób, że wyszukujemy z pliku tekstowego nazwe profilu,
// oraz zaszyfrowane hasło i zaszyfrowany token.
// Odszyfrowanie tokenu i hasła.
// walidacja
// Przenosi do aktywnosci zwiazanej z zapisywaniem haseł


public class ProfileEntryActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_entry);

        String profileName = getIntent().getStringExtra("profileName");

        TextView profileNameTextView = findViewById(R.id.profile_name);
        EditText passwordEditText = findViewById(R.id.editTextPassword);

        profileNameTextView.setText(profileName);

        Button loginButton = findViewById(R.id.button_login);
        loginButton.setOnClickListener(view -> {
            String enteredPassword = passwordEditText.getText().toString();
            if (isValidPassword(profileName, enteredPassword)) {
                Intent intent = new Intent(ProfileEntryActivity.this, UserDataShowActivity.class);
                intent.putExtra("profileName", profileName);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Invalid password", Toast.LENGTH_SHORT).show();
                ActivityUtils.vibrate(this);
            }
        });
    }


    private boolean isValidPassword(String login, String password) {
        Cryptography cryptography = new Cryptography();
        String hashedPassword = cryptography.hashPassword(password);
        if (hashedPassword == null) {
            return false;
        }

        File file = new File(getFilesDir(), "profiles.txt");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            String storedLogin = null;
            String storedHashedPassword = null;

            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    if (line.startsWith("Login:") && line.contains(login)) {
                        storedLogin = login;
                        while ((line = reader.readLine()) != null && !line.startsWith("Login:")) {
                            if (line.startsWith("Password:")) {
                                storedHashedPassword = line.replace("Password:", "").trim();
                            }
                            if (line.startsWith("Token:")) {
                                String token = line.replace("Token:", "").trim();
                            }
                        }
                        if (storedHashedPassword != null && storedHashedPassword.equals(hashedPassword)) {
                            return true;
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }



}