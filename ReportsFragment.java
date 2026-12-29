package com.example.livestock;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

public class ReportsFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdminReportAdapter adapter;
    private ArrayList<Vet_Report_Model> reportList;
    private DatabaseHelper dbHelper;

    public ReportsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_reports, container, false);

        recyclerView = view.findViewById(R.id.recyclerReports);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        dbHelper = new DatabaseHelper(getContext());
        reportList = new ArrayList<>();

        adapter = new AdminReportAdapter(getContext(), reportList);
        recyclerView.setAdapter(adapter);

        loadReports();

        return view;
    }

    // ===== LOAD REPORTS =====
    private void loadReports() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(
                    "SELECT * FROM " + DatabaseHelper.TABLE_REPORTS +
                            " ORDER BY " + DatabaseHelper.REPORT_ID + " DESC",
                    null
            );

            reportList.clear();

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

                    String location = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_GPS)
                    );

                    String status = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_STATUS)
                    );

                    ArrayList<String> photos = dbHelper.getPhotosByReportId(reportId);

                    if (photos == null) {
                        photos = new ArrayList<>();
                    }

                    reportList.add(new Vet_Report_Model(
                            reportId,
                            animal,
                            symptoms,
                            number,
                            date,
                            location, // correct order
                            status,
                            photos
                    ));

                } while (cursor.moveToNext());
            }

            adapter.notifyDataSetChanged();

        } catch (Exception e) {
            Log.e("DB_ERROR", "Failed to load reports: " + e.getMessage());

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }
}