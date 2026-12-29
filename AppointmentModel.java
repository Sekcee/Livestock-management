package com.example.livestock;

public class AppointmentModel {

    public int appointmentId;
    public int reportId;
    public String userId;
    public String appointmentDate;
    public String status;

    public AppointmentModel(int appointmentId,
                            int reportId,
                            String userId,
                            String appointmentDate,
                            String status) {

        this.appointmentId = appointmentId;
        this.reportId = reportId;
        this.userId = userId;
        this.appointmentDate = appointmentDate;
        this.status = status;
    }
}