package com.mobappdev.campusevent;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn()) { finish(); return; }

        ((TextView) findViewById(R.id.tvWelcome))
                .setText("Hello, " + session.getName());

        findViewById(R.id.cardManage).setOnClickListener(v ->
                startActivity(new Intent(this, ManageEventActivity.class)));
        findViewById(R.id.cardParticipants).setOnClickListener(v ->
                startActivity(new Intent(this, ParticipantsActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

}