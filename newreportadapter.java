package com.example.livestock;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.ArrayList;

public class newreportadapter extends RecyclerView.Adapter<newreportadapter.ViewHolder> {

    private Context context;
    private ArrayList<Vet_Report_Model> list;
    private DatabaseHelper dbHelper;

    public newreportadapter(Context context, ArrayList<Vet_Report_Model> list) {

        this.context = (context != null) ? context : null;
        this.list = (list != null) ? list : new ArrayList<>();

        if (this.context != null) {
            dbHelper = new DatabaseHelper(this.context);
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtAnimal, txtSymptoms, txtNumber, txtDate, txtLocation, txtStatus;
        ImageView img1, img2, img3;
        Button btnInvestigate, btnDismiss;

        public ViewHolder(View itemView) {
            super(itemView);

            txtAnimal = itemView.findViewById(R.id.txtAnimal);
            txtSymptoms = itemView.findViewById(R.id.txtSymptoms);
            txtNumber = itemView.findViewById(R.id.txtNumber);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtLocation = itemView.findViewById(R.id.txtLocation); // ✅ FIXED
            txtStatus = itemView.findViewById(R.id.txtStatus);

            img1 = itemView.findViewById(R.id.img1);
            img2 = itemView.findViewById(R.id.img2);
            img3 = itemView.findViewById(R.id.img3);

            btnInvestigate = itemView.findViewById(R.id.btnInvestigate);
            btnDismiss = itemView.findViewById(R.id.btnDismiss);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.vet_item_report, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Vet_Report_Model report = list.get(position);

        holder.txtAnimal.setText("Animal: " + report.animal);
        holder.txtSymptoms.setText("Symptoms: " + report.symptoms);
        holder.txtNumber.setText("Affected: " + report.number);
        holder.txtDate.setText("Date: " + report.date);
        holder.txtStatus.setText("Status: " + report.status);

// ================= FARM LOCATION =================
        if (report.location != null && !report.location.isEmpty()) {
            holder.txtLocation.setText("Location: " + report.location);
        } else {
            holder.txtLocation.setText("Location: Unknown");
        }

        ArrayList<String> tempPhotos = report.photoPaths;
        final ArrayList<String> photos = (tempPhotos != null) ? tempPhotos : new ArrayList<>();

        holder.img1.setVisibility(View.GONE);
        holder.img2.setVisibility(View.GONE);
        holder.img3.setVisibility(View.GONE);

        holder.img1.setImageDrawable(null);
        holder.img2.setImageDrawable(null);
        holder.img3.setImageDrawable(null);

        if (photos.size() > 0) {
            holder.img1.setVisibility(View.VISIBLE);

            Uri uri1 = Uri.parse(photos.get(0));
            Glide.with(context)
                    .load(uri1)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.img1);

            holder.img1.setOnClickListener(v -> openImage(photos.get(0)));
        }

        if (photos.size() > 1) {
            holder.img2.setVisibility(View.VISIBLE);

            Uri uri2 = Uri.parse(photos.get(1));
            Glide.with(context)
                    .load(uri2)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.img2);

            holder.img2.setOnClickListener(v -> openImage(photos.get(1)));
        }

        if (photos.size() > 2) {
            holder.img3.setVisibility(View.VISIBLE);

            Uri uri3 = Uri.parse(photos.get(2));
            Glide.with(context)
                    .load(uri3)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.img3);

            holder.img3.setOnClickListener(v -> openImage(photos.get(2)));
        }

        holder.btnInvestigate.setOnClickListener(v -> {
            updateStatus(report.reportId, "IN_PROGRESS");
            report.status = "IN_PROGRESS";
            notifyItemChanged(position);
        });

        holder.btnDismiss.setOnClickListener(v -> {
            updateStatus(report.reportId, "DISMISSED");
            report.status = "DISMISSED";
            notifyItemChanged(position);
        });

        if ("IN_PROGRESS".equals(report.status) ||
                "DISMISSED".equals(report.status)) {

            holder.btnInvestigate.setVisibility(View.GONE);
            holder.btnDismiss.setVisibility(View.GONE);
        } else {
            holder.btnInvestigate.setVisibility(View.VISIBLE);
            holder.btnDismiss.setVisibility(View.VISIBLE);
        }
    }

    private void loadImage(ImageView imgView, ArrayList<String> paths, int index) {

        if (paths != null && paths.size() > index) {

            String path = paths.get(index);

            if (path != null && !path.isEmpty()) {
                imgView.setVisibility(View.VISIBLE);

                Glide.with(context)
                        .load(path)
                        .placeholder(R.drawable.ic_launcher_background) // optional
                        .error(R.drawable.ic_launcher_background) // optional
                        .into(imgView);

            } else {
                imgView.setVisibility(View.GONE);
            }

        } else {
            imgView.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    private void updateStatus(int reportId, String status) {

        if (context == null) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL(
                "UPDATE " + DatabaseHelper.TABLE_REPORTS +
                        " SET " + DatabaseHelper.REPORT_STATUS + "=? WHERE " +
                        DatabaseHelper.REPORT_ID + "=?",
                new Object[]{status, reportId}
        );

        db.close();
    }
    private void openImage(String imagePath) {
        Intent intent = new Intent(context, ImagePreviewActivity.class);
        intent.putExtra("image", imagePath);
        context.startActivity(intent);
    }
}