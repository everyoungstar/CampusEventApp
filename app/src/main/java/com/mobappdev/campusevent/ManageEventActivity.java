package com.mobappdev.campusevent;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

public class ManageEventActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private LinearLayout list;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_manage_event);
        db = new DatabaseHelper(this);

        list = findViewById(R.id.eventListContainer);
        findViewById(R.id.btnAddEvent).setOnClickListener(v -> startActivity(new Intent(this, AddEditEventsActivity.class)));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override protected void onResume() { super.onResume(); loadEvents(); }

    private void loadEvents() {
        list.removeAllViews();
        Cursor c = db.getAllEvents();
        try {
            if (c == null || c.getCount() == 0) {
                TextView t = new TextView(this);
                t.setText("No events yet. Tap + Add Event to create one.");
                t.setTextSize(16);
                t.setPadding(8,30,8,20);
                t.setTextColor(Color.parseColor("#4B5563"));
                list.addView(t);
                return;
            }
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow("event_id"));
                String title = c.getString(c.getColumnIndexOrThrow("title"));
                String date = c.getString(c.getColumnIndexOrThrow("date"));
                String time = c.getString(c.getColumnIndexOrThrow("time"));
                String location = c.getString(c.getColumnIndexOrThrow("location"));
                int capacity = c.getInt(c.getColumnIndexOrThrow("capacity"));

                View cardView = getLayoutInflater().inflate(R.layout.item_event_card, list, false);
                TextView tvTitle = cardView.findViewById(R.id.tvCardTitle);
                TextView tvInfo = cardView.findViewById(R.id.tvCardInfo);
                LinearLayout btnContainer = cardView.findViewById(R.id.cardButtonContainer);

                tvTitle.setText(title);
                tvInfo.setText("📅 " + date + " • ⏰ " + time + "\n📍 " + location + "\n👥 Participants: " + db.getParticipantCount(id) + " / " + capacity);

                // Compact, aligned action area: two primary actions and one quiet destructive action.
                LinearLayout primaryRow = new LinearLayout(this);
                primaryRow.setOrientation(LinearLayout.HORIZONTAL);
                primaryRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView edit = createAction("Edit event", "#713B4B", Color.WHITE);
                edit.setOnClickListener(v -> {
                    Intent i = new Intent(this, AddEditEventsActivity.class);
                    i.putExtra("event_id", id);
                    startActivity(i);
                });

                TextView participants = createAction("Participants", "#4B5563", Color.WHITE);
                participants.setOnClickListener(v -> {
                    Intent i = new Intent(this, ParticipantsActivity.class);
                    i.putExtra("event_id", id);
                    startActivity(i);
                });

                LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, dp(48), 1f);
                half.setMargins(0, 0, dp(6), 0);
                primaryRow.addView(edit, half);

                LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, dp(48), 1f);
                half2.setMargins(dp(6), 0, 0, 0);
                primaryRow.addView(participants, half2);
                btnContainer.addView(primaryRow);

                TextView delete = createAction("Delete event", "#FCEBEC", Color.parseColor("#A33B45"));
                GradientDrawable deleteBg = new GradientDrawable();
                deleteBg.setColor(Color.parseColor("#FCEBEC"));
                deleteBg.setCornerRadius(dp(3));
                deleteBg.setStroke(dp(1), Color.parseColor("#E8C8CB"));
                delete.setBackground(deleteBg);
                delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                        .setTitle("Delete event?")
                        .setMessage("This will also remove its registrations.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete", (d,w) -> {
                            db.deleteEvent(id);
                            loadEvents();
                            Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show();
                        }).show());

                LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(-1, dp(44));
                deleteParams.setMargins(0, dp(8), 0, 0);
                btnContainer.addView(delete, deleteParams);

                list.addView(cardView);
            }
        } finally { if (c != null) c.close(); }
    }

    private TextView createAction(String label, String background, int textColor) {
        TextView action = new TextView(this);
        action.setText(label);
        action.setTextColor(textColor);
        action.setTextSize(14);
        action.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        action.setGravity(Gravity.CENTER);
        action.setAllCaps(false);
        action.setClickable(true);
        action.setFocusable(true);
        action.setPadding(dp(8), 0, dp(8), 0);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.parseColor(background));
        shape.setCornerRadius(dp(3));
        action.setBackground(shape);
        return action;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
