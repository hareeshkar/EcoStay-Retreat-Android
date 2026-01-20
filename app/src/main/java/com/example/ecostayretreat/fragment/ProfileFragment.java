package com.example.ecostayretreat.fragment;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.ecostayretreat.R;
import com.example.ecostayretreat.activity.LoginActivity;
import com.example.ecostayretreat.adapter.BookingAdapter;
import com.example.ecostayretreat.adapter.ActivityReservationAdapter;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.FragmentProfileBinding;
import com.example.ecostayretreat.model.Booking;
import com.example.ecostayretreat.model.ActivityReservation;
import com.example.ecostayretreat.model.User;

import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private DatabaseHelper databaseHelper;
    private int currentUserId = -1;
    private User currentUser;
    private Uri selectedImageUri;
    // Snapshots of original DB values to detect changes
    private String originalName = "";
    private String originalPhone = "";
    private String originalNationality = "";
    private String originalAddress = "";

    // Image picker launcher
    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        // Take persistent permission to access the image
                        try {
                            requireContext().getContentResolver().takePersistableUriPermission(
                                    selectedImageUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (SecurityException e) {
                            // Some URIs don't support persistent permissions, that's okay
                        }

                        // Save to database
                        boolean updated = databaseHelper.updateUserProfile(
                                currentUserId, null, null, null, null, selectedImageUri.toString());

                        if (updated) {
                            // Display the image
                            loadProfilePicture(selectedImageUri.toString());
                                // update original profile picture in currentUser if loaded
                                if (currentUser != null) {
                                    currentUser.setProfilePictureUri(selectedImageUri.toString());
                                }
                            Toast.makeText(getContext(), "Profile picture updated", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getContext(), "Failed to update profile picture", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        databaseHelper = new DatabaseHelper(getContext());

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("user_id", -1);

        if (currentUserId != -1) {
            loadAllProfileData();
            setupEditFunctionality();
            attachTextWatchers();
            setupLogoutButton();
            setupProfilePictureButton();
        }
    }

    private void loadAllProfileData() {
        // 1. Load User Details
        currentUser = databaseHelper.getUserById(currentUserId);
        if (currentUser != null) {
            // Header
            binding.textViewUserFullName.setText(currentUser.getFullName());
            binding.textViewUserEmail.setText(currentUser.getEmail());

            // Profile Picture
            String profilePicUri = currentUser.getProfilePictureUri();
            if (profilePicUri != null && !profilePicUri.isEmpty()) {
                loadProfilePicture(profilePicUri);
            }

            // Personal Info Card
            binding.textViewName.setText(currentUser.getFullName());
            binding.editTextUserFullName.setText(currentUser.getFullName());

            String phone = currentUser.getPhoneNumber();
            binding.textViewPhone.setText(phone != null && !phone.isEmpty() ? phone : "Not provided");
            binding.editTextPhone.setText(phone != null ? phone : "");

            String birthdate = currentUser.getBirthdate();
            if (birthdate != null && !birthdate.isEmpty()) {
                binding.textViewBirthdate.setText(formatDateForDisplay(birthdate));
            } else {
                binding.textViewBirthdate.setText("Not provided");
            }

            String nationality = currentUser.getNationality();
            binding.textViewNationality.setText(nationality != null && !nationality.isEmpty() ? nationality : "Not provided");
            binding.editTextNationality.setText(nationality != null ? nationality : "");

            String address = currentUser.getAddress();
            binding.textViewAddress.setText(address != null && !address.isEmpty() ? address : "Not provided");
            binding.editTextAddress.setText(address != null ? address : "");
            // take snapshots for change detection
            originalName = currentUser.getFullName() != null ? currentUser.getFullName() : "";
            originalPhone = currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "";
            originalNationality = currentUser.getNationality() != null ? currentUser.getNationality() : "";
            originalAddress = currentUser.getAddress() != null ? currentUser.getAddress() : "";
        }

        // 2. Load Bookings
        List<Booking> bookingList = databaseHelper.getBookingsByUserId(currentUserId);
        if (bookingList == null || bookingList.isEmpty()) {
            binding.bookingsRecyclerView.setVisibility(View.GONE);
            binding.textViewNoBookings.setVisibility(View.VISIBLE);
        } else {
            binding.bookingsRecyclerView.setVisibility(View.VISIBLE);
            binding.textViewNoBookings.setVisibility(View.GONE);
            BookingAdapter bookingAdapter = new BookingAdapter(getContext(), bookingList);
            binding.bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.bookingsRecyclerView.setAdapter(bookingAdapter);
        }

        // 3. Load Service Reservations
        List<ActivityReservation> serviceList = databaseHelper.getServiceReservationsByUserId(currentUserId);
        if (serviceList == null || serviceList.isEmpty()) {
            binding.serviceReservationsRecyclerView.setVisibility(View.GONE);
            binding.textViewNoServices.setVisibility(View.VISIBLE);
        } else {
            binding.serviceReservationsRecyclerView.setVisibility(View.VISIBLE);
            binding.textViewNoServices.setVisibility(View.GONE);
            ActivityReservationAdapter serviceAdapter = new ActivityReservationAdapter(getContext(), serviceList);
            binding.serviceReservationsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.serviceReservationsRecyclerView.setAdapter(serviceAdapter);
        }
    }

    private void loadProfilePicture(String uriString) {
        try {
            Uri uri = Uri.parse(uriString);
            // clear any XML tint/color-filter applied to the ImageView so the loaded image shows true colors
            binding.imageViewProfilePicture.clearColorFilter();
            // also clear any tint lists that may have been set via XML (app:tint / android:tint)
            binding.imageViewProfilePicture.setImageTintList(null);
            // clear background tint (in case the circular background was tinted)
            binding.imageViewProfilePicture.setBackgroundTintList(null);
            // ensure full opacity
            binding.imageViewProfilePicture.setImageAlpha(255);
            Glide.with(this)
                    .load(uri)
                    .placeholder(R.drawable.ic_person_placeholder)
                    .error(R.drawable.ic_person_placeholder)
                    .circleCrop()
                    .into(binding.imageViewProfilePicture);
        } catch (Exception e) {
            // Fallback to placeholder
            binding.imageViewProfilePicture.setImageResource(R.drawable.ic_person_placeholder);
        }
    }

    private void attachTextWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                checkForUnsavedChanges();
            }
        };

        binding.editTextUserFullName.addTextChangedListener(watcher);
        binding.editTextPhone.addTextChangedListener(watcher);
        binding.editTextNationality.addTextChangedListener(watcher);
        binding.editTextAddress.addTextChangedListener(watcher);
    }

    private void checkForUnsavedChanges() {
        String name = binding.editTextUserFullName.getText().toString().trim();
        String phone = binding.editTextPhone.getText().toString().trim();
        String nationality = binding.editTextNationality.getText().toString().trim();
        String address = binding.editTextAddress.getText().toString().trim();

        boolean changed = !name.equals(originalName == null ? "" : originalName)
                || !phone.equals(originalPhone == null ? "" : originalPhone)
                || !nationality.equals(originalNationality == null ? "" : originalNationality)
                || !address.equals(originalAddress == null ? "" : originalAddress);

        binding.buttonSave.setEnabled(changed);
        binding.buttonSave.setAlpha(changed ? 1f : 0.5f);
    }

    private String formatDateForDisplay(String dbDate) {
        try {
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            Date date = dbFormat.parse(dbDate);
            return displayFormat.format(date);
        } catch (ParseException e) {
            return dbDate;
        }
    }

    private void setupEditFunctionality() {
        binding.buttonEdit.setOnClickListener(v -> toggleEditState(true));
        binding.buttonCancel.setOnClickListener(v -> toggleEditState(false));

        binding.buttonSave.setOnClickListener(v -> {
            String newName = binding.editTextUserFullName.getText().toString().trim();
            String newPhone = binding.editTextPhone.getText().toString().trim();
            String newNationality = binding.editTextNationality.getText().toString().trim();
            String newAddress = binding.editTextAddress.getText().toString().trim();

            if (newName.isEmpty()) {
                binding.editTextUserFullName.setError("Name cannot be empty");
                return;
            }

            boolean isUpdated = databaseHelper.updateUserProfile(
                    currentUserId, newName, newPhone, newNationality, newAddress, null);

            if (isUpdated) {
                // Update UI
                binding.textViewUserFullName.setText(newName);
                binding.textViewName.setText(newName);
                binding.textViewPhone.setText(newPhone.isEmpty() ? "Not provided" : newPhone);
                binding.textViewNationality.setText(newNationality.isEmpty() ? "Not provided" : newNationality);
                binding.textViewAddress.setText(newAddress.isEmpty() ? "Not provided" : newAddress);

                // update local user and snapshots
                if (currentUser != null) {
                    currentUser.setFullName(newName);
                    currentUser.setPhoneNumber(newPhone);
                    currentUser.setNationality(newNationality);
                    currentUser.setAddress(newAddress);
                }
                originalName = newName;
                originalPhone = newPhone;
                originalNationality = newNationality;
                originalAddress = newAddress;

                toggleEditState(false);
                // disable save button because changes are persisted
                binding.buttonSave.setEnabled(false);
                binding.buttonSave.setAlpha(0.5f);

                Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleEditState(boolean isEditing) {
        int displayVisibility = isEditing ? View.GONE : View.VISIBLE;
        int editVisibility = isEditing ? View.VISIBLE : View.GONE;

        // Name
        binding.textViewName.setVisibility(displayVisibility);
        binding.editTextUserFullName.setVisibility(editVisibility);
        binding.editUnderlineName.setVisibility(editVisibility);

        // Phone
        binding.textViewPhone.setVisibility(displayVisibility);
        binding.editTextPhone.setVisibility(editVisibility);
        binding.editUnderlinePhone.setVisibility(editVisibility);

        // Nationality
        binding.textViewNationality.setVisibility(displayVisibility);
        binding.editTextNationality.setVisibility(editVisibility);
        binding.editUnderlineNationality.setVisibility(editVisibility);

        // Address
        binding.textViewAddress.setVisibility(displayVisibility);
        binding.editTextAddress.setVisibility(editVisibility);
        binding.editUnderlineAddress.setVisibility(editVisibility);

        // Buttons
        binding.buttonEdit.setVisibility(displayVisibility);
        binding.buttonCancel.setVisibility(editVisibility);
        binding.buttonSave.setVisibility(editVisibility);

        if (isEditing) {
            binding.editTextUserFullName.requestFocus();
            // ensure save button state reflects whether there are unsaved changes
            checkForUnsavedChanges();
        } else {
            // Restore values on cancel
            if (currentUser != null) {
                binding.editTextUserFullName.setText(currentUser.getFullName());
                binding.editTextPhone.setText(currentUser.getPhoneNumber());
                binding.editTextNationality.setText(currentUser.getNationality());
                binding.editTextAddress.setText(currentUser.getAddress());
            }
            // after restoring, there are no unsaved changes
            checkForUnsavedChanges();
        }
    }

    private void setupLogoutButton() {
        binding.buttonLogout.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE);
            sharedPreferences.edit().clear().apply();

            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    private void setupProfilePictureButton() {
        binding.buttonChangePhoto.setOnClickListener(v -> {
            // Open image picker
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}