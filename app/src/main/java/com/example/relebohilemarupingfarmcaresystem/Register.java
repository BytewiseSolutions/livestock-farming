package com.example.relebohilemarupingfarmcaresystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

public class Register extends AppCompatActivity {
    EditText firstName, lastName, email, phone, password;
    Button btnRegister;
    TextView txtLogin;

    DBHelper dbHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firstName = findViewById(R.id.first_name);
        lastName = findViewById(R.id.last_name);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.phone);
        password = findViewById(R.id.password);
        btnRegister = findViewById(R.id.btnRegister);
        txtLogin = findViewById(R.id.txtLogin);

        dbHelper = new DBHelper(this);

        btnRegister.setOnClickListener(v -> registerUser());

        txtLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String fName = firstName.getText().toString().trim();
        String lName = lastName.getText().toString().trim();
        String mail = email.getText().toString().trim();
        String phoneNum = phone.getText().toString().trim();
        String pass = password.getText().toString().trim();

        if (fName.isEmpty() || lName.isEmpty() || mail.isEmpty() ||
                phoneNum.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            boolean success = dbHelper.registerUser(fName, lName, mail, phoneNum, pass, "Farmer");
            if (success) {
                Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "User already exists", Toast.LENGTH_SHORT).show();
            }
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            Toast.makeText(this, "Registration error", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}