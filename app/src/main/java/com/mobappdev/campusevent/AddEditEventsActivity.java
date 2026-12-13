package com.mobappdev.campusevent;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class AddEditEventsActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private int eventId = -1;
    private EditText title, description, date, time, location, organizer, capacity;
    private ImageView ivEventPoster;
    private String imageUriStr = "";
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_add_edit_events);
        db = new DatabaseHelper(this);
        eventId = getIntent().getIntExtra("event_id", -1);

        TextView heading = findViewById(R.id.tvHeading);
        heading.setText(eventId == -1 ? "Add Event" : "Edit Event");

        title = findViewById(R.id.etTitle);
        description = findViewById(R.id.etDescription);
        date = findViewById(R.id.etDate);
        time = findViewById(R.id.etTime);
        location = findViewById(R.id.etLocation);
        organizer = findViewById(R.id.etOrganizer);
        capacity = findViewById(R.id.etCapacity);
        capacity.setInputType(InputType.TYPE_CLASS_NUMBER);
        setupPickers();
        ivEventPoster = findViewById(R.id.ivEventPoster);

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (Exception ignored) {}
                            imageUriStr = uri.toString();
                            ivEventPoster.setImageURI(uri);
                            Toast.makeText(this, "Poster selected", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        ivEventPoster.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> saveEvent());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());

        if (eventId != -1) loadEvent();
    }

    // Date and time are chosen with pickers so the format is always consistent.
    private void setupPickers() {
        date.setFocusable(false);
        date.setClickable(true);
        time.setFocusable(false);
        time.setClickable(true);

        date.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, y, m, d) -> {
                Calendar picked = Calendar.getInstance();
                picked.set(y, m, d);
                date.setText(new SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH)
                        .format(picked.getTime()));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        time.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, h, min) -> {
                Calendar picked = Calendar.getInstance();
                picked.set(Calendar.HOUR_OF_DAY, h);
                picked.set(Calendar.MINUTE, min);
                time.setText(new SimpleDateFormat("hh:mm a", Locale.ENGLISH)
                        .format(picked.getTime()));
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show();
        });
    }

    private void loadEvent() {
        Cursor c = db.getEvent(eventId);
        try { if (c != null && c.moveToFirst()) {
            title.setText(c.getString(c.getColumnIndexOrThrow("title")));
            description.setText(c.getString(c.getColumnIndexOrThrow("description")));
            date.setText(c.getString(c.getColumnIndexOrThrow("date")));
            time.setText(c.getString(c.getColumnIndexOrThrow("time")));
            location.setText(c.getString(c.getColumnIndexOrThrow("location")));
            organizer.setText(c.getString(c.getColumnIndexOrThrow("organizer")));
            capacity.setText(String.valueOf(c.getInt(c.getColumnIndexOrThrow("capacity"))));
            imageUriStr = c.getString(c.getColumnIndexOrThrow("image"));
            if (imageUriStr != null && !imageUriStr.isEmpty()) {
                try {
                    ivEventPoster.setImageURI(Uri.parse(imageUriStr));
                } catch (Exception ignored) {}
            }
        }} finally { if (c != null) c.close(); }
    }

    private void saveEvent() {
        String t = value(title), desc = value(description), d = value(date), tm = value(time), loc = value(location), org = value(organizer), cap = value(capacity);
        if (t.isEmpty() || d.isEmpty() || tm.isEmpty() || loc.isEmpty() || org.isEmpty() || cap.isEmpty()) { Toast.makeText(this,"Please complete all required fields",Toast.LENGTH_SHORT).show(); return; }
        int seats;
        try { seats = Integer.parseInt(cap); if (seats <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException ex) { capacity.setError("Enter a capacity greater than 0"); return; }
        long result;
        if (eventId == -1) result = db.addEvent(t,desc,d,tm,loc,org,seats,imageUriStr);
        else result = db.updateEvent(eventId,t,desc,d,tm,loc,org,seats,imageUriStr);
        if ((eventId == -1 && result != -1) || (eventId != -1 && result > 0)) { Toast.makeText(this,"Event saved",Toast.LENGTH_SHORT).show(); finish(); }
        else Toast.makeText(this,"Could not save event",Toast.LENGTH_SHORT).show();
    }
    private String value(EditText e) { return e.getText().toString().trim(); }
}
