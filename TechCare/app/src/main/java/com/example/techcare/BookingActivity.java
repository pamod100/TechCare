package com.example.techcare;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.techcare.db.AppDatabase;
import com.example.techcare.db.Booking;
import com.example.techcare.db.Notification;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingActivity extends AppCompatActivity {
    private EditText etDate, etTime, etIssueDetails;
    private AutoCompleteTextView actvDeviceType;
    private TextInputLayout tilIssueDetails, tilDate, tilTime, tilDeviceType;
    private ImageView ivPhotoPreview;
    private Uri selectedImageUri;
    private RadioGroup rgServiceMethod;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    ivPhotoPreview.setImageURI(selectedImageUri);
                    ivPhotoPreview.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        String serviceName = getIntent().getStringExtra("serviceName");
        int cost = getIntent().getIntExtra("serviceCost", 0);
        String[] deviceTypes = getIntent().getStringArrayExtra("deviceTypes");

        ((TextView) findViewById(R.id.tvServiceName)).setText(serviceName);
        ((TextView) findViewById(R.id.tvServiceCost)).setText("LKR " + cost + ".00 onwards");

        tilIssueDetails = findViewById(R.id.tilIssueDetails);
        etIssueDetails = findViewById(R.id.etIssueDetails);
        tilDate = findViewById(R.id.tilDate);
        etDate = findViewById(R.id.etDate);
        tilTime = findViewById(R.id.tilTime);
        etTime = findViewById(R.id.etTime);
        tilDeviceType = findViewById(R.id.tilDeviceType);
        actvDeviceType = findViewById(R.id.actvDeviceType);
        ivPhotoPreview = findViewById(R.id.ivPhotoPreview);
        Button btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
        rgServiceMethod = findViewById(R.id.rgServiceMethod);
        Button btnConfirm = findViewById(R.id.btnConfirmBooking);

        setDeviceTypeAdapter(deviceTypes);

        etDate.setOnClickListener(v -> showDatePicker());
        etTime.setOnClickListener(v -> showTimePicker());
        btnUploadPhoto.setOnClickListener(v -> openGallery());

        btnConfirm.setOnClickListener(v -> {
            if (validateInputs()) {
                SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                int userId = prefs.getInt("USER_ID", -1);

                if (userId != -1) {
                    String issueDetails = etIssueDetails.getText().toString();
                    String date = etDate.getText().toString();
                    String time = etTime.getText().toString();
                    String deviceType = actvDeviceType.getText().toString();

                    int selectedServiceId = rgServiceMethod.getCheckedRadioButtonId();
                    RadioButton rbService = findViewById(selectedServiceId);
                    String serviceMethod = rbService != null ? rbService.getText().toString() : "";

                    ExecutorService executor = Executors.newSingleThreadExecutor();
                    Handler handler = new Handler(Looper.getMainLooper());

                    executor.execute(() -> {
                        AppDatabase db = AppDatabase.getDatabase(this);
                        Booking newBooking = new Booking(userId, serviceName, issueDetails, deviceType, date, time, cost, "Scheduled", serviceMethod);
                        long bookingId = db.bookingDao().addBooking(newBooking);

                        // Send booking confirmation notification
                        String notificationTitle = "Booking Confirmed";
                        String notificationMessage = "Your booking for " + serviceName + " (" + deviceType + ") has been confirmed.";
                        db.appDao().addNotification(new Notification(userId, notificationTitle, notificationMessage));

                        // Schedule status updates
                        scheduleStatusUpdate(handler, db, bookingId, userId, serviceName, deviceType, "Under Repair", 60000, serviceMethod);
                        scheduleStatusUpdate(handler, db, bookingId, userId, serviceName, deviceType, "Completed", 120000, serviceMethod);

                        handler.post(() -> {
                            new MaterialAlertDialogBuilder(this)
                                    .setTitle("Booking Confirmed")
                                    .setMessage("Your booking has been successfully scheduled.")
                                    .setPositiveButton("OK", (dialog, which) -> finish())
                                    .show();
                        });
                    });
                }
            }
        });
    }

    private void scheduleStatusUpdate(Handler handler, AppDatabase db, long bookingId, int userId, String serviceName, String deviceType, String status, long delay, String serviceMethod) {
        handler.postDelayed(() -> {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                Booking booking = db.bookingDao().getBookingById(bookingId);
                if (booking != null && !booking.getStatus().equals("Canceled")) {
                    db.bookingDao().updateBookingStatus(bookingId, status);

                    String notificationTitle = "Repair Status Update";
                    String notificationMessage = "Your service for " + serviceName + " (" + deviceType + ") is now " + status;
                    if (status.equals("Completed")) {
                        notificationTitle = "Service Completed";
                        if (serviceMethod.equals("Service Center Drop-off")) {
                            Calendar calendar = Calendar.getInstance();
                            calendar.add(Calendar.DAY_OF_YEAR, 1);
                            int year = calendar.get(Calendar.YEAR);
                            int month = calendar.get(Calendar.MONTH) + 1;
                            int day = calendar.get(Calendar.DAY_OF_MONTH);
                            String pickupDate = day + "/" + month + "/" + year;
                            String pickupTime = "10:00 AM";
                            notificationMessage = "Your service for " + serviceName + " (" + deviceType + ") has been completed. You can pick it up on " + pickupDate + " at " + pickupTime;
                        } else {
                            notificationMessage = "Your service for " + serviceName + " (" + deviceType + ") has been completed.";
                        }
                        
                        // Schedule promotional offer after a delay
                        handler.postDelayed(() -> {
                            AppDatabase.databaseWriteExecutor.execute(() -> {
                                String promoTitle = "A Special Offer For You!";
                                String promoMessage = "Thank you for choosing TechCare! Get 25% off your next repair.";
                                db.appDao().addNotification(new Notification(userId, promoTitle, promoMessage));
                            });
                        }, 5000); // 5 seconds after completion
                    }
                    db.appDao().addNotification(new Notification(userId, notificationTitle, notificationMessage));
                }
            });
        }, delay);
    }

    private void setDeviceTypeAdapter(String[] deviceTypes) {
        if (deviceTypes != null && deviceTypes.length > 0) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, deviceTypes);
            actvDeviceType.setAdapter(adapter);
        } else {
            tilDeviceType.setVisibility(View.GONE);
        }
    }

    private boolean validateInputs() {
        tilIssueDetails.setError(null);
        tilDate.setError(null);
        tilTime.setError(null);
        tilDeviceType.setError(null);

        if (TextUtils.isEmpty(etIssueDetails.getText())) {
            tilIssueDetails.setError("Issue details are required");
            return false;
        }

        if (tilDeviceType.getVisibility() == View.VISIBLE && TextUtils.isEmpty(actvDeviceType.getText())) {
            tilDeviceType.setError("Please select a device type");
            return false;
        }

        if (TextUtils.isEmpty(etDate.getText())) {
            tilDate.setError("Please select a date");
            return false;
        }

        if (TextUtils.isEmpty(etTime.getText())) {
            tilTime.setError("Please select a time");
            return false;
        }

        if (rgServiceMethod.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select a service method", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, monthOfYear, dayOfMonth) -> {
            etDate.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1);
            tilDate.setError(null);
        }, year, month, day);
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePicker() {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute1) -> {
            etTime.setText(hourOfDay + ":" + minute1);
            tilTime.setError(null);
        }, hour, minute, false);
        timePickerDialog.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }
}
