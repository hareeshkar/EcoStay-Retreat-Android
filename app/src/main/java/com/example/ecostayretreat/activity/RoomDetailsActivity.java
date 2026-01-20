package com.example.ecostayretreat.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;
import com.example.ecostayretreat.R;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.ActivityRoomDetailsBinding;
import com.example.ecostayretreat.model.Room;
import com.example.ecostayretreat.receiver.NotificationReceiver;
import com.example.ecostayretreat.util.NotificationHelper;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Locale;

public class RoomDetailsActivity extends AppCompatActivity {
    public static final String EXTRA_ROOM_ID = "extra_room_id";
    private ActivityRoomDetailsBinding binding;
    private DatabaseHelper databaseHelper;
    private Room currentRoom;
    private Calendar checkInDate;
    private Calendar checkOutDate;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoomDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        databaseHelper = new DatabaseHelper(this);
        NotificationHelper.createNotificationChannel(this);

        int roomId = getIntent().getIntExtra(EXTRA_ROOM_ID, -1);
        if (roomId == -1) {
            Toast.makeText(this, "Error: Room not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentRoom = databaseHelper.getRoomById(roomId);
        if (currentRoom != null) {
            // Set transition names for shared element transition BEFORE populating UI
            String imageTransitionName = getIntent().getStringExtra("TRANSITION_NAME_IMAGE");
            String titleTransitionName = getIntent().getStringExtra("TRANSITION_NAME_TITLE");
            if (imageTransitionName != null) {
                binding.imageViewRoomDetail.setTransitionName(imageTransitionName);
            }
            if (titleTransitionName != null) {
                binding.textViewRoomTypeDetail.setTransitionName(titleTransitionName);
            }
            populateUi();
        } else {
            Toast.makeText(this, "Error: Room data could not be loaded.", Toast.LENGTH_SHORT).show();
            finish();
        }

        setupClickListeners();
    }

    private void populateUi() {
        binding.textViewRoomTypeDetail.setText(currentRoom.getRoomType());
        binding.textViewRoomDescriptionDetail.setText(currentRoom.getDescription());
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("si", "LK"));
        String formattedPrice = format.format(currentRoom.getPricePerNight());
        binding.textViewRoomPriceDetail.setText(String.format("%s / night", formattedPrice));

        Resources resources = getResources();
        int resourceId = resources.getIdentifier(currentRoom.getImageUrl(), "drawable", getPackageName());
        if (resourceId != 0) {
            binding.imageViewRoomDetail.setImageResource(resourceId);
        } else {
            binding.imageViewRoomDetail.setImageResource(R.drawable.ic_hotel_black_24dp);
        }
    }

    private void setupClickListeners() {
        binding.textViewCheckIn.setOnClickListener(v -> showDatePickerDialog(true));
        binding.textViewCheckOut.setOnClickListener(v -> showDatePickerDialog(false));
        binding.buttonConfirmBooking.setOnClickListener(v -> confirmBooking());
    }

