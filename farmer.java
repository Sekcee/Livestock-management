package com.example.livestock;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class farmer extends AppCompatActivity {

    private String username = "";
    private String userId = "";

    private DatabaseHelper dbHelper;

    public static final String ACTION_NOTIFICATION_UPDATED =
            "com.example.livestock.NOTIFICATION_UPDATED";

    private BottomNavigationView bottomNav;

    private final BroadcastReceiver notificationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateNotificationBadge(bottomNav);
        }
    };

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_farmer);

        dbHelper = new DatabaseHelper(this);
        bottomNav = findViewById(R.id.bottom_navigation);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        username = prefs.getString("username", "");
        userId = getUserIdFromEmail(username);

        registerReceiver(
                notificationReceiver,
                new IntentFilter(ACTION_NOTIFICATION_UPDATED)
        );

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_messages) {
                selectedFragment = new Messages();
            } else if (itemId == R.id.nav_notifications) {
                selectedFragment = new notifications();
            } else if (itemId == R.id.nav_history) {
                selectedFragment = new history();
            } else if (itemId == R.id.nav_emergency) {
                selectedFragment = new emegency();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            loadFragment(new notifications());
            bottomNav.setSelectedItemId(R.id.nav_notifications);
        }

        updateNotificationBadge(bottomNav);
    }

    private String getUserIdFromEmail(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String id = "";
        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseHelper.USER_ID +
                        " FROM " + DatabaseHelper.TABLE_USERS +
                        " WHERE " + DatabaseHelper.USER_EMAIL + "=?",
                new String[]{email}
        );
        if (cursor.moveToFirst()) {
            id = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return id;
    }

    private void loadFragment(Fragment fragment) {
        Bundle bundle = new Bundle();
        bundle.putString("username", username);
        bundle.putString("userId", userId);
        fragment.setArguments(bundle);

        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private int getUnreadNotificationCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int count = 0;
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_NOTIFICATIONS +
                        " WHERE " + DatabaseHelper.NOTIF_USER_ID + "=? AND " +
                        DatabaseHelper.NOTIF_IS_READ + "=0",
                new String[]{userId}
        );
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    private void updateNotificationBadge(BottomNavigationView bottomNav) {
        int count = getUnreadNotificationCount();
        if (count > 0) {
            BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_notifications);
            badge.setVisible(true);
            badge.clearNumber();
            badge.setBackgroundColor(android.graphics.Color.parseColor("#2E7D32"));
        } else {
            bottomNav.removeBadge(R.id.nav_notifications);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationBadge(bottomNav);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(notificationReceiver);
    }
}