package com.mobappdev.campusevent;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Shows participants with name, email, major and attendance.
 * Opened with an "event_id" extra -> one event; without it -> all events.
 */
public class ParticipantsActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private LinearLayout list;
    private int eventId;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_participants);
        db = new DatabaseHelper(this);
        eventId = getIntent().getIntExtra("event_id", -1);

        list = findViewById(R.id.participantsListContainer);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadParticipants();
    }

    private void loadParticipants() {
        list.removeAllViews();
        Cursor c = db.getParticipants(eventId);
        try {
            if (c == null || c.getCount() == 0) {
                TextView empty = new TextView(this);
                empty.setText("No participants registered yet.");
                empty.setTextSize(16);
                empty.setPadding(8, 30, 8, 20);
                empty.setTextColor(Color.parseColor("#4B5563"));
                list.addView(empty);
                return;
            }
            while (c.moveToNext()) {
                final int regId = c.getInt(c.getColumnIndexOrThrow("registration_id"));
                String event = c.getString(c.getColumnIndexOrThrow("event_title"));
                String name = c.getString(c.getColumnIndexOrThrow("student_name"));
                String email = c.getString(c.getColumnIndexOrThrow("student_email"));
                String major = c.getString(c.getColumnIndexOrThrow("student_major"));
                String status = c.getString(c.getColumnIndexOrThrow("status"));
                String attendance = c.getString(c.getColumnIndexOrThrow("attendance_status"));

                View card = getLayoutInflater().inflate(R.layout.item_event_card, list, false);
                TextView tvTitle = card.findViewById(R.id.tvCardTitle);
                TextView tvInfo = card.findViewById(R.id.tvCardInfo);
                LinearLayout btnContainer = card.findViewById(R.id.cardButtonContainer);

                tvTitle.setText("👤 " + name);
                tvInfo.setText("🎉 Event: " + event
                        + "\n✉️ " + email
                        + "\n🎓 " + (major == null || major.isEmpty() ? "-" : major)
                        + "\n🔖 Registration: " + status
                        + "\n✅ Attendance: " + attendance);

                Button present = makeButton("MARK PRESENT", "#2E7D32", Color.WHITE);
                present.setOnClickListener(v -> {
                    db.setAttendance(regId, DatabaseHelper.ATT_PRESENT);
                    loadParticipants();
                });
                Button absent = makeButton("MARK ABSENT", "#FEE2E2", Color.parseColor("#DC2626"));
                absent.setOnClickListener(v -> {
                    db.setAttendance(regId, DatabaseHelper.ATT_ABSENT);
                    loadParticipants();
                });
                btnContainer.addView(present);
                btnContainer.addView(absent);

                list.addView(card);
            }
        } finally {
            if (c != null) c.close();
        }
    }

    private Button makeButton(String text, String bg, int textColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setBackgroundColor(Color.parseColor(bg));
        b.setTextColor(textColor);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 8, 0, 0);
        b.setLayoutParams(p);
        return b;
    }
}
