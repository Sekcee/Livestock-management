package com.example.livestock;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Appointments extends Fragment {

    RecyclerView recyclerView;
    DatabaseHelper dbHelper;
    AppointmentAdapter adapter;

    public Appointments() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_appointments, container, false);

        recyclerView = view.findViewById(R.id.appointmentsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        dbHelper = new DatabaseHelper(requireContext());

        // ================= GET USER ID FROM BUNDLE =================
        String userId = null;

        if (getArguments() != null) {
            userId = getArguments().getString("userId");
        }

        // ================= DEBUG (optional) =================
        android.util.Log.d("APPOINTMENTS_DEBUG", "User ID = " + userId);

        // ================= FETCH DATA =================
        List<AppointmentModel> appointmentList;

        if (userId != null && !userId.isEmpty()) {

            appointmentList = dbHelper.getAppointmentsByUserId(userId);

        } else {

            appointmentList = new ArrayList<>();
        }

        // ================= SET ADAPTER =================
        adapter = new AppointmentAdapter(appointmentList);
        recyclerView.setAdapter(adapter);

        return view;
    }
}