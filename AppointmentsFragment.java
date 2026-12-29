package com.example.livestock;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.List;

public class AppointmentsFragment extends Fragment {

    RecyclerView recyclerView;
    DatabaseHelper dbHelper;
    AppointmentAdapter adapter;

    public AppointmentsFragment() {
        // Required empty constructor
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_appointments2, container, false);

        recyclerView = view.findViewById(R.id.appointmentsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        dbHelper = new DatabaseHelper(requireContext());

        // Fetch all appointments from database
        List<AppointmentModel> appointmentList = dbHelper.getAllAppointments();

        if (appointmentList == null) {
            appointmentList = new java.util.ArrayList<>();
        }

        // Set adapter
        adapter = new AppointmentAdapter(appointmentList);
        recyclerView.setAdapter(adapter);

        return view;
    }
}