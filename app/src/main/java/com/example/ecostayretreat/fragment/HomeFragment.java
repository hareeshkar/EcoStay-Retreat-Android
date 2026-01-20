package com.example.ecostayretreat.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecostayretreat.R;
import com.example.ecostayretreat.activity.GreenInitiativesActivity;
import com.example.ecostayretreat.adapter.NatureReserveAdapter;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.FragmentHomeBinding;
import com.example.ecostayretreat.model.NatureReserve;
import com.example.ecostayretreat.model.User;
import com.example.ecostayretreat.util.NotificationHelper;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);
        databaseHelper = new DatabaseHelper(getContext());

        setupClickListeners();
        setupNatureReserveSection();
        
        // ACTIVATE Cinematic Scroll
        setupScrollBehavior();
    }

    @Override
    public void onResume() {
        super.onResume();
        // --- THE KEY FIX ---
        // This method is called EVERY time the fragment becomes visible.
        // By putting the data loading here, we guarantee fresh data from the database.
        loadDashboard();
    }

    /**
     * This method now contains ALL the logic for loading data from the database
     * and setting it to the UI elements.
     */
    private void loadDashboard() {
        if (getActivity() == null || getContext() == null) return;

        SharedPreferences sharedPreferences =
                getActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("user_id", -1);

        if (userId != -1) {
            User currentUser = databaseHelper.getUserById(userId);
            if (currentUser != null) {
                String fullName = currentUser.getFullName();
                if (fullName != null && !fullName.trim().isEmpty()) {
                    // Update typography for the editorial layout
                    // We split the name to handle the layout "Welcome \n [Name]" logic if desired
                    binding.textViewWelcomeMessage.setText("HELLO,\n" + fullName.toUpperCase());
                } else {
                    binding.textViewWelcomeMessage.setText("HELLO,\nTRAVELER");
                }
            } else {
                binding.textViewWelcomeMessage.setText("HELLO,\nTRAVELER");
            }
        } else {
            // Handle case where no user is logged in
            binding.textViewWelcomeMessage.setText("HELLO,\nTRAVELER");
        }
    }

    // ADD THIS to handle kinetic scroll effects (manual parallax on text)
    private void setupScrollBehavior() {
        if (binding.appBarLayout != null) {
            binding.appBarLayout.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
                float range = (float) appBarLayout.getTotalScrollRange();
                float offset = (float) Math.abs(verticalOffset);
                float percentage = offset / range;

                // FADE OUT Typographic Elements on scroll to keep toolbar clean
                binding.textViewWelcomeMessage.setAlpha(1.0f - (percentage * 1.5f));
                binding.tvLabel.setAlpha(1.0f - (percentage * 2.0f));
                binding.welcomeSubtitle.setAlpha(1.0f - (percentage * 1.5f));
            });
        }
    }

    private void setupClickListeners() {
        binding.cardBookRoom.setOnClickListener(v -> navigateToTab(R.id.nav_rooms));
        binding.cardExploreServices.setOnClickListener(v -> navigateToTab(R.id.nav_services));

        binding.cardGreenInitiatives.setOnClickListener(v -> startGreenInitiatives());
        binding.btnReadManifesto.setOnClickListener(v -> startGreenInitiatives());

        binding.cardSpecialOffer.setOnClickListener(v -> {
            if (getContext() != null) {
                String title = "Special Offer Claimed!";
                String content = "Your 20% discount for the Bird-Watching Tour has been applied. " +
                        "Book now from the Activities tab!";
                NotificationHelper.showConfirmationNotification(getContext(), title, content);
                Toast.makeText(getContext(), "Offer claimed! Check your notifications.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void startGreenInitiatives() {
        if (getActivity() != null) {
            Intent intent = new Intent(getActivity(), GreenInitiativesActivity.class);
            startActivity(intent);
        }
    }

    private void setupNatureReserveSection() {
        if (getContext() == null) return;
        List<NatureReserve> natureReserves = databaseHelper.getAllAttractions();

        if (natureReserves != null && !natureReserves.isEmpty()) {
            NatureReserveAdapter adapter = new NatureReserveAdapter(getContext(), natureReserves);
            LinearLayoutManager layoutManager = new LinearLayoutManager(
                    getContext(),
                    LinearLayoutManager.HORIZONTAL,
                    false
            );
            binding.attractionsRecyclerView.setLayoutManager(layoutManager);
            binding.attractionsRecyclerView.setAdapter(adapter);
        }
    }

    private void navigateToTab(int tabId) {
        if (getActivity() != null) {
            BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(tabId);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}