package com.example.techcare;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.techcare.db.AppDatabase;
import com.example.techcare.db.User;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        TextInputEditText etName = findViewById(R.id.etName);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etPhone = findViewById(R.id.etPhone);
        TextInputEditText etPass = findViewById(R.id.etPass);
        TextInputEditText etConfirmPass = findViewById(R.id.etConfirmPass);
        CheckBox cbTerms = findViewById(R.id.cbTerms);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoToLogin = findViewById(R.id.tvGoToLogin);

        tvGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String confirmPass = etConfirmPass.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            } else if (!email.endsWith("@gmail.com")) {
                Toast.makeText(this, "Email must be a @gmail.com address", Toast.LENGTH_SHORT).show();
                return;
            } else if (pass.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show();
                return;
            } else if (!pass.equals(confirmPass)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            } else if (!cbTerms.isChecked()) {
                Toast.makeText(this, "Please agree to the Terms of Service", Toast.LENGTH_SHORT).show();
                return;
            }

            Handler handler = new Handler(Looper.getMainLooper());

            AppDatabase.databaseWriteExecutor.execute(() -> {
                AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
                User existingUser = db.appDao().findByEmail(email);
                if (existingUser != null) {
                    handler.post(() -> Toast.makeText(RegisterActivity.this, "Email already registered", Toast.LENGTH_SHORT).show());
                    return;
                }

                existingUser = db.appDao().findByPhone(phone);
                if (existingUser != null) {
                    handler.post(() -> Toast.makeText(RegisterActivity.this, "Phone number already registered", Toast.LENGTH_SHORT).show());
                    return;
                }

                User newUser = new User();
                newUser.fullName = name;
                newUser.email = email;
                newUser.phone = phone;
                newUser.password = pass;
                newUser.serviceLocation = "";
                newUser.professionalBio = "";

                db.appDao().registerUser(newUser);

                handler.post(() -> {
                    Toast.makeText(RegisterActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                });
            });
        });
    }
}