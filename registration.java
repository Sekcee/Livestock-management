package com.example.livestock;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class registration extends AppCompatActivity {

    EditText userIdEditText, nameEditText, lastNameEditText, phoneEditText, emailEditText, passwordEditText;
    RadioGroup userTypeGroup;
    Button registerBtn;
    TextView errorText;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);

        // Initialize views
        userIdEditText = findViewById(R.id.userid);
        nameEditText = findViewById(R.id.name);
        lastNameEditText = findViewById(R.id.lastname);
        phoneEditText = findViewById(R.id.cell);
        emailEditText = findViewById(R.id.editTextTextEmailAddress);
        passwordEditText = findViewById(R.id.NumberPassword);

        userTypeGroup = findViewById(R.id.main).findViewById(R.id.farmer).getParent() instanceof RadioGroup
                ? (RadioGroup) ((RadioButton) findViewById(R.id.farmer)).getParent()
                : null;

        registerBtn = findViewById(R.id.registration);
        errorText = findViewById(R.id.error);

        dbHelper = new DatabaseHelper(this);

        registerBtn.setOnClickListener(v -> {

            String userId = userIdEditText.getText().toString().trim();
            String name = nameEditText.getText().toString().trim();
            String lastName = lastNameEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            // Get selected user type
            int selectedId = userTypeGroup.getCheckedRadioButtonId();
            String userType = "";
            if (selectedId != -1) {
                RadioButton selectedRadio = findViewById(selectedId);
                userType = selectedRadio.getText().toString();
            }

            // ================= VALIDATION =================

            // Check empty fields
            if (userId.isEmpty() || name.isEmpty() || lastName.isEmpty() || phone.isEmpty() ||
                    email.isEmpty() || password.isEmpty() || userType.isEmpty()) {
                errorText.setText("Please fill in all fields.");
                return;
            }

            // ✅ Password must be at least 8 characters
            if (password.length() < 8) {
                errorText.setText("Password must be at least 8 characters.");
                return;
            }

            // ================= INSERT INTO DATABASE =================

            SQLiteDatabase db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.USER_ID, userId);
            values.put(DatabaseHelper.USER_NAME, name);
            values.put(DatabaseHelper.USER_LASTNAME, lastName);
            values.put(DatabaseHelper.USER_PHONE, phone);
            values.put(DatabaseHelper.USER_EMAIL, email);
            values.put(DatabaseHelper.USER_PASSWORD, password);
            values.put(DatabaseHelper.USER_TYPE, userType);
            values.put(DatabaseHelper.USER_STATUS, "Pending");

            long result = db.insert(DatabaseHelper.TABLE_USERS, null, values);
            db.close();

            // ================= RESULT =================

            if (result == -1) {
                errorText.setText("Registration failed. Try again.");
            } else {
                Toast.makeText(registration.this, "User registered successfully!", Toast.LENGTH_SHORT).show();
                finish(); // go back to login
            }
        });
    }
}
