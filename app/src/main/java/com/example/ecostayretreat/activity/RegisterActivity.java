package com.example.ecostayretreat.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import com.example.ecostayretreat.R;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.ActivityRegisterBinding;
import com.example.ecostayretreat.model.User;
import com.example.ecostayretreat.util.PasswordHasher;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private DatabaseHelper databaseHelper;
    private Calendar selectedBirthdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        databaseHelper = new DatabaseHelper(this);
        selectedBirthdate = Calendar.getInstance();

        // Entrance Animation
        binding.textHeader.setTranslationX(100f);
        binding.textHeader.setAlpha(0f);
        binding.textHeader.animate().translationX(0f).alpha(1f).setDuration(800).setStartDelay(100).setInterpolator(new DecelerateInterpolator()).start();

        binding.inputContainer.setTranslationY(150f);
        binding.inputContainer.setAlpha(0f);
        binding.inputContainer.animate().translationY(0f).alpha(1f).setDuration(800).setStartDelay(300).setInterpolator(new DecelerateInterpolator()).start();

        // Setup birthdate picker
        binding.inputBirthdate.setOnClickListener(v -> showDatePicker());

        binding.buttonRegister.setOnClickListener(v -> registerUser());

        binding.textLoginLink.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void showDatePicker() {
        int year = selectedBirthdate.get(Calendar.YEAR) - 25; // Default to 25 years ago
        int month = selectedBirthdate.get(Calendar.MONTH);
        int day = selectedBirthdate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                R.style.DialogTheme,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    selectedBirthdate.set(selectedYear, selectedMonth, selectedDay);
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                    binding.inputBirthdate.setText(dateFormat.format(selectedBirthdate.getTime()));
                },
                year, month, day
        );

        // Set max date to 18 years ago (minimum age requirement)
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.YEAR, -18);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());

        // Set min date to 100 years ago
        Calendar minDate = Calendar.getInstance();
        minDate.add(Calendar.YEAR, -100);
        datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());

        datePickerDialog.show();
    }

    private void registerUser() {
        if (!validateInput()) {
            return;
        }

        String fullName = binding.inputFullName.getText().trim();
        String email = binding.inputEmail.getText().trim();
        String phone = binding.inputPhone.getText().trim();
        String password = binding.inputPassword.getText().trim();

        // Format birthdate for database storage
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String birthdate = dbFormat.format(selectedBirthdate.getTime());

        String hashedPassword = PasswordHasher.hashPassword(password);
        if (hashedPassword == null) {
            Toast.makeText(this, "Could not secure password. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (databaseHelper.doesUserExist(email)) {
            Toast.makeText(this, "An account with this email already exists.", Toast.LENGTH_SHORT).show();
        } else {
            User newUser = new User(fullName, email, hashedPassword, phone, birthdate);
            boolean isAdded = databaseHelper.addUser(newUser);

            if (isAdded) {
                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            } else {
                Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean validateInput() {
        binding.inputFullName.getEditText().setError(null);
        binding.inputEmail.getEditText().setError(null);
        binding.inputPhone.getEditText().setError(null);
        binding.inputBirthdate.getEditText().setError(null);
        binding.inputPassword.getEditText().setError(null);

        String fullName = binding.inputFullName.getText().trim();
        String email = binding.inputEmail.getText().trim();
        String phone = binding.inputPhone.getText().trim();
        String birthdate = binding.inputBirthdate.getText().trim();
        String password = binding.inputPassword.getText().trim();

        if (fullName.isEmpty()) {
            binding.inputFullName.getEditText().setError("Full name is required");
            return false;
        }

        if (email.isEmpty()) {
            binding.inputEmail.getEditText().setError("Email is required");
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.inputEmail.getEditText().setError("Please enter a valid email address");
            return false;
        }

        if (phone.isEmpty()) {
            binding.inputPhone.getEditText().setError("Phone number is required");
            return false;
        }

        if (phone.length() < 10) {
            binding.inputPhone.getEditText().setError("Please enter a valid phone number");
            return false;
        }

        if (birthdate.isEmpty()) {
            binding.inputBirthdate.getEditText().setError("Date of birth is required");
            return false;
        }

        if (password.isEmpty()) {
            binding.inputPassword.getEditText().setError(getString(R.string.error_password_required));
            return false;
        }

        if (password.length() < 6) {
            binding.inputPassword.getEditText().setError(getString(R.string.error_password_length));
            return false;
        }

        return true;
    }
}
