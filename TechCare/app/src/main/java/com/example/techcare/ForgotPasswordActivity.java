package com.example.techcare;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.techcare.db.AppDatabase;
import com.example.techcare.db.User;
import com.google.android.material.textfield.TextInputEditText;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPhone, etNewPassword, etConfirmPassword;
    private Button btnVerify, btnResetPassword;
    private LinearLayout layoutNewPassword;
    private User userToUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        btnVerify = findViewById(R.id.btnVerify);
        layoutNewPassword = findViewById(R.id.layoutNewPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        btnVerify.setOnClickListener(v -> verifyUser());
        btnResetPassword.setOnClickListener(v -> resetPassword());
    }

    private void verifyUser() {
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please enter both email and phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        Handler handler = new Handler(Looper.getMainLooper());

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            User user = db.appDao().findByEmailAndPhone(email, phone);

            handler.post(() -> {
                if (user != null) {
                    userToUpdate = user;
                    layoutNewPassword.setVisibility(View.VISIBLE);
                    btnVerify.setVisibility(View.GONE);
                    etEmail.setEnabled(false);
                    etPhone.setEnabled(false);
                    Toast.makeText(this, "User verified. Please enter your new password.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "No user found with this email and phone number.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void resetPassword() {
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please enter and confirm your new password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        userToUpdate.password = newPassword;

        Handler handler = new Handler(Looper.getMainLooper());

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            db.appDao().updateUser(userToUpdate);

            handler.post(() -> {
                Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
