package com.example.livestock;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    Context context;
    ArrayList<NotificationModel> list;
    DatabaseHelper dbHelper;

    public NotificationAdapter(Context context, ArrayList<NotificationModel> list) {
        this.context = context;
        this.list = list;
        this.dbHelper = new DatabaseHelper(context);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, message, date;
        View unreadDot;
        View iconContainer;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            message = itemView.findViewById(R.id.txtMessage);
            date = itemView.findViewById(R.id.txtDate);
            unreadDot = itemView.findViewById(R.id.unreadDot);
            iconContainer = itemView.findViewById(R.id.iconContainer);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        NotificationModel n = list.get(position);

        holder.title.setText(n.title);
        holder.message.setText(n.message);
        holder.date.setText(n.date);

        if (n.isRead == 0) {
            holder.title.setTypeface(null, Typeface.BOLD);
            holder.unreadDot.setVisibility(View.VISIBLE);
        } else {
            holder.title.setTypeface(null, Typeface.NORMAL);
            holder.unreadDot.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (n.isRead == 0) {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.NOTIF_IS_READ, 1);
                db.update(DatabaseHelper.TABLE_NOTIFICATIONS, values, DatabaseHelper.NOTIF_ID + "=?", new String[]{String.valueOf(n.id)});
                db.close();

                n.isRead = 1;
                notifyItemChanged(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}