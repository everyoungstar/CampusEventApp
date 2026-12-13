package com.mobappdev.campusevent;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public void saveLogin(User u) {
        prefs.edit()
                .putBoolean("logged_in", true)
                .putInt("user_id", u.id)
                .putString("name", u.name)
                .putString("role", u.role)
                .apply();
    }

    public boolean isLoggedIn() { return prefs.getBoolean("logged_in", false); }
    public int getUserId()      { return prefs.getInt("user_id", -1); }
    public String getName()     { return prefs.getString("name", ""); }
    public String getRole()     { return prefs.getString("role", "student"); }
    public void logout()        { prefs.edit().clear().apply(); }
}