package com.example.techcare;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.techcare.db.AppDatabase;
import com.example.techcare.db.User;

public class ManageProfileActivity extends AppCompatActivity {
    private EditText etFirstName, etLastName, etEmailAddress, etPhoneNumber, etServiceLocation, etProfessionalBio;
    private ProgressBar progressBar;
    private TextView tvProgressText, tvManageProfileName, tvManageProfileEmail;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_profile);

        // Initialize views
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmailAddress = findViewById(R.id.etEmailAddress);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etServiceLocation = findViewById(R.id.etServiceLocation);
        etProfessionalBio = findViewById(R.id.etProfessionalBio);
        progressBar = findViewById(R.id.progressBar);
        tvProgressText = findViewById(R.id.tvProgressText);
        tvManageProfileName = findViewById(R.id.tvManageProfileName);
        tvManageProfileEmail = findViewById(R.id.tvManageProfileEmail);
        Button btnSaveChanges = findViewById(R.id.btnSaveChanges);

        loadUserData();

        btnSaveChanges.setOnClickListener(v -> saveChanges());
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        int userId = prefs.getInt("USER_ID", -1);
        Handler handler = new Handler(Looper.getMainLooper());

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            currentUser = db.appDao().getUserById(userId);

            handler.post(() -> {
                if (currentUser != null) {
                    // Defensively check for null before using fullName
                    if (currentUser.fullName != null && !currentUser.fullName.isEmpty()) {
                        String[] nameParts = currentUser.fullName.split(" ", 2);
                        etFirstName.setText(nameParts.length > 0 ? nameParts[0] : "");
                        etLastName.setText(nameParts.length > 1 ? nameParts[1] : "");
                        tvManageProfileName.setText(currentUser.fullName);
                    } else {
                        etFirstName.setText("");
                        etLastName.setText("");
                        tvManageProfileName.setText("No Name Provided");
                    }

                    etEmailAddress.setText(currentUser.email != null ? currentUser.email : "");
                    etPhoneNumber.setText(currentUser.phone != null ? currentUser.phone : "");
                    etServiceLocation.setText(currentUser.serviceLocation != null ? currentUser.serviceLocation : "");
                    etProfessionalBio.setText(currentUser.professionalBio != null ? currentUser.professionalBio : "");
                    tvManageProfileEmail.setText(currentUser.email != null ? currentUser.email : "");

                    updateProfileCompletion();
                }
            });
        });
    }

    private void updateProfileCompletion() {
        int filledFields = 0;
        if (etFirstName.getText() != null && !etFirstName.getText().toString().isEmpty()) filledFields++;
        if (etLastName.getText() != null && !etLastName.getText().toString().isEmpty()) filledFields++;
        if (etEmailAddress.getText() != null && !etEmailAddress.getText().toString().isEmpty()) filledFields++;
        if (etPhoneNumber.getText() != null && !etPhoneNumber.getText().toString().isEmpty()) filledFields++;
        if (etServiceLocation.getText() != null && !etServiceLocation.getText().toString().isEmpty()) filledFields++;
        if (etProfessionalBio.getText() != null && !etProfessionalBio.getText().toString().isEmpty()) filledFields++;

        int progress = (int) ((filledFields / 6.0) * 100);
        progressBar.setProgress(progress);
        tvProgressText.setText(progress + "% complete • Complete all sections to reach 100%");
    }

    private void saveChanges() {
        if (currentUser == null) {
            Toast.makeText(this, "Error: User not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();

        // Update the fields of the existing currentUser object
        currentUser.fullName = firstName + " " + lastName;
        currentUser.email = etEmailAddress.getText().toString().trim();
        currentUser.phone = etPhoneNumber.getText().toString().trim();
        currentUser.serviceLocation = etServiceLocation.getText().toString().trim();
        currentUser.professionalBio = etProfessionalBio.getText().toString().trim();

        Handler handler = new Handler(Looper.getMainLooper());

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            db.appDao().updateUser(currentUser); // Save the updated object

            handler.post(() -> {
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish(); // Close the activity and return to the profile screen
            });
        });
    }
}