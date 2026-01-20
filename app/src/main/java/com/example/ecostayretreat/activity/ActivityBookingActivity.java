package com.example.ecostayretreat.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;
import com.example.ecostayretreat.model.Activity;
import com.example.ecostayretreat.receiver.NotificationReceiver;
import com.example.ecostayretreat.R;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.ActivityServiceBookingBinding;
import com.example.ecostayretreat.util.NotificationHelper;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ActivityBookingActivity extends AppCompatActivity {
    public static final String EXTRA_SERVICE_ID = "extra_service_id";
    private ActivityServiceBookingBinding binding;
    private DatabaseHelper databaseHelper;
    private Activity currentActivity;
    private Calendar selectedDateTime;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    // Hardcoded Activity IDs for Business Logic
    private static final int ACTIVITY_ID_HIKE = 1;
    private static final int ACTIVITY_ID_WORKSHOP = 2;
    private static final int ACTIVITY_ID_BIRDWATCHING = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityServiceBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        databaseHelper = new DatabaseHelper(this);
        selectedDateTime = Calendar.getInstance();

        int serviceId = getIntent().getIntExtra(EXTRA_SERVICE_ID, -1);
        if (serviceId == -1) {
            Toast.makeText(this, "Error: Service not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentActivity = databaseHelper.getServiceById(serviceId);
        if (currentActivity != null) {
            populateUi();
            displayTimeConstraints();
        } else {
            Toast.makeText(this, "Error: Service data could not be loaded.", Toast.LENGTH_SHORT).show();
            finish();
        }

        setupClickListeners();
        validateSelections();
    }

    private void populateUi() {
        binding.textViewServiceNameHeader.setText(currentActivity.getServiceName());
        Resources resources = getResources();
        int resourceId = resources.getIdentifier(currentActivity.getImageUrl(), "drawable", getPackageName());
        if (resourceId != 0) {
            binding.imageViewServiceDetail.setImageResource(resourceId);
        } else {
            binding.imageViewServiceDetail.setImageResource(R.color.primary_variant);
        }
    }

    private void displayTimeConstraints() {
        String constraintText = "";
        switch (currentActivity.getId()) {
            case ACTIVITY_ID_HIKE:
                constraintText = "Tours start between 8:00 AM and 2:00 PM.";
                break;
            case ACTIVITY_ID_WORKSHOP:
                constraintText = "Available from 10:00 AM to 4:00 PM.";
                break;
            case ACTIVITY_ID_BIRDWATCHING:
                constraintText = "Best viewing times are 6-9 AM and 4-6 PM.";
                break;
        }

        if (!constraintText.isEmpty()) {
            binding.textViewTimeConstraint.setText(constraintText);
            binding.textViewTimeConstraint.setVisibility(View.VISIBLE);
        }
    }

    private void setupClickListeners() {
        binding.textViewSelectDate.setOnClickListener(v -> showDatePickerDialog());
        binding.textViewSelectTime.setOnClickListener(v -> showTimePickerDialog());
        binding.buttonConfirmReservation.setOnClickListener(v -> confirmReservation());
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDateTime.set(Calendar.YEAR, year);
            selectedDateTime.set(Calendar.MONTH, month);
            selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            binding.textViewSelectDate.setText(dateFormat.format(selectedDateTime.getTime()));
            validateSelections();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePickerDialog() {
        Calendar calendar = (Calendar) selectedDateTime.clone();
        int initHour = calendar.get(Calendar.HOUR_OF_DAY);
        int initMinute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
            selectedDateTime.set(Calendar.MINUTE, minute);
            binding.textViewSelectTime.setText(timeFormat.format(selectedDateTime.getTime()));
            validateSelections();
        }, initHour, initMinute, false);

        timePickerDialog.show();
    }

    private void validateSelections() {
        // Reset error messages
        binding.textViewDateError.setVisibility(View.GONE);
        binding.textViewTimeError.setVisibility(View.GONE);

        // Check if date is selected
        if (binding.textViewSelectDate.getText().toString().trim().isEmpty()) {
            binding.textViewDateError.setText("Please select a date");
            binding.textViewDateError.setVisibility(View.VISIBLE);
            showConfirmButton(false);
            return;
        }

        // Check if time is selected
        if (binding.textViewSelectTime.getText().toString().trim().isEmpty()) {
            binding.textViewTimeError.setText("Please select a time");
            binding.textViewTimeError.setVisibility(View.VISIBLE);
            showConfirmButton(false);
            return;
        }

        // Check if selected datetime is in the past
        Calendar now = Calendar.getInstance();
        if (selectedDateTime.before(now)) {
            binding.textViewTimeError.setText("You cannot select a time in the past.");
            binding.textViewTimeError.setVisibility(View.VISIBLE);
            showConfirmButton(false);
            return;
        }

        // Validate time against activity constraints
        int hour = selectedDateTime.get(Calendar.HOUR_OF_DAY);
        String errorMessage = null;

        switch (currentActivity.getId()) {
            case ACTIVITY_ID_HIKE:
                if (hour < 8 || hour >= 14) {
                    errorMessage = "Guided hikes must start between 8:00 AM and 2:00 PM.";
                }
                break;
            case ACTIVITY_ID_WORKSHOP:
                if (hour < 10 || hour >= 16) {
                    errorMessage = "Workshops are only available from 10:00 AM to 4:00 PM.";
                }
                break;
            case ACTIVITY_ID_BIRDWATCHING:
                boolean isMorningSlot = (hour >= 6 && hour < 9);
                boolean isAfternoonSlot = (hour >= 16 && hour < 18);
                if (!isMorningSlot && !isAfternoonSlot) {
                    errorMessage = "Bird watching is only available 6-9 AM or 4-6 PM.";
                }
                break;
        }

        if (errorMessage != null) {
            binding.textViewTimeError.setText(errorMessage);
            binding.textViewTimeError.setVisibility(View.VISIBLE);
            showConfirmButton(false);
        } else {
            showConfirmButton(true);
        }
    }

    private void showConfirmButton(boolean show) {
        if (show) {
            if (binding.buttonConfirmReservation.getVisibility() != View.VISIBLE) {
                binding.buttonConfirmReservation.setVisibility(View.VISIBLE);
                Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
                binding.buttonConfirmReservation.startAnimation(slideUp);
            }
        } else {
            if (binding.buttonConfirmReservation.getVisibility() == View.VISIBLE) {
                Animation slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);
                slideDown.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {}

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        binding.buttonConfirmReservation.setVisibility(View.GONE);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {}
                });
                binding.buttonConfirmReservation.startAnimation(slideDown);
            }
        }
    }

    private void confirmReservation() {
        // Final validation before confirming
        if (!isTimeSelectionValid()) {
            return;
        }
        Calendar now = Calendar.getInstance();
        if (selectedDateTime.before(now)) {
            Toast.makeText(this, "Selected time is already in the past.", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = sharedPreferences.getInt("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Error: User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        String dateStr = dateFormat.format(selectedDateTime.getTime());
        String timeStr = timeFormat.format(selectedDateTime.getTime());

        if (!databaseHelper.isServiceSlotAvailable(currentActivity.getId(), dateStr, timeStr)) {
            Toast.makeText(this, "Sorry, this time slot is already booked.", Toast.LENGTH_LONG).show();
            return;
        }

        boolean isReserved = databaseHelper.addServiceReservation(userId, currentActivity.getId(), dateStr, timeStr);
        if (isReserved) {
            Toast.makeText(this, "Reservation confirmed successfully!", Toast.LENGTH_LONG).show();
            String notifTitle = "Reservation Confirmed!";
            String notifContent = currentActivity.getServiceName() + " on " + dateStr + " at " + timeStr + ".";
            NotificationHelper.showConfirmationNotification(this, notifTitle, notifContent);
            scheduleReminderNotification(selectedDateTime, currentActivity.getServiceName());

            new Handler(Looper.getMainLooper()).postDelayed(() -> finish(), 1000);
        } else {
            Toast.makeText(this, "Reservation failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void scheduleReminderNotification(Calendar reservationCalendar, String serviceName) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            Log.w("AlarmScheduler", "AlarmManager unavailable; cannot schedule reminder.");
            return;
        }

        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra(NotificationReceiver.EXTRA_NOTIFICATION_TITLE, "Reservation Reminder");
        intent.putExtra(NotificationReceiver.EXTRA_NOTIFICATION_CONTENT, "Your " + serviceName + " appointment is in 2 hours.");
        

        int pendingIntentId = (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                pendingIntentId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar reminderTime = (Calendar) reservationCalendar.clone();
        reminderTime.add(Calendar.HOUR_OF_DAY, -2);

        if (reminderTime.getTimeInMillis() > System.currentTimeMillis()) {
            try {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime.getTimeInMillis(), pendingIntent);
                Log.d("AlarmScheduler", "Service reminder set for: " + reminderTime.getTime().toString());
            } catch (SecurityException e) {
                Log.e("AlarmScheduler", "Could not set exact alarm due to security exception.", e);
            }
        }
    }

    private boolean isTimeSelectionValid() {
        int hour = selectedDateTime.get(Calendar.HOUR_OF_DAY);
        switch (currentActivity.getId()) {
            case ACTIVITY_ID_HIKE:
                if (hour < 8 || hour >= 14) {
                    Toast.makeText(this, "Guided hikes must start between 8:00 AM and 2:00 PM.", Toast.LENGTH_SHORT).show();
                    return false;
                }
                break;
            case ACTIVITY_ID_WORKSHOP:
                if (hour < 10 || hour >= 16) {
                    Toast.makeText(this, "Workshops are only available from 10:00 AM to 4:00 PM.", Toast.LENGTH_SHORT).show();
                    return false;
                }
                break;
            case ACTIVITY_ID_BIRDWATCHING:
                boolean isMorningSlot = (hour >= 6 && hour < 9);
                boolean isAfternoonSlot = (hour >= 16 && hour < 18);
                if (!isMorningSlot && !isAfternoonSlot) {
                    Toast.makeText(this, "Bird watching is only available 6-9 AM or 4-6 PM.", Toast.LENGTH_SHORT).show();
                    return false;
                }
                break;
        }
        return true;
    }
}
