package com.example.livestock;

import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;

public class history extends Fragment {

    private RecyclerView recyclerView;
    private TextView txtNoHistory;

    private ReportAdapter adapter;
    private ArrayList<ReportModel> reportList;

    private String userId = "";

    public history() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            userId = getArguments().getString("userId", "");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_history, container, false);

        recyclerView = view.findViewById(R.id.recyclerHistory);
        txtNoHistory = view.findViewById(R.id.txtNoHistory);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadReports();

        return view;
    }

    // ================= LOAD DATA =================
    private void loadReports() {

        reportList = new ArrayList<>();

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());

        // ✅ FIX: use helper method instead of raw DB logic
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_REPORTS +
                        " WHERE " + DatabaseHelper.REPORT_USER_ID + "=? " +
                        "ORDER BY " + DatabaseHelper.REPORT_ID + " DESC",
                new String[]{userId}
        );

        if (cursor.moveToFirst()) {
            do {

                int reportId = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_ID)
                );

                String animal = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_ANIMAL_TYPE)
                );

                String symptoms = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_SYMPTOMS)
                );

                String number = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_NUMBER_AFFECTED)
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_DATE_OBSERVED)
                );

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_STATUS)
                );

                ArrayList<String> photos = dbHelper.getPhotosByReportId(reportId);

                reportList.add(new ReportModel(
                        animal,
                        symptoms,
                        number,
                        date,
                        status,
                        photos
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        // ================= SET UI =================
        if (reportList.isEmpty()) {

            txtNoHistory.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);

        } else {

            txtNoHistory.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            adapter = new ReportAdapter(getContext(), reportList);
            recyclerView.setAdapter(adapter);
        }
    }
}