package com.example.livestock;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class veterinary extends AppCompatActivity {

    private String username = "";
    private String userId = "";

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_veterinary);

        dbHelper = new DatabaseHelper(this);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        username = prefs.getString("username", "");

        userId = getUserIdFromEmail(username);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // ================= DEFAULT =================
        loadFragment(new NewReportsFragment());

        // ================= NAVIGATION =================
        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_new_reports) {
                loadFragment(new NewReportsFragment());
            }
            else if (id == R.id.nav_investigation) {
                loadFragment(new InvestigationFragment());
            }
            else if (id == R.id.nav_history) {
                loadFragment(new HistoryFragment());
            }
            else if (id == R.id.nav_appointments) {
                loadFragment(new AppointmentsFragment());
            }

            return true;
        });
    }

    // ================= LOAD FRAGMENT =================
    private void loadFragment(Fragment fragment) {

        Bundle bundle = new Bundle();
        bundle.putString("username", username);
        bundle.putString("userId", userId);

        fragment.setArguments(bundle);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    // ================= USER ID =================
    private String getUserIdFromEmail(String email) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String userId = "";

        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseHelper.USER_ID +
                        " FROM " + DatabaseHelper.TABLE_USERS +
                        " WHERE " + DatabaseHelper.USER_EMAIL + "=?",
                new String[]{email}
        );

        if (cursor.moveToFirst()) {
            userId = cursor.getString(0);
        }

        cursor.close();
        db.close();

        return userId;
    }
}