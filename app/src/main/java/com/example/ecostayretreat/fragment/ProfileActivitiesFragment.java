package com.example.ecostayretreat.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.ecostayretreat.R;
import com.example.ecostayretreat.adapter.ActivityReservationAdapter;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.FragmentProfileListBinding;
import com.example.ecostayretreat.model.ActivityReservation;
import java.util.List;

public class ProfileActivitiesFragment extends Fragment {

    private FragmentProfileListBinding binding;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        databaseHelper = new DatabaseHelper(getContext());
        loadActivityReservations();
    }

    private void loadActivityReservations() {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("user_id", -1);
        if (userId == -1) return;

        List<ActivityReservation> serviceList = databaseHelper.getServiceReservationsByUserId(userId);

        if (serviceList.isEmpty()) {
            binding.itemRecyclerView.setVisibility(View.GONE);
            binding.emptyStateView.setVisibility(View.VISIBLE);
            binding.emptyStateText.setText(R.string.no_services_message);
        } else {
            binding.itemRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyStateView.setVisibility(View.GONE);
            ActivityReservationAdapter serviceAdapter = new ActivityReservationAdapter(getContext(), serviceList);
            binding.itemRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.itemRecyclerView.setAdapter(serviceAdapter);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}