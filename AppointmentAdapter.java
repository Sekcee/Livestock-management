package com.example.livestock;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    List<AppointmentModel> appointmentList;

    public AppointmentAdapter(List<AppointmentModel> appointmentList) {
        this.appointmentList = appointmentList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.appointment_item, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        AppointmentModel appointment = appointmentList.get(position);

        holder.txtAppointmentId.setText("Appointment ID: " + appointment.appointmentId);
        holder.txtReportId.setText("Report ID: " + appointment.reportId);
        holder.txtUserId.setText("User ID: " + appointment.userId);
        holder.txtDate.setText("Date: " + appointment.appointmentDate);
        holder.txtStatus.setText("Status: " + appointment.status);

        DatabaseHelper dbHelper = new DatabaseHelper(holder.itemView.getContext());

        // ================= SEE LOCATION =================
        holder.btnSeeLocation.setOnClickListener(v -> {

            String gps = dbHelper.getLocationByReportId(appointment.reportId);

            if (gps != null && gps.contains(",")) {

                String url = "https://www.google.com/maps?q=" + gps;

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                v.getContext().startActivity(intent);

            }
        });

        // ================= DONE BUTTON =================
        holder.btnDone.setOnClickListener(v -> {

            int currentPosition = holder.getAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION) {

                AppointmentModel selectedAppointment =
                        appointmentList.get(currentPosition);

                DatabaseHelper helper =
                        new DatabaseHelper(v.getContext());

                // delete appointment
                helper.deleteAppointment(selectedAppointment.appointmentId);

                // update report status
                helper.updateReportStatus(
                        selectedAppointment.reportId,
                        "Completed"
                );

                // remove from list
                appointmentList.remove(currentPosition);
                notifyItemRemoved(currentPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return appointmentList.size();
    }

    // ================= VIEW HOLDER =================
    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtAppointmentId, txtReportId, txtUserId, txtDate, txtStatus;

        Button btnDone;
        Button btnSeeLocation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtAppointmentId = itemView.findViewById(R.id.txtAppointmentId);
            txtReportId = itemView.findViewById(R.id.txtReportId);
            txtUserId = itemView.findViewById(R.id.txtUserId);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtStatus = itemView.findViewById(R.id.txtStatus);

            btnDone = itemView.findViewById(R.id.btnDone);
            btnSeeLocation = itemView.findViewById(R.id.btnSeeLocation);
        }
    }
}