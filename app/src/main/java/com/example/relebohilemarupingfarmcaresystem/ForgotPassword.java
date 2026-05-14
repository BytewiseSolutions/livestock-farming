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

public class ForgotPassword extends AppCompatActivity {
  EditText inputUser, newPassword;
  TextView login;
  Button btnReset;
  DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        inputUser = findViewById(R.id.etUserInput);
        newPassword = findViewById(R.id.etNewPassword);
        btnReset = findViewById(R.id.btnResetPassword);
        login = findViewById(R.id.txtLogin);

        dbHelper = new DBHelper(this);

        btnReset.setOnClickListener(v -> resetPassword());
        login.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), MainActivity.class));
        });
    }

    private void resetPassword() {
        String input = inputUser.getText().toString().trim();
        String newPass = newPassword.getText().toString().trim();

        if (input.isEmpty() || newPass.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            boolean success = dbHelper.resetPassword(input, newPass);
            if (success) {
                Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            }
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            Toast.makeText(this, "Reset error", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}