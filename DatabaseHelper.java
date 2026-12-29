package com.example.livestock;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "livestock.db";
    private static final int DATABASE_VERSION = 5;

    // ================= BROADCAST ACTION =================
    public static final String ACTION_NOTIFICATION_UPDATED =
            "com.example.livestock.NOTIFICATION_UPDATED";

    // ================= TABLE NAMES =================
    public static final String TABLE_USERS = "Users";
    public static final String TABLE_REPORTS = "Reports";
    public static final String TABLE_PHOTOS = "Photos";
    public static final String TABLE_NOTIFICATIONS = "Notifications";

    // ================= USERS =================
    public static final String USER_ID = "user_ID";
    public static final String USER_NAME = "name";
    public static final String USER_LASTNAME = "last_name";
    public static final String USER_EMAIL = "email";
    public static final String USER_PHONE = "phone_number";
    public static final String USER_PASSWORD = "password";
    public static final String USER_TYPE = "user_type";
    public static final String USER_STATUS = "status";

    // ================= REPORTS =================
    public static final String REPORT_ID = "report_ID";
    public static final String REPORT_USER_ID = "user_ID";
    public static final String REPORT_ANIMAL_TYPE = "animal_type";
    public static final String REPORT_SYMPTOMS = "symptoms";
    public static final String REPORT_NUMBER_AFFECTED = "number_affected";
    public static final String REPORT_DATE_OBSERVED = "date_observed";
    public static final String REPORT_STATUS = "status";
    public static final String REPORT_GPS = "gps_location";

    // ================= PHOTOS =================
    public static final String PHOTO_ID = "photo_ID";
    public static final String PHOTO_REPORT_ID = "report_ID";
    public static final String PHOTO_PATH = "image_path";

    // ================= APPOINTMENTS =================
    public static final String TABLE_APPOINTMENTS = "Appointments";

    public static final String APPOINTMENT_ID = "appointment_id";
    public static final String APPOINTMENT_REPORT_ID = "report_id";
    public static final String APPOINTMENT_USER_ID = "user_id";
    public static final String APPOINTMENT_DATE = "appointment_date";
    public static final String APPOINTMENT_STATUS = "status";
    // ================= NOTIFICATIONS =================
    public static final String NOTIF_ID = "notif_ID";
    public static final String NOTIF_USER_ID = "user_ID";
    public static final String NOTIF_TITLE = "title";
    public static final String NOTIF_MESSAGE = "message";
    public static final String NOTIF_DATE = "date";
    public static final String NOTIF_IS_READ = "is_read";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ================= CREATE TABLES =================
    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + " (" +
                        USER_ID + " TEXT PRIMARY KEY, " +
                        USER_NAME + " TEXT, " +
                        USER_LASTNAME + " TEXT, " +
                        USER_EMAIL + " TEXT UNIQUE, " +
                        USER_PHONE + " TEXT, " +
                        USER_PASSWORD + " TEXT, " +
                        USER_TYPE + " TEXT, " +
                        USER_STATUS + " TEXT)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_REPORTS + " (" +
                        REPORT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        REPORT_USER_ID + " TEXT, " +
                        REPORT_ANIMAL_TYPE + " TEXT, " +
                        REPORT_SYMPTOMS + " TEXT, " +
                        REPORT_NUMBER_AFFECTED + " TEXT, " +
                        REPORT_DATE_OBSERVED + " TEXT, " +
                        REPORT_STATUS + " TEXT, " +
                        REPORT_GPS + " TEXT)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_PHOTOS + " (" +
                        PHOTO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        PHOTO_REPORT_ID + " INTEGER, " +
                        PHOTO_PATH + " TEXT)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
                        NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        NOTIF_USER_ID + " TEXT, " +
                        NOTIF_TITLE + " TEXT, " +
                        NOTIF_MESSAGE + " TEXT, " +
                        NOTIF_DATE + " TEXT, " +
                        NOTIF_IS_READ + " INTEGER DEFAULT 0)"
        );
        db.execSQL(
                "CREATE TABLE " + TABLE_APPOINTMENTS + " (" +
                        APPOINTMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        APPOINTMENT_REPORT_ID + " INTEGER, " +
                        APPOINTMENT_USER_ID + " TEXT, " +
                        APPOINTMENT_DATE + " TEXT, " +
                        APPOINTMENT_STATUS + " TEXT, " +
                        "FOREIGN KEY(" + APPOINTMENT_REPORT_ID + ") REFERENCES " + TABLE_REPORTS + "(" + REPORT_ID + "), " +
                        "FOREIGN KEY(" + APPOINTMENT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ")" +
                        ")"
        );
    }

    // ================= UPGRADE =================
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PHOTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPORTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENTS);

        onCreate(db);
    }

    // ================= NOTIFICATIONS =================

    public void insertNotification(Context context, String userId, String title, String message, String date) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(NOTIF_USER_ID, userId);
        values.put(NOTIF_TITLE, title);
        values.put(NOTIF_MESSAGE, message);
        values.put(NOTIF_DATE, date);
        values.put(NOTIF_IS_READ, 0);

        db.insert(TABLE_NOTIFICATIONS, null, values);
        db.close();

        // 🔔 SOUND + VIBRATION
        NotificationUtils.playAlert(context);

        // 🔥 Broadcast update
        Intent intent = new Intent(ACTION_NOTIFICATION_UPDATED);
        context.sendBroadcast(intent);
    }

    // ================= GET PHOTOS =================
    public ArrayList<String> getPhotosByReportId(int reportId) {

        ArrayList<String> photos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + PHOTO_PATH +
                        " FROM " + TABLE_PHOTOS +
                        " WHERE " + PHOTO_REPORT_ID + "=?",
                new String[]{String.valueOf(reportId)}
        );

        if (cursor.moveToFirst()) {
            do {
                photos.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return photos;
    }

    // ================= REPORTS =================
    public ArrayList<Vet_Report_Model> getReportsByStatus(String status) {

        ArrayList<Vet_Report_Model> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_REPORTS +
                        " WHERE " + REPORT_STATUS + "=?",
                new String[]{status}
        );

        if (cursor.moveToFirst()) {
            do {

                int reportId = cursor.getInt(cursor.getColumnIndexOrThrow(REPORT_ID));
                String animal = cursor.getString(cursor.getColumnIndexOrThrow(REPORT_ANIMAL_TYPE));
                String symptoms = cursor.getString(cursor.getColumnIndexOrThrow(REPORT_SYMPTOMS));
                String number = cursor.getString(cursor.getColumnIndexOrThrow(REPORT_NUMBER_AFFECTED));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(REPORT_DATE_OBSERVED));
                String stat = cursor.getString(cursor.getColumnIndexOrThrow(REPORT_STATUS));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(REPORT_GPS));

                ArrayList<String> photos = getPhotosByReportId(reportId);

                // ✅ FIXED ORDER (location BEFORE status)
                list.add(new Vet_Report_Model(
                        reportId,
                        animal,
                        symptoms,
                        number,
                        date,
                        location,
                        stat,
                        photos
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return list;
    }

    // ================= USERS =================
    public void deleteUser(String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, USER_ID + "=?", new String[]{userId});
    }

    public void updateUserStatus(String userId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(USER_STATUS, status);

        db.update(TABLE_USERS, values, USER_ID + "=?", new String[]{userId});
    }
    public void createNotificationForReport(Context context, String userId, String title, String message) {

        String date = java.text.DateFormat.getDateTimeInstance()
                .format(new java.util.Date());

        insertNotification(context, userId, title, message, date);
    }
    public List<AppointmentModel> getAllAppointments() {
        List<AppointmentModel> appointmentList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " +
                        APPOINTMENT_ID + "," +
                        APPOINTMENT_REPORT_ID + "," +
                        APPOINTMENT_USER_ID + "," +
                        APPOINTMENT_DATE + "," +
                        APPOINTMENT_STATUS +
                        " FROM " + TABLE_APPOINTMENTS,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                AppointmentModel appointment = new AppointmentModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow(APPOINTMENT_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(APPOINTMENT_REPORT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(APPOINTMENT_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(APPOINTMENT_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(APPOINTMENT_STATUS))
                );
                appointmentList.add(appointment);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return appointmentList;
    }
    public List<AppointmentModel> getAppointmentsByUserId(String userId) {

        List<AppointmentModel> appointmentList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " +
                        APPOINTMENT_ID + "," +
                        APPOINTMENT_REPORT_ID + "," +
                        APPOINTMENT_USER_ID + "," +
                        APPOINTMENT_DATE + "," +
                        APPOINTMENT_STATUS +
                        " FROM " + TABLE_APPOINTMENTS +
                        " WHERE " + APPOINTMENT_USER_ID + " = ?",
                new String[]{userId}
        );

        if (cursor.moveToFirst()) {
            do {
                AppointmentModel appointment = new AppointmentModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow(APPOINTMENT_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(APPOINTMENT_REPORT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(APPOINTMENT_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(APPOINTMENT_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(APPOINTMENT_STATUS))
                );

                appointmentList.add(appointment);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return appointmentList;
    }
    public void deleteAppointment(int appointmentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_APPOINTMENTS,
                APPOINTMENT_ID + "=?",
                new String[]{String.valueOf(appointmentId)});
        db.close();
    }
    public void updateReportStatus(int reportId, String status) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(REPORT_STATUS, status);

        db.update(
                TABLE_REPORTS,
                values,
                REPORT_ID + "=?",
                new String[]{String.valueOf(reportId)}
        );

        db.close();
    }
    public String getLocationByReportId(int reportId) {

        SQLiteDatabase db = this.getReadableDatabase();

        String location = null;

        Cursor cursor = db.rawQuery(
                "SELECT " + REPORT_GPS +
                        " FROM " + TABLE_REPORTS +
                        " WHERE " + REPORT_ID + "=?",
                new String[]{String.valueOf(reportId)}
        );

        if (cursor.moveToFirst()) {
            location = cursor.getString(0);
        }

        cursor.close();
        db.close();

        return location;
    }
}