package com.example.ecostayretreat.fragment;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecostayretreat.R;
import com.example.ecostayretreat.activity.ActivityBookingActivity;
import com.example.ecostayretreat.adapter.ActivityAdapter;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.FragmentActivitiesBinding;
import com.example.ecostayretreat.model.Activity;

import java.util.Collections;
import java.util.List;

public class ActivitiesFragment extends Fragment {

    private FragmentActivitiesBinding binding;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Correct binding class for fragment_activities.xml
        binding = FragmentActivitiesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        databaseHelper = new DatabaseHelper(getContext());
        setupDynamicContent();
    }

    private void setupDynamicContent() {
        List<Activity> allActivities = databaseHelper.getAllServices();

        if (allActivities != null && !allActivities.isEmpty()) {
            // There are activities, show the content views
            binding.featuredCard.setVisibility(View.VISIBLE);
            binding.allActivitiesTitle.setVisibility(View.VISIBLE);
            binding.servicesRecyclerView.setVisibility(View.VISIBLE);
            binding.textViewNoServicesList.setVisibility(View.GONE);

            // --- CORE LOGIC: Randomize the list to pick a featured activity ---
            Collections.shuffle(allActivities);
            Activity featuredActivity = allActivities.get(0);

            // --- Populate the Featured Card ---
            binding.featuredTitle.setText(featuredActivity.getServiceName());
            Resources resources = getContext().getResources();
            int resourceId = resources.getIdentifier(featuredActivity.getImageUrl(), "drawable", getContext().getPackageName());
            if (resourceId != 0) {
                binding.featuredImage.setImageResource(resourceId);
            } else {
                binding.featuredImage.setImageResource(R.drawable.activity_hike); // Fallback
            }

            // --- Make the Featured Card Clickable ---
            binding.featuredCard.setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), ActivityBookingActivity.class);
                intent.putExtra(ActivityBookingActivity.EXTRA_SERVICE_ID, featuredActivity.getId());
                getContext().startActivity(intent);
            });

            // --- Populate the RecyclerView with the rest of the activities ---
            List<Activity> remainingActivities = allActivities.subList(1, allActivities.size());
            ActivityAdapter activityAdapter = new ActivityAdapter(getContext(), remainingActivities);
            binding.servicesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.servicesRecyclerView.setAdapter(activityAdapter);

        } else {
            // No activities found, show the empty state
            binding.featuredCard.setVisibility(View.GONE);
            binding.allActivitiesTitle.setVisibility(View.GONE);
            binding.servicesRecyclerView.setVisibility(View.GONE);
            binding.textViewNoServicesList.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}