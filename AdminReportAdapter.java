package com.example.livestock;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class AdminReportAdapter extends RecyclerView.Adapter<AdminReportAdapter.ReportViewHolder> {

    private final Context context;
    private final ArrayList<Vet_Report_Model> reportList;

    public AdminReportAdapter(Context context, ArrayList<Vet_Report_Model> reportList) {
        this.context = context;
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.admin_item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        Vet_Report_Model report = reportList.get(position);

        holder.txtAnimal.setText(report.animal);
        holder.txtSymptoms.setText(report.symptoms);
        holder.txtNumber.setText(String.valueOf(report.number));
        holder.txtDate.setText(report.date);
        holder.txtLocation.setText(report.location != null ? report.location : "Location not set");
        holder.txtStatus.setText(report.status);

        // Professional Status Styling
        if (report.status != null) {
            String s = report.status.toLowerCase();
            if (s.equals("pending")) {
                holder.statusContainer.setCardBackgroundColor(Color.parseColor("#FFF3E0"));
                holder.txtStatus.setTextColor(Color.parseColor("#E65100"));
            } else if (s.equals("approved") || s.equals("resolved")) {
                holder.statusContainer.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
                holder.txtStatus.setTextColor(Color.parseColor("#1B5E20"));
            } else {
                holder.statusContainer.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
                holder.txtStatus.setTextColor(Color.parseColor("#B71C1C"));
            }
        }

        ArrayList<String> photos = report.photoPaths != null ? report.photoPaths : new ArrayList<>();

        // Reset and Load Photos
        holder.cardImg1.setVisibility(View.GONE);
        holder.cardImg2.setVisibility(View.GONE);
        holder.cardImg3.setVisibility(View.GONE);

        if (!photos.isEmpty()) {
            holder.cardImg1.setVisibility(View.VISIBLE);
            Glide.with(context).load(photos.get(0)).centerCrop().into(holder.img1);
            holder.img1.setOnClickListener(v -> openImage(photos.get(0)));
        }
        if (photos.size() > 1) {
            holder.cardImg2.setVisibility(View.VISIBLE);
            Glide.with(context).load(photos.get(1)).centerCrop().into(holder.img2);
            holder.img2.setOnClickListener(v -> openImage(photos.get(1)));
        }
        if (photos.size() > 2) {
            holder.cardImg3.setVisibility(View.VISIBLE);
            Glide.with(context).load(photos.get(2)).centerCrop().into(holder.img3);
            holder.img3.setOnClickListener(v -> openImage(photos.get(2)));
        }
    }

    @Override
    public int getItemCount() {
        return reportList != null ? reportList.size() : 0;
    }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView txtAnimal, txtSymptoms, txtNumber, txtDate, txtLocation, txtStatus;
        ImageView img1, img2, img3;
        MaterialCardView statusContainer, cardImg1, cardImg2, cardImg3;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAnimal = itemView.findViewById(R.id.txtAnimal);
            txtSymptoms = itemView.findViewById(R.id.txtSymptoms);
            txtNumber = itemView.findViewById(R.id.txtNumber);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtLocation = itemView.findViewById(R.id.txtLocation);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            statusContainer = itemView.findViewById(R.id.statusContainer);
            img1 = itemView.findViewById(R.id.img1);
            img2 = itemView.findViewById(R.id.img2);
            img3 = itemView.findViewById(R.id.img3);
            cardImg1 = itemView.findViewById(R.id.cardImg1);
            cardImg2 = itemView.findViewById(R.id.cardImg2);
            cardImg3 = itemView.findViewById(R.id.cardImg3);
        }
    }

    private void openImage(String imagePath) {
        Intent intent = new Intent(context, ImagePreviewActivity.class);
        intent.putExtra("image", imagePath);
        context.startActivity(intent);
    }
}
