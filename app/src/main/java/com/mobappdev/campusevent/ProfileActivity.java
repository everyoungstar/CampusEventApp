package com.mobappdev.campusevent;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;
    SessionManager sessionManager;
    SharedPreferences preferences;
    int userId;

    EditText nameInput, emailInput,
            studentIdInput, majorInput;
    ImageView ivProfileAvatar;
    ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        preferences = getSharedPreferences("StudentProfile", MODE_PRIVATE);
        userId = sessionManager.getUserId();

        nameInput = findViewById(R.id.etName);
        emailInput = findViewById(R.id.etEmail);
        studentIdInput = findViewById(R.id.etStudentId);
        majorInput = findViewById(R.id.etMajor);
        ivProfileAvatar = findViewById(R.id.ivProfileAvatar);

        emailInput.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (Exception ignored) {}
                            ivProfileAvatar.setImageURI(imageUri);
                            preferences.edit().putString("profile_image_uri_" + userId, imageUri.toString()).apply();
                            Toast.makeText(this, "Profile picture updated!", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        ivProfileAvatar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> saveProfile());
        findViewById(R.id.btnBack).setOnClickListener(v -> goBack());

        loadProfile();
    }

    // LOAD PROFILE FROM DATABASE & PREFERENCES
    private void loadProfile() {
        if (userId != -1) {
            try (Cursor cursor = databaseHelper.getUserDetails(userId)) {
                if (cursor != null && cursor.moveToFirst()) {
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                    String major = cursor.getString(cursor.getColumnIndexOrThrow("major"));
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("user_id"));

                    nameInput.setText(name != null ? name : "");
                    emailInput.setText(email != null ? email : "");
                    studentIdInput.setText(String.valueOf(id));
                    majorInput.setText(major != null ? major : "");
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error loading profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }

        String savedUriStr = preferences.getString("profile_image_uri_" + userId, null);
        if (savedUriStr != null) {
            try {
                Uri savedUri = Uri.parse(savedUriStr);
                ivProfileAvatar.setImageURI(savedUri);
            } catch (Exception ignored) {}
        }
    }

    // SAVE PROFILE
    private void saveProfile() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String major = majorInput.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || major.isEmpty()) {
            Toast.makeText(this, "Please complete all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Invalid email address");
            emailInput.requestFocus();
            return;
        }

        boolean success = databaseHelper.updateUser(userId, name, email, major);
        if (success) {
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
        }
    }

    private void goBack() {
        finish();
    }
}
