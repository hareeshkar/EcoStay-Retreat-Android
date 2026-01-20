package com.example.ecostayretreat.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecostayretreat.adapter.RoomAdapter;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.databinding.FragmentRoomsBinding;
import com.example.ecostayretreat.model.Room;

import java.util.List;

public class RoomsFragment extends Fragment {

    private FragmentRoomsBinding binding;
    private RoomAdapter roomAdapter;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRoomsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        databaseHelper = new DatabaseHelper(getContext());
        setupRecyclerView();
    }

    private void setupRecyclerView() {
        List<Room> roomList = databaseHelper.getAllRooms();
        roomAdapter = new RoomAdapter(getContext(), roomList);
        binding.roomsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.roomsRecyclerView.setAdapter(roomAdapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
