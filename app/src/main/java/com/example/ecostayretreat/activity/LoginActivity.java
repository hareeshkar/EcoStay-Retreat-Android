package com.example.ecostayretreat.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import com.example.ecostayretreat.R;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.ActivityLoginBinding;
import com.example.ecostayretreat.model.User;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        databaseHelper = new DatabaseHelper(this);

        // Entrance Animation
        binding.textWelcome.setTranslationY(100f);
        binding.textWelcome.setAlpha(0f);
        binding.textWelcome.animate().translationY(0f).alpha(1f).setDuration(800).setStartDelay(100).setInterpolator(new DecelerateInterpolator()).start();

        binding.inputContainer.setTranslationY(150f);
        binding.inputContainer.setAlpha(0f);
        binding.inputContainer.animate().translationY(0f).alpha(1f).setDuration(800).setStartDelay(300).setInterpolator(new DecelerateInterpolator()).start();

        binding.buttonLogin.setOnClickListener(v -> loginUser());

        binding.textRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Load Persistent Identity
        loadSavedIdentity();
    }

    private void loadSavedIdentity() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        
        // BETTER REMEMBER ME: If a user is already logged in (user_id exists) and remember_me was checked, skip login
        boolean remember = prefs.getBoolean("remember_me", false);
        int userId = prefs.getInt("user_id", -1);
        
        if (remember && userId != -1) {
             // Use saved email to pre-fill just in case they logout later, but auto-login now
             String savedEmail = prefs.getString("saved_email", "");
             binding.inputEmail.getEditText().setText(savedEmail);
             binding.switchRemember.setChecked(true);
             
             // Auto-Login Navigation
             Intent intent = new Intent(LoginActivity.this, MainActivity.class);
             startActivity(intent);
             finish(); // Kill login activity so back button doesn't return here
        }
    }

    private void loginUser() {
        if (!validateInput()) {
            return;
        }

        // Use custom view getters
        String email = binding.inputEmail.getEditText().getText().toString().trim();
        String password = binding.inputPassword.getEditText().getText().toString().trim();

        User user = databaseHelper.checkUserCredentials(email, password);

        if (user != null) {
            SharedPreferences sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt("user_id", user.getId());
            
            // Handle Identity Preservation
            if (binding.switchRemember.isChecked()) {
                editor.putBoolean("remember_me", true);
                editor.putString("saved_email", email);
            } else {
                editor.putBoolean("remember_me", false);
                editor.remove("saved_email");
            }
            
            editor.apply();

            Toast.makeText(this, "Your presence is recognized.", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } else {
            Toast.makeText(this, getString(R.string.error_login_failed), Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInput() {
        // Reset errors (Visual feedback for errors can be added to CinematicInput later, for now using Toasts/built-in EditText error for simplicity)
        // If we want error on the specific field, we can access getEditText()
        binding.inputEmail.getEditText().setError(null);
        binding.inputPassword.getEditText().setError(null);

        String email = binding.inputEmail.getEditText().getText().toString().trim();
        String password = binding.inputPassword.getEditText().getText().toString().trim();

        if (email.isEmpty()) {
            binding.inputEmail.getEditText().setError(getString(R.string.error_email_required));
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.inputEmail.getEditText().setError(getString(R.string.error_invalid_email));
            return false;
        }

        if (password.isEmpty()) {
            binding.inputPassword.getEditText().setError(getString(R.string.error_password_required));
            return false;
        }

        return true;
    }
}
