package com.example.livestock;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private Context context;
    private ArrayList<UserModel> userList;
    private DatabaseHelper dbHelper;

    public UserAdapter(Context context, ArrayList<UserModel> userList) {
        this.context = context;
        this.userList = userList;
        dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        UserModel user = userList.get(position);

        // Set data
        holder.txtName.setText(user.getName() + " " + user.getLastname());
        holder.txtEmail.setText(user.getEmail());
        holder.txtPhone.setText("Phone: " + user.getPhone());
        holder.txtType.setText("Type: " + user.getType());
        holder.txtStatus.setText(user.getStatus());

        // Status color
        if (user.getStatus().equalsIgnoreCase("Active")) {
            holder.txtStatus.setTextColor(Color.GREEN);
            holder.btnToggle.setText("Deactivate");
        } else {
            holder.txtStatus.setTextColor(Color.RED);
            holder.btnToggle.setText("Activate");
        }

        // DELETE BUTTON
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete User")
                    .setMessage("Are you sure you want to delete this user?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        dbHelper.deleteUser(user.getUserId()); // create this method

                        userList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, userList.size());
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // TOGGLE STATUS BUTTON
        holder.btnToggle.setOnClickListener(v -> {

            String newStatus = user.getStatus().equalsIgnoreCase("Active") ? "Inactive" : "Active";

            dbHelper.updateUserStatus(user.getUserId(), newStatus); // create this

            user.setStatus(newStatus);
            notifyItemChanged(position);
        });

    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtName, txtEmail, txtPhone, txtType, txtStatus;
        Button btnDelete, btnToggle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtName);
            txtEmail = itemView.findViewById(R.id.txtEmail);
            txtPhone = itemView.findViewById(R.id.txtPhone);
            txtType = itemView.findViewById(R.id.txtType);
            txtStatus = itemView.findViewById(R.id.txtStatus);

            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnToggle = itemView.findViewById(R.id.btnToggleStatus);
        }
    }
}