    private void showDatePickerDialog(boolean isCheckIn) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth, 0, 0, 0);

                    if (isCheckIn) {
                        checkInDate = selectedDate;
                        binding.textViewCheckIn.setText(dateFormat.format(selectedDate.getTime()));
                    } else {
                        checkOutDate = selectedDate;
                        binding.textViewCheckOut.setText(dateFormat.format(selectedDate.getTime()));
                    }

                    validateDatesAndUpdateUi();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Set min date to today for check-in
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

        // For check-out, set min date to check-in date if it's selected
        if (!isCheckIn && checkInDate != null) {
            datePickerDialog.getDatePicker().setMinDate(checkInDate.getTimeInMillis() + 86400000); // +1 day
        }

        datePickerDialog.show();
    }

    private void validateDatesAndUpdateUi() {
        // Reset all error messages
        binding.textViewCheckInError.setVisibility(View.GONE);
        binding.textViewCheckOutError.setVisibility(View.GONE);
        binding.layoutPriceDetails.setVisibility(View.GONE);

        if (checkInDate == null && checkOutDate == null) {
            // Both dates not selected
            showConfirmButton(false);
            return;
        }

        if (checkInDate == null) {
            // Only check-in missing
            binding.textViewCheckInError.setText("Please select a check-in date");
            binding.textViewCheckInError.setVisibility(View.VISIBLE);
            showConfirmButton(false);
            return;
        }

        if (checkOutDate == null) {
            // Only check-out missing
            binding.textViewCheckOutError.setText("Please select a check-out date");
            binding.textViewCheckOutError.setVisibility(View.VISIBLE);
            showConfirmButton(false);
            return;
        }

        // Both dates selected - check validation
        if (checkOutDate.before(checkInDate)) {
            binding.textViewCheckOutError.setText("Check-out must be after check-in");
            binding.textViewCheckOutError.setVisibility(View.VISIBLE);
            showConfirmButton(false);
            return;
        }

        if (checkOutDate.equals(checkInDate)) {
            binding.textViewCheckOutError.setText("Stay must be at least one night");
            binding.textViewCheckOutError.setVisibility(View.VISIBLE);
            showConfirmButton(false);
            return;
        }

        // Dates are valid - calculate price and show confirmation
        calculateAndShowPrice();
    }

    private void calculateAndShowPrice() {
        LocalDate start, end;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            start = checkInDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            end = checkOutDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            long numberOfNights = ChronoUnit.DAYS.between(start, end);

            if (numberOfNights > 0) {
                double totalPrice = currentRoom.getPricePerNight() * numberOfNights;
                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("si", "LK"));
                String pricePerNightStr = currencyFormat.format(currentRoom.getPricePerNight());
                String totalPriceStr = currencyFormat.format(totalPrice);

                binding.textViewPriceBreakdown.setText(String.format(Locale.getDefault(), "%s x %d Night(s)", pricePerNightStr, numberOfNights));
                binding.textViewTotalPrice.setText(totalPriceStr);
                binding.layoutPriceDetails.setVisibility(View.VISIBLE);

                // Update button text and show it
                binding.buttonConfirmBooking.setText(String.format("Confirm for %s", totalPriceStr));
                showConfirmButton(true);
            }
        }
    }

    private void showConfirmButton(boolean show) {
        if (show) {
            if (binding.buttonConfirmBooking.getVisibility() != View.VISIBLE) {
                binding.buttonConfirmBooking.setVisibility(View.VISIBLE);
                Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
                binding.buttonConfirmBooking.startAnimation(slideUp);
            }
        } else {
            if (binding.buttonConfirmBooking.getVisibility() == View.VISIBLE) {
                Animation slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);
                slideDown.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {}

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        binding.buttonConfirmBooking.setVisibility(View.GONE);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {}
                });
                binding.buttonConfirmBooking.startAnimation(slideDown);
            }
        }
    }

    private void confirmBooking() {
        SharedPreferences sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = sharedPreferences.getInt("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Error: User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        String checkInStr = dateFormat.format(checkInDate.getTime());
        String checkOutStr = dateFormat.format(checkOutDate.getTime());

        if (!databaseHelper.isRoomAvailable(currentRoom.getId(), checkInStr, checkOutStr)) {
            Toast.makeText(this, "Sorry, this room is already booked for the selected dates.", Toast.LENGTH_LONG).show();
            return;
        }

        boolean isBooked = databaseHelper.addBooking(userId, currentRoom.getId(), checkInStr, checkOutStr);
        if (isBooked) {
            Toast.makeText(this, "Booking confirmed successfully!", Toast.LENGTH_LONG).show();
            String notifTitle = "Booking Confirmed!";
            String notifContent = currentRoom.getRoomType() + " from " + checkInStr + " to " + checkOutStr + ".";
            NotificationHelper.showConfirmationNotification(this, notifTitle, notifContent);
            scheduleReminderNotification(checkInDate, currentRoom.getRoomType());

            new Handler(Looper.getMainLooper()).postDelayed(() -> finish(), 1000);
        } else {
            Toast.makeText(this, "Booking failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void scheduleReminderNotification(Calendar checkInCalendar, String roomType) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra(NotificationReceiver.EXTRA_NOTIFICATION_TITLE, "Booking Reminder");
        intent.putExtra(NotificationReceiver.EXTRA_NOTIFICATION_CONTENT, "Your stay in the " + roomType + " is tomorrow!");
        int pendingIntentId = (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                pendingIntentId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar reminderTime = (Calendar) checkInCalendar.clone();
        reminderTime.add(Calendar.DAY_OF_YEAR, -1);
        reminderTime.set(Calendar.HOUR_OF_DAY, 9);
        reminderTime.set(Calendar.MINUTE, 0);
        reminderTime.set(Calendar.SECOND, 0);

        if (reminderTime.getTimeInMillis() > System.currentTimeMillis()) {
            try {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime.getTimeInMillis(), pendingIntent);
                Log.d("AlarmScheduler", "Reminder set for: " + reminderTime.getTime().toString());
            } catch (SecurityException e) {
                Log.e("AlarmScheduler", "Could not set exact alarm due to security exception.", e);
            }
        }
    }
}
