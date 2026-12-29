package com.example.livestock;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class investigationAdapter extends RecyclerView.Adapter<investigationAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Vet_Report_Model> list;
    private DatabaseHelper dbHelper;

    public investigationAdapter(Context context, ArrayList<Vet_Report_Model> list) {
        this.context = context;
        this.list = list;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.vet_item_investigation, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Vet_Report_Model model = list.get(position);

        holder.txtAnimal.setText(model.animal);
        holder.txtSymptoms.setText(model.symptoms);
        holder.txtNumber.setText("Affected: " + model.number);
        holder.txtDate.setText(model.date);
        holder.txtStatus.setText(model.status);

        holder.txtLocation.setText(
                model.location != null ? model.location : "Unknown"
        );

        // ================= STATUS COLOR =================
        if ("Pending".equalsIgnoreCase(model.status)) {
            holder.txtStatus.setTextColor(Color.parseColor("#FF9800"));
        } else if ("Scheduled".equalsIgnoreCase(model.status)) {
            holder.txtStatus.setTextColor(Color.parseColor("#1976D2"));
        } else if ("Completed".equalsIgnoreCase(model.status)) {
            holder.txtStatus.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            holder.txtStatus.setTextColor(Color.BLACK);
        }

        // ================= ADVICE =================
        holder.btnAdvice.setOnClickListener(v -> showAdviceDialog(model));

        // ================= SCHEDULE =================
        holder.btnSchedule.setOnClickListener(v -> showDatePicker(model));

        // ================= DONE =================
        holder.btnDone.setOnClickListener(v -> {

            SQLiteDatabase db = dbHelper.getWritableDatabase();

            // 1️⃣ DELETE APPOINTMENT USING report_id
            db.delete(
                    DatabaseHelper.TABLE_APPOINTMENTS,
                    DatabaseHelper.APPOINTMENT_REPORT_ID + "=?",
                    new String[]{String.valueOf(model.reportId)}
            );

            // 2️⃣ UPDATE REPORT STATUS USING report_id
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.REPORT_STATUS, "Completed");

            db.update(
                    DatabaseHelper.TABLE_REPORTS,
                    values,
                    DatabaseHelper.REPORT_ID + "=?",
                    new String[]{String.valueOf(model.reportId)}
            );

            db.close();

            model.status = "Completed";
            notifyItemChanged(position);

            Toast.makeText(context, "Report completed", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ======================================================
    // ADVICE (NO STATUS CHANGE)
    // ======================================================
    private void showAdviceDialog(Vet_Report_Model model) {

        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_advice, null);

        EditText edtAdvice = dialogView.findViewById(R.id.edtAdvice);

        new AlertDialog.Builder(context)
                .setTitle("Send Advice")
                .setView(dialogView)
                .setPositiveButton("Send", (dialog, which) -> {

                    String advice = edtAdvice.getText().toString().trim();

                    if (advice.isEmpty()) {
                        Toast.makeText(context, "Enter advice", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String currentDate = new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm",
                            Locale.getDefault()
                    ).format(new Date());

                    SQLiteDatabase db = dbHelper.getReadableDatabase();

                    String userId = "";
                    Cursor cursor = db.rawQuery(
                            "SELECT " + DatabaseHelper.REPORT_USER_ID +
                                    " FROM " + DatabaseHelper.TABLE_REPORTS +
                                    " WHERE " + DatabaseHelper.REPORT_ID + "=?",
                            new String[]{String.valueOf(model.reportId)}
                    );

                    if (cursor.moveToFirst()) {
                        userId = cursor.getString(0);
                    }
                    cursor.close();

                    SQLiteDatabase writeDb = dbHelper.getWritableDatabase();

                    ContentValues values = new ContentValues();
                    values.put(DatabaseHelper.NOTIF_USER_ID, userId);
                    values.put(DatabaseHelper.NOTIF_TITLE, "Veterinary Advice");
                    values.put(DatabaseHelper.NOTIF_MESSAGE, advice);
                    values.put(DatabaseHelper.NOTIF_DATE, currentDate);

                    writeDb.insert(DatabaseHelper.TABLE_NOTIFICATIONS, null, values);
                    writeDb.close();

                    Toast.makeText(context, "Advice sent", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ======================================================
    // DATE PICKER
    // ======================================================
    private void showDatePicker(Vet_Report_Model model) {

        Calendar calendar = Calendar.getInstance();

        new DatePickerDialog(
                context,
                (view, year, month, day) -> {
                    String date = year + "-" + (month + 1) + "-" + day;
                    showTimePicker(model, date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    // ======================================================
    // TIME PICKER
    // ======================================================
    private void showTimePicker(Vet_Report_Model model, String date) {

        Calendar calendar = Calendar.getInstance();

        new TimePickerDialog(
                context,
                (view, hour, minute) -> {

                    String dateTime = date + " " + hour + ":" + minute;
                    saveAppointment(model, dateTime);

                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        ).show();
    }

    // ======================================================
    // INSERT APPOINTMENT (STRICT YOUR RULES)
    // ======================================================
    private void saveAppointment(Vet_Report_Model model, String dateTime) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 1️⃣ GET USER ID FROM REPORT
        String userId = "";
        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseHelper.REPORT_USER_ID +
                        " FROM " + DatabaseHelper.TABLE_REPORTS +
                        " WHERE " + DatabaseHelper.REPORT_ID + "=?",
                new String[]{String.valueOf(model.reportId)}
        );

        if (cursor.moveToFirst()) {
            userId = cursor.getString(0);
        }
        cursor.close();

        // 2️⃣ INSERT APPOINTMENT
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.APPOINTMENT_REPORT_ID, model.reportId);
        values.put(DatabaseHelper.APPOINTMENT_USER_ID, userId);
        values.put(DatabaseHelper.APPOINTMENT_DATE, dateTime);
        values.put(DatabaseHelper.APPOINTMENT_STATUS, "Scheduled");

        db.insert(DatabaseHelper.TABLE_APPOINTMENTS, null, values);

        // 3️⃣ UPDATE REPORT STATUS
        ContentValues statusValues = new ContentValues();
        statusValues.put(DatabaseHelper.REPORT_STATUS, "Scheduled");

        db.update(
                DatabaseHelper.TABLE_REPORTS,
                statusValues,
                DatabaseHelper.REPORT_ID + "=?",
                new String[]{String.valueOf(model.reportId)}
        );

        db.close();

        model.status = "Scheduled";
        notifyItemChanged(list.indexOf(model));

        Toast.makeText(context, "Appointment scheduled", Toast.LENGTH_SHORT).show();
    }

    // ======================================================
    // VIEW HOLDER
    // ======================================================
    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtAnimal, txtSymptoms, txtNumber, txtDate, txtStatus, txtLocation;
        Button btnSchedule, btnAdvice, btnDone;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtAnimal = itemView.findViewById(R.id.txtAnimal);
            txtSymptoms = itemView.findViewById(R.id.txtSymptoms);
            txtNumber = itemView.findViewById(R.id.txtNumber);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtLocation = itemView.findViewById(R.id.txtLocation);

            btnSchedule = itemView.findViewById(R.id.btnSchedule);
            btnAdvice = itemView.findViewById(R.id.btnAdvice);
            btnDone = itemView.findViewById(R.id.btnDone);
        }
    }
}