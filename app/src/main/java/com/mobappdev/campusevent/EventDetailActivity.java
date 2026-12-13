package com.mobappdev.campusevent;

import androidx.appcompat.app.AppCompatActivity;
import android.net.Uri;
import android.os.Bundle;
import android.database.Cursor;
import android.view.View;
import android.widget.*;
import android.graphics.Color;

public class EventDetailActivity extends AppCompatActivity {

    DatabaseHelper database;

    int eventId;
    int studentId;

    TextView title, description, date, time,
            location, organizer, capacity;

    Button registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        database = new DatabaseHelper(this);
        studentId = new SessionManager(this).getUserId();
        eventId = getIntent().getIntExtra("event_id", -1);

        title = findViewById(R.id.tvTitle);
        description = findViewById(R.id.tvDescription);
        date = findViewById(R.id.tvDate);
        time = findViewById(R.id.tvTime);
        location = findViewById(R.id.tvLocation);
        organizer = findViewById(R.id.tvOrganizer);
        capacity = findViewById(R.id.tvCapacity);
        registerButton = findViewById(R.id.btnRegister);

        registerButton.setOnClickListener(v -> register());

        loadEvent();
    }

    // LOAD EVENT DATA
    private void loadEvent() {

        if (eventId == -1) {

            Toast.makeText(this,
                    "Event not found",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        Cursor cursor = database.getEvent(eventId);

        if (cursor == null) {

            Toast.makeText(this,
                    "Unable to load event",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        try {

            if (cursor.moveToFirst()) {

                title.setText(cursor.getString(
                        cursor.getColumnIndexOrThrow("title")));

                description.setText(
                        "Description: " + cursor.getString(
                                cursor.getColumnIndexOrThrow("description")));

                date.setText(
                        "Date: " + cursor.getString(
                                cursor.getColumnIndexOrThrow("date")));

                time.setText(
                        "Time: " + cursor.getString(
                                cursor.getColumnIndexOrThrow("time")));

                location.setText(
                        "Location: " + cursor.getString(
                                cursor.getColumnIndexOrThrow("location")));

                organizer.setText(
                        "Organizer: " + cursor.getString(
                                cursor.getColumnIndexOrThrow("organizer")));

                capacity.setText(
                        "Capacity: " + cursor.getInt(
                                cursor.getColumnIndexOrThrow("capacity"))
                                + " participants");

                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow("image"));
                ImageView ivPoster = findViewById(R.id.ivEventPoster);
                View cardPoster = findViewById(R.id.cardPoster);
                if (imageUri != null && !imageUri.isEmpty()) {
                    try {
                        ivPoster.setImageURI(Uri.parse(imageUri));
                        cardPoster.setVisibility(View.VISIBLE);
                    } catch (Exception ignored) {}
                }

            } else {

                Toast.makeText(this,
                        "Event not found",
                        Toast.LENGTH_SHORT).show();

                finish();
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "Error loading event: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

            finish();

        } finally {

            cursor.close();
        }
    }

    // REGISTER EVENT
    private void register() {

        boolean success = database.registerEvent(
                eventId,
                studentId
        );

        if (success) {

            Toast.makeText(this,
                    "Registration Successful!",
                    Toast.LENGTH_LONG).show();

            registerButton.setText("REGISTERED");
            registerButton.setEnabled(false);

        } else {

            Toast.makeText(this,
                    "Already registered or event is full",
                    Toast.LENGTH_LONG).show();
        }
    }
}
