package com.mobappdev.campusevent;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import android.graphics.Color;

public class MyEventsActivity extends AppCompatActivity {

    DatabaseHelper database;

    int studentId;

    LinearLayout eventContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_events);

        database = new DatabaseHelper(this);
        studentId = new SessionManager(this).getUserId();
        eventContainer = findViewById(R.id.eventContainer);
    }

    // Reload events whenever page opens
    @Override
    protected void onResume() {
        super.onResume();
        loadMyEvents();
    }

    // LOAD REGISTERED EVENTS
    private void loadMyEvents() {

        eventContainer.removeAllViews();

        Cursor cursor = null;

        try {

            cursor = database.getMyEvents(studentId);

            if (cursor == null) {
                showMessage("Unable to load events.");
                return;
            }

            if (cursor.getCount() == 0) {

                showMessage(
                        "You haven't registered for any events yet."
                );

            } else {

                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("event_id")
                    );

                    String name = cursor.getString(
                            cursor.getColumnIndexOrThrow("title")
                    );

                    String date = cursor.getString(
                            cursor.getColumnIndexOrThrow("date")
                    );

                    String place = cursor.getString(
                            cursor.getColumnIndexOrThrow("location")
                    );

                    String status = cursor.getString(
                            cursor.getColumnIndexOrThrow("status")
                    );

                    String image = cursor.getString(
                            cursor.getColumnIndexOrThrow("image")
                    );

                    addEventCard(
                            id, name, date, place, status, image
                    );
                }
            }

        } catch (Exception e) {

            showMessage("Error: " + e.getMessage());

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // EMPTY MESSAGE
    private void showMessage(String message) {

        TextView empty = new TextView(this);

        empty.setText(message);
        empty.setTextSize(16);
        empty.setTextColor(Color.parseColor("#4B5563"));
        empty.setPadding(10, 40, 10, 20);

        eventContainer.addView(empty);
    }

    // EVENT CARD
    private void addEventCard(
            int id,
            String name,
            String date,
            String place,
            String status,
            String imageUri) {

        View cardView = getLayoutInflater().inflate(R.layout.item_event_card, eventContainer, false);

        TextView tvTitle = cardView.findViewById(R.id.tvCardTitle);
        TextView tvInfo = cardView.findViewById(R.id.tvCardInfo);
        LinearLayout btnContainer = cardView.findViewById(R.id.cardButtonContainer);
        ImageView ivPoster = cardView.findViewById(R.id.ivEventPoster);

        tvTitle.setText(name);
        tvInfo.setText("📅 Date: " + date + "\n📍 Location: " + place + "\n⭐ Status: " + status);

        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                ivPoster.setImageURI(Uri.parse(imageUri));
                ivPoster.setVisibility(View.VISIBLE);
            } catch (Exception ignored) {}
        }

        // Detail Button
        Button detailButton = new Button(this);

        detailButton.setText("VIEW DETAILS");
        detailButton.setBackgroundColor(Color.parseColor("#713B4B"));
        detailButton.setTextColor(Color.WHITE);

        // Cancel Button
        Button cancelButton = new Button(this);

        cancelButton.setText("CANCEL REGISTRATION");
        cancelButton.setBackgroundColor(Color.parseColor("#FEE2E2"));
        cancelButton.setTextColor(Color.parseColor("#DC2626"));

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 8, 0, 0);

        detailButton.setLayoutParams(btnParams);
        cancelButton.setLayoutParams(btnParams);

        detailButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MyEventsActivity.this,
                    EventDetailActivity.class
            );

            intent.putExtra("event_id", id);

            startActivity(intent);
        });

        cancelButton.setOnClickListener(v -> {

            new AlertDialog.Builder(
                    MyEventsActivity.this
            )
                    .setTitle("Cancel Registration")
                    .setMessage(
                            "Are you sure you want to cancel?"
                    )
                    .setPositiveButton("Yes", (dialog, which) -> {

                        database.cancelRegistration(
                                id, studentId
                        );

                        Toast.makeText(
                                MyEventsActivity.this,
                                "Registration cancelled",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadMyEvents();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // Add Views
        btnContainer.addView(detailButton);
        btnContainer.addView(cancelButton);

        eventContainer.addView(cardView);
    }
}
