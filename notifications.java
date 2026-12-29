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

public class notifications extends Fragment {

    RecyclerView recyclerView;
    TextView txtNoNotifications;

    ArrayList<NotificationModel> list;
    NotificationAdapter adapter;

    private String userId = ""; // ✅ receive from activity

    public notifications() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ GET USER ID FROM farmer.java
        if (getArguments() != null) {
            userId = getArguments().getString("userId");
            if (userId == null) userId = "";
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        recyclerView = view.findViewById(R.id.recyclerNotifications);
        txtNoNotifications = view.findViewById(R.id.txtNoNotifications);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        list = new ArrayList<>();

        // ✅ LOAD FROM DATABASE
        loadNotifications();

        // ✅ HANDLE EMPTY STATE
        if (list.isEmpty()) {
            txtNoNotifications.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            txtNoNotifications.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            adapter = new NotificationAdapter(getContext(), list);
            recyclerView.setAdapter(adapter);
        }

        return view;
    }

    // ================= LOAD NOTIFICATIONS =================
    private void loadNotifications() {

        if (userId.isEmpty()) return;

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_NOTIFICATIONS +
                        " WHERE " + DatabaseHelper.NOTIF_USER_ID + "=? " +
                        " OR " + DatabaseHelper.NOTIF_USER_ID + "=? " +
                        " ORDER BY " + DatabaseHelper.NOTIF_ID + " DESC",
                new String[]{userId, "7"}
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.NOTIF_ID)
                );

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.NOTIF_TITLE)
                );

                String message = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.NOTIF_MESSAGE)
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.NOTIF_DATE)
                );

                int isRead = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.NOTIF_IS_READ)
                );

                list.add(new NotificationModel(id, title, message, date, isRead));

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
    }
}