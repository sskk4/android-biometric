package com.example.myapplication;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

// obsługa wydarzenia gdy chcemy dodać profil użytkownika,
// zapisuje do pliku zaszyfrowane hasło korzystając z klasy Cryptography
// tworzy plik tekstowy, nazwą pliku jest token, który jest generowany w klasie Cryptography

public class ProfileAddActivity extends AppCompatActivity {

    private EditText loginEditText;
    private EditText passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_add);

        loginEditText = findViewById(R.id.editTextLogin);
        passwordEditText = findViewById(R.id.editTextPassword);

        Button buttonAdd = findViewById(R.id.button_login);
        buttonAdd.setOnClickListener((View view) -> saveDataToFile());
    }

    private void saveDataToFile() {
        String login = loginEditText.getText().toString();
        String password = passwordEditText.getText().toString();

        if (login.isEmpty() || password.isEmpty()) {
            ActivityUtils.vibrate(this);
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Cryptography cryptography = new Cryptography();

        String token = cryptography.generateToken();

        String hashedPassword = cryptography.hashPassword(password);

        if (hashedPassword == null) {
            Toast.makeText(this, "Error hashing password", Toast.LENGTH_SHORT).show();
            return;
        }

        String encryptedToken = cryptography.encryptToken(token);

        if (encryptedToken == null) {
            Toast.makeText(this, "Error encrypting token", Toast.LENGTH_SHORT).show();
            return;
        }

        String userDataToSave = "Login: " + login + "\nPassword: " + hashedPassword + "\nToken: " + encryptedToken + "\n";

        saveUserDataToGeneralFile(userDataToSave);

        createUserDataFile(token);

        Intent intent = new Intent(ProfileAddActivity.this, ProfilesShowActivity.class);
        startActivity(intent);
        finish();
    }

    private void saveUserDataToGeneralFile(String userData) {
        File generalFile = new File(getFilesDir(), "profiles.txt");

        try (FileOutputStream fos = new FileOutputStream(generalFile, true)) {
            fos.write(userData.getBytes());
            fos.write("\n".getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void createUserDataFile(String token) {
        String fileName = token + ".txt";

        File file = new File(getFilesDir(), fileName);

        try {
            file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}