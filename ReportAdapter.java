package com.example.livestock;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ViewHolder> {

    Context context;
    ArrayList<ReportModel> list;

    public ReportAdapter(Context context, ArrayList<ReportModel> list) {
        this.context = context;
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView animal, symptoms, number, date, status;
        ImageView img1, img2, img3;
        MaterialCardView statusContainer, cardImg1, cardImg2, cardImg3;

        public ViewHolder(View itemView) {
            super(itemView);
            animal = itemView.findViewById(R.id.txtAnimal);
            symptoms = itemView.findViewById(R.id.txtSymptoms);
            number = itemView.findViewById(R.id.txtNumber);
            date = itemView.findViewById(R.id.txtDate);
            status = itemView.findViewById(R.id.txtStatus);
            img1 = itemView.findViewById(R.id.img1);
            img2 = itemView.findViewById(R.id.img2);
            img3 = itemView.findViewById(R.id.img3);
            statusContainer = itemView.findViewById(R.id.statusContainer);
            cardImg1 = itemView.findViewById(R.id.cardImg1);
            cardImg2 = itemView.findViewById(R.id.cardImg2);
            cardImg3 = itemView.findViewById(R.id.cardImg3);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        ReportModel report = list.get(position);

        holder.animal.setText(report.animal);
        holder.symptoms.setText(report.symptoms);
        holder.number.setText(report.number);
        holder.date.setText(report.date);
        holder.status.setText(report.status);

        // Professional Status Styling
        if (report.status != null) {
            String s = report.status.toLowerCase();
            if (s.equals("pending")) {
                holder.statusContainer.setCardBackgroundColor(Color.parseColor("#FFF3E0"));
                holder.status.setTextColor(Color.parseColor("#E65100"));
            } else if (s.equals("approved") || s.equals("resolved")) {
                holder.statusContainer.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
                holder.status.setTextColor(Color.parseColor("#1B5E20"));
            } else {
                holder.statusContainer.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
                holder.status.setTextColor(Color.parseColor("#B71C1C"));
            }
        }

        ArrayList<String> photos = report.photoPaths != null ? report.photoPaths : new ArrayList<>();
        holder.cardImg1.setVisibility(View.GONE);
        holder.cardImg2.setVisibility(View.GONE);
        holder.cardImg3.setVisibility(View.GONE);

        if (photos.size() > 0) {
            holder.cardImg1.setVisibility(View.VISIBLE);
            Glide.with(context).load(photos.get(0)).centerCrop().into(holder.img1);
        }
        if (photos.size() > 1) {
            holder.cardImg2.setVisibility(View.VISIBLE);
            Glide.with(context).load(photos.get(1)).centerCrop().into(holder.img2);
        }
        if (photos.size() > 2) {
            holder.cardImg3.setVisibility(View.VISIBLE);
            Glide.with(context).load(photos.get(2)).centerCrop().into(holder.img3);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}