package com.example.livestock;

public class NotificationModel {

    public int id;
    public String title;
    public String message;
    public String date;
    public int isRead; // 0 = unread, 1 = read

    public NotificationModel(int id, String title, String message, String date, int isRead) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.date = date;
        this.isRead = isRead;
    }
}
