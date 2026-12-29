package com.example.livestock;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Administrator extends AppCompatActivity {

    BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_administrator);

        bottomNavigation = findViewById(R.id.bottom_navigation);

        // ================= LOAD DEFAULT FRAGMENT =================
        loadFragment(new UsersFragment());

        // ================= BOTTOM NAV LISTENER =================
        bottomNavigation.setOnItemSelectedListener(item -> {

            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.nav_users) {
                selectedFragment = new UsersFragment();
            }

            else if (item.getItemId() == R.id.nav_reports) {
                selectedFragment = new ReportsFragment();
            }

            else if (item.getItemId() == R.id.nav_stats) {
                selectedFragment = new StatsFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }

            return true;
        });
    }

    // ================= LOAD FRAGMENT METHOD =================
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.adminFragmentContainer, fragment)
                .commit();
    }
}