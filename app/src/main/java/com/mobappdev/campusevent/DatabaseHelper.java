package com.mobappdev.campusevent;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Single SQLite helper for the whole app (one database file: campus_event.db).
 * Tables: users, events, registrations, attendance.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "campus_event.db";
    private static final int DB_VERSION = 3;

    public static final String STATUS_CONFIRMED = "Confirmed";
    public static final String ATT_PENDING = "Not Marked";
    public static final String ATT_PRESENT = "Present";
    public static final String ATT_ABSENT = "Absent";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "password TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "major TEXT," +
                "gender TEXT)");

        db.execSQL("CREATE TABLE events (" +
                "event_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "description TEXT," +
                "date TEXT," +
                "time TEXT," +
                "location TEXT," +
                "organizer TEXT," +
                "category TEXT," +
                "capacity INTEGER," +
                "image TEXT)");

        db.execSQL("CREATE TABLE registrations (" +
                "registration_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "event_id INTEGER NOT NULL," +
                "registration_date TEXT," +
                "status TEXT DEFAULT 'Confirmed'," +
                "UNIQUE(user_id, event_id)," +
                "FOREIGN KEY(user_id) REFERENCES users(user_id)," +
                "FOREIGN KEY(event_id) REFERENCES events(event_id))");

        db.execSQL("CREATE TABLE attendance (" +
                "attendance_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "registration_id INTEGER NOT NULL UNIQUE," +
                "attendance_status TEXT," +
                "FOREIGN KEY(registration_id) REFERENCES registrations(registration_id))");

        // Default admin account
        ContentValues admin = new ContentValues();
        admin.put("name", "Admin Campus");
        admin.put("email", "admin@campus.com");
        admin.put("password", hash("admin123"));
        admin.put("role", "admin");
        db.insert("users", null, admin);

        // Sample events
        insertEvent(db, "Technology Seminar",
                "Learn about the latest technology trends and innovations.",
                "20 December 2026", "09:00 AM", "Main Auditorium",
                "HIMA Informatics", "Seminar", 100, null);
        insertEvent(db, "Campus Photography Competition",
                "Show your photography skills and creativity.",
                "22 December 2026", "10:00 AM", "Campus Hall",
                "Photography Club", "Competition", 50, null);
        insertEvent(db, "Entrepreneurship Workshop",
                "Develop your business ideas and entrepreneurial skills.",
                "25 December 2026", "01:00 PM", "Meeting Room A",
                "BEM", "Workshop", 80, null);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        // Development-stage upgrade: rebuild the schema.
        db.execSQL("DROP TABLE IF EXISTS attendance");
        db.execSQL("DROP TABLE IF EXISTS registrations");
        db.execSQL("DROP TABLE IF EXISTS events");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // ===================== USERS =====================

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT 1 FROM users WHERE email = ?", new String[]{email});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public boolean registerUser(String name, String email, String password,
                                String major, String gender) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("password", hash(password));
        v.put("role", "student");
        v.put("major", major);
        v.put("gender", gender);
        return getWritableDatabase().insert("users", null, v) != -1;
    }

    public User login(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT user_id, name, email, role FROM users WHERE email = ? AND password = ?",
                new String[]{email, hash(password)});
        User user = null;
        if (c.moveToFirst()) {
            user = new User(c.getInt(0), c.getString(1), c.getString(2), c.getString(3));
        }
        c.close();
        return user;
    }

    public Cursor getUserDetails(int userId) {
        return getReadableDatabase().rawQuery(
                "SELECT name, email, major, user_id FROM users WHERE user_id = ?",
                new String[]{String.valueOf(userId)});
    }

    public boolean updateUser(int userId, String name, String email, String major) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("major", major);
        return getWritableDatabase().update("users", v, "user_id = ?",
                new String[]{String.valueOf(userId)}) > 0;
    }

    // ===================== EVENTS =====================

    public Cursor getAllEvents() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM events ORDER BY event_id DESC", null);
    }

    public Cursor getEvent(int eventId) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM events WHERE event_id = ?",
                new String[]{String.valueOf(eventId)});
    }

    public long addEvent(String title, String description, String date, String time,
                         String location, String organizer, int capacity, String image) {
        ContentValues values = eventValues(title, description, date, time,
                location, organizer, "General", capacity, image);
        return getWritableDatabase().insert("events", null, values);
    }

    public int updateEvent(int id, String title, String description, String date, String time,
                           String location, String organizer, int capacity, String image) {
        // category is kept as stored; it is not edited in the form
        ContentValues values = eventValues(title, description, date, time,
                location, organizer, null, capacity, image);
        values.remove("category");
        return getWritableDatabase().update("events", values, "event_id = ?",
                new String[]{String.valueOf(id)});
    }

    public int deleteEvent(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String[] arg = {String.valueOf(id)};
            db.execSQL("DELETE FROM attendance WHERE registration_id IN " +
                    "(SELECT registration_id FROM registrations WHERE event_id = ?)", arg);
            db.delete("registrations", "event_id = ?", arg);
            int deleted = db.delete("events", "event_id = ?", arg);
            db.setTransactionSuccessful();
            return deleted;
        } finally {
            db.endTransaction();
        }
    }

    private ContentValues eventValues(String title, String description, String date, String time,
                                      String location, String organizer, String category,
                                      int capacity, String image) {
        ContentValues v = new ContentValues();
        v.put("title", title);
        v.put("description", description);
        v.put("date", date);
        v.put("time", time);
        v.put("location", location);
        v.put("organizer", organizer);
        v.put("category", category);
        v.put("capacity", capacity);
        v.put("image", image);
        return v;
    }

    private void insertEvent(SQLiteDatabase db, String title, String description, String date,
                             String time, String location, String organizer, String category,
                             int capacity, String image) {
        db.insert("events", null, eventValues(title, description, date, time,
                location, organizer, category, capacity, image));
    }

    // ===================== REGISTRATIONS =====================

    public int getParticipantCount(int eventId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM registrations WHERE event_id = ? AND status = ?",
                new String[]{String.valueOf(eventId), STATUS_CONFIRMED});
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    /** Events the given user has registered for (includes registration status). */
    public Cursor getMyEvents(int userId) {
        return getReadableDatabase().rawQuery(
                "SELECT events.*, registrations.status " +
                        "FROM events INNER JOIN registrations " +
                        "ON events.event_id = registrations.event_id " +
                        "WHERE registrations.user_id = ? AND registrations.status = ? " +
                        "ORDER BY registrations.registration_id DESC",
                new String[]{String.valueOf(userId), STATUS_CONFIRMED});
    }

    /** Returns true if registered; false if event missing, duplicate, or full. */
    public boolean registerEvent(int eventId, int userId) {
        SQLiteDatabase db = getWritableDatabase();
        boolean success = false;
        db.beginTransaction();
        try {
            Cursor ev = db.rawQuery("SELECT capacity FROM events WHERE event_id = ?",
                    new String[]{String.valueOf(eventId)});
            if (!ev.moveToFirst()) { ev.close(); return false; }
            int capacity = ev.getInt(0);
            ev.close();

            Cursor existing = db.rawQuery(
                    "SELECT registration_id FROM registrations WHERE event_id = ? AND user_id = ?",
                    new String[]{String.valueOf(eventId), String.valueOf(userId)});
            boolean already = existing.moveToFirst();
            existing.close();
            if (already) return false;

            Cursor cnt = db.rawQuery(
                    "SELECT COUNT(*) FROM registrations WHERE event_id = ? AND status = ?",
                    new String[]{String.valueOf(eventId), STATUS_CONFIRMED});
            cnt.moveToFirst();
            int registered = cnt.getInt(0);
            cnt.close();
            if (registered >= capacity) return false;

            ContentValues v = new ContentValues();
            v.put("event_id", eventId);
            v.put("user_id", userId);
            v.put("registration_date",
                    new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
            v.put("status", STATUS_CONFIRMED);
            long id = db.insert("registrations", null, v);
            if (id != -1) {
                ContentValues a = new ContentValues();
                a.put("registration_id", id);
                a.put("attendance_status", ATT_PENDING);
                db.insert("attendance", null, a);
                db.setTransactionSuccessful();
                success = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
        return success;
    }

    public void cancelRegistration(int eventId, int userId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String[] args = {String.valueOf(eventId), String.valueOf(userId)};
            db.execSQL("DELETE FROM attendance WHERE registration_id IN " +
                    "(SELECT registration_id FROM registrations " +
                    "WHERE event_id = ? AND user_id = ?)", args);
            db.delete("registrations", "event_id = ? AND user_id = ?", args);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // ===================== PARTICIPANTS & ATTENDANCE =====================

    /**
     * Participants with student name, email, major and attendance.
     * Pass eventId = -1 to list participants of ALL events.
     */
    public Cursor getParticipants(int eventId) {
        String sql = "SELECT registrations.registration_id AS registration_id, " +
                "users.name AS student_name, users.email AS student_email, " +
                "users.major AS student_major, registrations.status AS status, " +
                "events.title AS event_title, " +
                "COALESCE(attendance.attendance_status, '" + ATT_PENDING + "') AS attendance_status " +
                "FROM registrations " +
                "INNER JOIN users ON registrations.user_id = users.user_id " +
                "INNER JOIN events ON registrations.event_id = events.event_id " +
                "LEFT JOIN attendance ON attendance.registration_id = registrations.registration_id ";
        if (eventId == -1) {
            return getReadableDatabase().rawQuery(
                    sql + "ORDER BY events.event_id DESC, registrations.registration_id DESC", null);
        }
        return getReadableDatabase().rawQuery(
                sql + "WHERE registrations.event_id = ? ORDER BY registrations.registration_id DESC",
                new String[]{String.valueOf(eventId)});
    }

    /** Insert or update the attendance record of a registration. */
    public void setAttendance(int registrationId, String status) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("attendance_status", status);
        int rows = db.update("attendance", v, "registration_id = ?",
                new String[]{String.valueOf(registrationId)});
        if (rows == 0) {
            v.put("registration_id", registrationId);
            db.insert("attendance", null, v);
        }
    }

    // ===================== UTIL =====================

    private static String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return input;
        }
    }
}
