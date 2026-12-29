package com.example.livestock;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.SharedPreferences;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText usernameEditText, passwordEditText;
    Button loginBtn, registerBtn;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize views
        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        registerBtn = findViewById(R.id.registerBtn);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // ================= LOGIN =================
        loginBtn.setOnClickListener(v -> {

            String email = usernameEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            String userType = checkUser(email, password);

            if (userType != null) {

                // ❌ INACTIVE USER
                if (userType.equals("INACTIVE_USER")) {
                    Toast.makeText(this, "Account is inactive. Contact admin.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // ❌ PENDING USER
                if (userType.equals("PENDING_USER")) {
                    Toast.makeText(this, "Account pending. Wait for admin approval.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // ✅ SUCCESS LOGIN
                Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("username", email);
                editor.apply();

                switch (userType.toLowerCase()) {

                    case "farmer":
                        startActivity(new Intent(MainActivity.this, farmer.class));
                        break;

                    case "administrator":
                        startActivity(new Intent(MainActivity.this, Administrator.class));
                        break;

                    case "veterinary_officer":
                        startActivity(new Intent(MainActivity.this, veterinary.class));
                        break;

                    default:
                        Toast.makeText(MainActivity.this, "Unknown user type", Toast.LENGTH_SHORT).show();
                        break;
                }

            } else {
                Toast.makeText(MainActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }
        });

        // ================= REGISTER =================
        registerBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, registration.class);
            startActivity(intent);
        });
    }

    // ================= CHECK USER =================
    private String checkUser(String email, String password) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query =
                "SELECT " + DatabaseHelper.USER_TYPE + ", " + DatabaseHelper.USER_STATUS +
                        " FROM " + DatabaseHelper.TABLE_USERS +
                        " WHERE " + DatabaseHelper.USER_EMAIL + "=? AND " +
                        DatabaseHelper.USER_PASSWORD + "=?";

        Cursor cursor = db.rawQuery(query, new String[]{email, password});

        String userType = null;
        String status = null;

        if (cursor.moveToFirst()) {
            userType = cursor.getString(0);
            status = cursor.getString(1);
        }

        cursor.close();
        db.close();

        // ❌ BLOCK INACTIVE USERS
        if (status != null && status.equalsIgnoreCase("Inactive")) {
            return "INACTIVE_USER";
        }

        // ❌ BLOCK PENDING USERS
        if (status != null && status.equalsIgnoreCase("Pending")) {
            return "PENDING_USER";
        }

        return userType;
    }
}
