package com.example.livestock;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class InvestigationFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView txtEmpty;

    private DatabaseHelper dbHelper;
    private investigationAdapter adapter; // ✅ FIXED
    private ArrayList<Vet_Report_Model> list;

    public InvestigationFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_investigation, container, false);

        recyclerView = view.findViewById(R.id.recyclerInvestigation);
        txtEmpty = view.findViewById(R.id.txtEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        dbHelper = new DatabaseHelper(getContext());

        loadInvestigationReports();

        return view;
    }

    // ================= LOAD IN-PROGRESS REPORTS =================
    private void loadInvestigationReports() {

        if (getContext() == null) return;

        list = dbHelper.getReportsByStatus("IN_PROGRESS");

        if (list == null) {
            list = new ArrayList<>();
        }

        // ✅ USE CORRECT ADAPTER
        adapter = new investigationAdapter(getContext(), list);
        recyclerView.setAdapter(adapter);

        // ================= EMPTY STATE =================
        if (list.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadInvestigationReports(); // refresh data
    }
}