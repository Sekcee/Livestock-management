package com.example.livestock;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import com.google.android.gms.location.*;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class emegency extends Fragment {

    private TextInputEditText animalTypeInput;
    private EditText symptomsInput, numberAffectedInput;
    private TextView dateObservedInput;
    private EditText gpsInput;

    private Button submitButton, gpsButton;
    private ImageView photo1, photo2, photo3;

    private String username = "";
    private String userId = "";

    private FusedLocationProviderClient fusedLocationClient;

    private Uri photoUri1, photoUri2, photoUri3;

    private ActivityResultLauncher<String[]> imagePicker1, imagePicker2, imagePicker3;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            username = getArguments().getString("username");
            userId = getArguments().getString("userId");

            if (username == null) username = "";
            if (userId == null) userId = "";
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_emegency, container, false);

        // UI
        animalTypeInput = view.findViewById(R.id.AnimalType);
        symptomsInput = view.findViewById(R.id.Description);
        numberAffectedInput = view.findViewById(R.id.editNumber);
        dateObservedInput = view.findViewById(R.id.dateobservedinput);
        gpsInput = view.findViewById(R.id.gpsInput);

        submitButton = view.findViewById(R.id.submitButton);
        gpsButton = view.findViewById(R.id.btnGPS);

        photo1 = view.findViewById(R.id.photo1);
        photo2 = view.findViewById(R.id.photo2);
        photo3 = view.findViewById(R.id.photo3);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        // DATE
        dateObservedInput.setOnClickListener(v -> showDatePicker());

        // ================= IMAGE PICKERS (FIXED) =================

        imagePicker1 = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> handleImage(uri, 1)
        );

        imagePicker2 = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> handleImage(uri, 2)
        );

        imagePicker3 = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> handleImage(uri, 3)
        );

        photo1.setOnClickListener(v -> imagePicker1.launch(new String[]{"image/*"}));
        photo2.setOnClickListener(v -> imagePicker2.launch(new String[]{"image/*"}));
        photo3.setOnClickListener(v -> imagePicker3.launch(new String[]{"image/*"}));

        gpsButton.setOnClickListener(v -> checkPermissionThenGetLocation());
        submitButton.setOnClickListener(v -> saveReport());

        return view;
    }

    // ================= HANDLE IMAGE =================
    private void handleImage(Uri uri, int index) {
        if (uri == null) return;

        requireContext().getContentResolver().takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
        );

        if (index == 1) {
            photo1.setImageURI(uri);
            photoUri1 = uri;
        } else if (index == 2) {
            photo2.setImageURI(uri);
            photoUri2 = uri;
        } else if (index == 3) {
            photo3.setImageURI(uri);
            photoUri3 = uri;
        }
    }

    // ================= DATE PICKER =================
    private void showDatePicker() {

        Calendar c = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                    dateObservedInput.setText(date);
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    // ================= GPS =================
    private void checkPermissionThenGetLocation() {

        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION
            }, 100);

        } else {
            fetchLocation();
        }
    }

    @SuppressLint("MissingPermission")
    private void fetchLocation() {

        gpsInput.setText("Getting location...");

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
        ).addOnSuccessListener(location -> {

            if (location == null) {
                Toast.makeText(getContext(), "Unable to get location", Toast.LENGTH_SHORT).show();
                return;
            }

            gpsInput.setText(location.getLatitude() + ", " + location.getLongitude());
        });
    }

    // ================= SAVE REPORT =================
    private void saveReport() {

        String animal = animalTypeInput.getText().toString().trim();
        String symp = symptomsInput.getText().toString().trim();
        String num = numberAffectedInput.getText().toString().trim();
        String date = dateObservedInput.getText().toString().trim();
        String gps = gpsInput.getText().toString().trim();

        // ================= VALIDATION =================
        if (animal.isEmpty() || symp.isEmpty() || num.isEmpty() || date.isEmpty()) {
            Toast.makeText(getContext(), "Fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (gps.isEmpty()) {
            Toast.makeText(getContext(), "Please get GPS location before submitting", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.REPORT_USER_ID, userId);
        values.put(DatabaseHelper.REPORT_ANIMAL_TYPE, animal);
        values.put(DatabaseHelper.REPORT_SYMPTOMS, symp);
        values.put(DatabaseHelper.REPORT_NUMBER_AFFECTED, num);
        values.put(DatabaseHelper.REPORT_DATE_OBSERVED, date);
        values.put(DatabaseHelper.REPORT_STATUS, "pending");
        values.put(DatabaseHelper.REPORT_GPS, gps);

        long reportId = db.insert(DatabaseHelper.TABLE_REPORTS, null, values);

        if (reportId != -1) {

            // ================= SAVE IMAGES =================
            savePhoto(db, reportId, photoUri1);
            savePhoto(db, reportId, photoUri2);
            savePhoto(db, reportId, photoUri3);

            // ================= NOTIFICATION (RESTORED) =================
            dbHelper.createNotificationForReport(
                    requireContext(),
                    userId,
                    "Report Submitted",
                    "Your " + animal + " report has been submitted successfully"
            );

            Toast.makeText(getContext(), "Report submitted successfully!", Toast.LENGTH_SHORT).show();

            clearFields();

        } else {
            Toast.makeText(getContext(), "INSERT FAILED", Toast.LENGTH_SHORT).show();
        }

        db.close();
    }

    // ================= SAVE PHOTO =================
    private void savePhoto(SQLiteDatabase db, long reportId, Uri uri) {

        if (uri == null) return;

        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.PHOTO_REPORT_ID, reportId);
        cv.put(DatabaseHelper.PHOTO_PATH, uri.toString());
        db.insert(DatabaseHelper.TABLE_PHOTOS, null, cv);
    }

    // ================= CLEAR =================
    private void clearFields() {

        animalTypeInput.setText("");
        symptomsInput.setText("");
        numberAffectedInput.setText("");
        dateObservedInput.setText("");
        gpsInput.setText("");

        photo1.setImageResource(android.R.drawable.ic_menu_camera);
        photo2.setImageResource(android.R.drawable.ic_menu_camera);
        photo3.setImageResource(android.R.drawable.ic_menu_camera);

        photoUri1 = null;
        photoUri2 = null;
        photoUri3 = null;
    }
}