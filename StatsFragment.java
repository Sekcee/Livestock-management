package com.example.livestock;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class StatsFragment extends Fragment {

    private TextView txtTotalUsers, txtTotalReports, txtActiveUsers, txtPendingReports;
    private DatabaseHelper dbHelper;

    public StatsFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_stats, container, false);

        // ===== INIT VIEWS =====
        txtTotalUsers = view.findViewById(R.id.txtTotalUsers);
        txtTotalReports = view.findViewById(R.id.txtTotalReports);
        txtActiveUsers = view.findViewById(R.id.txtActiveUsers);
        txtPendingReports = view.findViewById(R.id.txtPendingReports);

        dbHelper = new DatabaseHelper(getContext());

        loadStatistics();

        return view;
    }

    // ===== LOAD DATA FROM DATABASE =====
    private void loadStatistics() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // TOTAL USERS
        Cursor c1 = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_USERS, null);
        if (c1.moveToFirst()) {
            txtTotalUsers.setText(String.valueOf(c1.getInt(0)));
        }
        c1.close();

        // ACTIVE USERS
        Cursor c2 = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_USERS +
                        " WHERE " + DatabaseHelper.USER_STATUS + "='Active'", null);

        if (c2.moveToFirst()) {
            txtActiveUsers.setText(String.valueOf(c2.getInt(0)));
        }
        c2.close();

        // TOTAL REPORTS
        Cursor c3 = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_REPORTS, null);
        if (c3.moveToFirst()) {
            txtTotalReports.setText(String.valueOf(c3.getInt(0)));
        }
        c3.close();

        // PENDING REPORTS
        Cursor c4 = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_REPORTS +
                        " WHERE " + DatabaseHelper.REPORT_STATUS + "='pending'", null);

        if (c4.moveToFirst()) {
            txtPendingReports.setText(String.valueOf(c4.getInt(0)));
        }
        c4.close();
    }
}