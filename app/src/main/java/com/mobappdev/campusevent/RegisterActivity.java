package com.mobappdev.campusevent;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etConfirm;
    private Spinner spMajor;
    private RadioGroup rgGender;
    private CheckBox cbAgree;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        db = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        spMajor = findViewById(R.id.spMajor);
        rgGender = findViewById(R.id.rgGender);
        cbAgree = findViewById(R.id.cbAgree);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoLogin = findViewById(R.id.tvGoLogin);

        btnRegister.setOnClickListener(v -> doRegister());
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void doRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (name.isEmpty()) { etName.setError("Name is required"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email format"); return;
        }
        if (pass.length() < 6) { etPassword.setError("Minimum 6 characters"); return; }
        if (!pass.equals(confirm)) { etConfirm.setError("Password do not match"); return; }
        if (spMajor.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a major first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (rgGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!cbAgree.isChecked()) {
            Toast.makeText(this, "Please agree to the terms & conditions", Toast.LENGTH_SHORT).show();
            return;
        }
        if (db.emailExists(email)) {
            etEmail.setError("Email is already registered"); return;
        }

        String major = spMajor.getSelectedItem().toString();
        String gender = rgGender.getCheckedRadioButtonId() == R.id.rbMale
                ? "Male" : "Female";

        if (db.registerUser(name, email, pass, major, gender)) {
            Toast.makeText(this, "Registration successful! Please log in", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Registration failed, please try again", Toast.LENGTH_SHORT).show();
        }
    }
}