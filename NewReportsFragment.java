package com.example.livestock;

import android.app.Dialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class NewReportsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView txtEmpty;
    private FloatingActionButton fab;

    private newreportadapter adapter;
    private ArrayList<Vet_Report_Model> reportList;
    private DatabaseHelper dbHelper;

    public NewReportsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_new_reports, container, false);

        // Views
        recyclerView = view.findViewById(R.id.recycler_reports);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        fab = view.findViewById(R.id.fab_add_report);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        dbHelper = new DatabaseHelper(getContext());
        reportList = new ArrayList<>();

        adapter = new newreportadapter(getContext(), reportList);
        recyclerView.setAdapter(adapter);

        // Load data
        loadPendingReports();

        // FAB click (WhatsApp-style action)
        FloatingActionButton fab = view.findViewById(R.id.fab_add_report);

        fab.setOnClickListener(v -> {

            Dialog dialog = new Dialog(requireContext());
            dialog.setContentView(R.layout.dialog_message);

            EditText edtAdvice = dialog.findViewById(R.id.edtAdvice);
            Button btnSend = dialog.findViewById(R.id.btnSend);

            btnSend.setOnClickListener(v1 -> {

                String message = edtAdvice.getText().toString().trim();

                if (message.isEmpty()) {
                    edtAdvice.setError("Please enter alert message");
                    return;
                }

                DatabaseHelper dbHelper = new DatabaseHelper(getContext());

                String userId = "7";
                String title = "New Disease Alert";
                String date = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .format(new java.util.Date());

                dbHelper.insertNotification(
                        requireContext(),
                        userId,
                        title,
                        message,
                        date
                );

                Toast.makeText(getContext(),
                        "Alert sent successfully",
                        Toast.LENGTH_SHORT).show();

                dialog.dismiss();
            });

            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.show();
        });

        return view;
    }

    private void loadPendingReports() {

        if (getContext() == null) return;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {

            cursor = db.rawQuery(
                    "SELECT * FROM " + DatabaseHelper.TABLE_REPORTS +
                            " WHERE " + DatabaseHelper.REPORT_STATUS + "=?",
                    new String[]{"pending"}
            );

            reportList.clear();

            while (cursor.moveToNext()) {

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

                String location = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.REPORT_GPS)
                );

                ArrayList<String> photos = dbHelper.getPhotosByReportId(reportId);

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
            }

        } catch (Exception e) {
            Log.e("DB_ERROR", "Error: " + e.getMessage());

        } finally {
            if (cursor != null) cursor.close();
        }

        adapter.notifyDataSetChanged();
        updateUI();
    }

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