package com.mobappdev.campusevent;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

public class BrowseEventsActivity extends AppCompatActivity {

    private DatabaseHelper database;
    private LinearLayout eventContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_events);

        database = new DatabaseHelper(this);
        eventContainer = findViewById(R.id.eventContainer);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {
        eventContainer.removeAllViews();
        Cursor cursor = null;
        try {
            cursor = database.getAllEvents();
            if (cursor == null || cursor.getCount() == 0) {
                TextView empty = new TextView(this);
                empty.setText("No events available.");
                empty.setTextSize(16);
                empty.setPadding(8, 30, 8, 20);
                empty.setTextColor(Color.parseColor("#4B5563"));
                eventContainer.addView(empty);
                return;
            }

            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("event_id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                String location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                String image = cursor.getString(cursor.getColumnIndexOrThrow("image"));
                addEventCard(id, title, date, time, location, image);
            }
        } catch (Exception e) {
            TextView error = new TextView(this);
            error.setText("Unable to load events: " + e.getMessage());
            error.setTextColor(Color.RED);
            eventContainer.addView(error);
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    private void addEventCard(int id, String title, String date,
                              String time, String location, String imageUri) {
        View cardView = getLayoutInflater().inflate(R.layout.item_event_card, eventContainer, false);

        TextView tvTitle = cardView.findViewById(R.id.tvCardTitle);
        TextView tvInfo = cardView.findViewById(R.id.tvCardInfo);
        LinearLayout btnContainer = cardView.findViewById(R.id.cardButtonContainer);
        ImageView ivPoster = cardView.findViewById(R.id.ivEventPoster);

        tvTitle.setText(title);
        tvInfo.setText("📅 Date: " + date + "\n⏰ Time: " + time + "\n📍 Location: " + location);

        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                ivPoster.setImageURI(Uri.parse(imageUri));
                ivPoster.setVisibility(View.VISIBLE);
            } catch (Exception ignored) {}
        }

        Button details = new Button(this);
        details.setText("VIEW DETAILS");
        details.setTextColor(Color.WHITE);
        details.setBackgroundColor(Color.parseColor("#A65F70"));

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 8, 0, 0);
        details.setLayoutParams(btnParams);

        details.setOnClickListener(v -> {
            Intent intent = new Intent(this, EventDetailActivity.class);
            intent.putExtra("event_id", id);
            startActivity(intent);
        });

        btnContainer.addView(details);
        eventContainer.addView(cardView);
    }
}
