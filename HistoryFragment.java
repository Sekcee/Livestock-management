package com.example.livestock;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView txtEmpty;

    private AdminReportAdapter adapter;
    private ArrayList<Vet_Report_Model> reportList;

    public HistoryFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_history_vet, container, false);

        recyclerView = view.findViewById(R.id.recycler_reports); // make sure ID matches XML
        txtEmpty = view.findViewById(R.id.txtEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        reportList = new ArrayList<>();
        adapter = new AdminReportAdapter(getContext(), reportList);
        recyclerView.setAdapter(adapter);

        loadDoneReports();

        return view;
    }

    // ================= LOAD DONE REPORTS =================
    private void loadDoneReports() {

        if (getContext() == null) return;

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = null;

        try {

            cursor = db.rawQuery(
                    "SELECT * FROM " + DatabaseHelper.TABLE_REPORTS +
                            " WHERE " + DatabaseHelper.REPORT_STATUS + "=?",
                    new String[]{"Completed"}
            );

            reportList.clear();

            if (cursor != null && cursor.moveToFirst()) {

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

                    // ================= LOCATION ADDED =================
                    String location = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_GPS)
                    );

                    ArrayList<String> photos = dbHelper.getPhotosByReportId(reportId);

                    if (photos == null) photos = new ArrayList<>();

                    reportList.add(new Vet_Report_Model(
                            reportId,
                            animal,
                            symptoms,
                            number,
                            date,
                            status,
                            location,
                            photos
                    ));

                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }

        adapter.notifyDataSetChanged();
        updateUI();
    }

    // ================= UI =================
    private void updateUI() {

        if (reportList.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}