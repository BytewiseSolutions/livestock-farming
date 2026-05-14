package com.example.relebohilemarupingfarmcaresystem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.relebohilemarupingfarmcaresystem.dashboard.admin.AdminDashboard;
import com.example.relebohilemarupingfarmcaresystem.dashboard.farmer.FarmerDashboard;
import com.example.relebohilemarupingfarmcaresystem.dashboard.veterinary.VetDashboard;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.example.relebohilemarupingfarmcaresystem.util.PasswordHash;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

public class MainActivity extends AppCompatActivity {
    EditText email, password;
    Button login;
    CheckBox rememberMe;
    TextView forgotPassword, register;
    SQLiteDatabase db;
    DBHelper dbHelper;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        login = findViewById(R.id.btnLogin);
        rememberMe = findViewById(R.id.remember_me);
        forgotPassword = findViewById(R.id.forgot_password);
        register = findViewById(R.id.txtRegister);

        dbHelper = new DBHelper(this);
        db = dbHelper.getReadableDatabase();

        loadRememberMe();

        login.setOnClickListener(v -> loginUser());
        register.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), Register.class));
        });
        forgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(this, ForgotPassword.class));
        });
    }

    private void loginUser() {
        String input = email.getText().toString().trim();
        String pass = password.getText().toString();

        if (input.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = dbHelper.loginUser(input);

        if (cursor.moveToFirst()) {
            try {
                String storedHash = cursor.getString(cursor.getColumnIndexOrThrow("password"));
                if (!PasswordHash.verify(pass, storedHash)) {
                    cursor.close();
                    Toast.makeText(this, "Invalid login credentials", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
                cursor.close();
                Toast.makeText(this, "Login error", Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id"));
            String firstName = cursor.getString(cursor.getColumnIndexOrThrow("first_name"));
            String lastName = cursor.getString(cursor.getColumnIndexOrThrow("last_name"));
            String emailVal = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String phoneVal = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
            String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));

            prefs = getSharedPreferences("session", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("user_id", userId);
            editor.putString("name", firstName + " " + lastName);
            editor.putString("email", emailVal);
            editor.putString("phone", phoneVal != null ? phoneVal : "");
            editor.putString("role", role);
            editor.apply();
            saveRememberMe(input, pass);
            Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();

            if (role.equals("Farmer")) {
                startActivity(new Intent(this, FarmerDashboard.class));
            } else if (role.equals("Vet")) {
                startActivity(new Intent(this, VetDashboard.class));
            } else if (role.equals("Admin")) {
                startActivity(new Intent(this, AdminDashboard.class));
            }
            finish();
        } else {
            Toast.makeText(this, "Invalid login credentials", Toast.LENGTH_SHORT).show();
        }
        cursor.close();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
        if (dbHelper != null) dbHelper.close();
    }

    private void saveRememberMe(String input, String pass) {
        prefs = getSharedPreferences("loginPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        if (rememberMe.isChecked()) {
            editor.putString("input", input);
            editor.putString("pass", pass);
            editor.putBoolean("remember", true);
        } else {
            editor.clear();
        }
        editor.apply();
    }

    private void loadRememberMe() {
        prefs = getSharedPreferences("loginPrefs", MODE_PRIVATE);

        if (prefs.getBoolean("remember", false)) {
            email.setText(prefs.getString("input", ""));
            password.setText(prefs.getString("pass", ""));
            rememberMe.setChecked(true);
        }
    }
}