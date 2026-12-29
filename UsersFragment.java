package com.example.livestock;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

public class UsersFragment extends Fragment {

    private RecyclerView recyclerView;
    private UserAdapter adapter;
    private ArrayList<UserModel> userList;
    private DatabaseHelper dbHelper;

    public UsersFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_users_, container, false);

        // Initialize
        recyclerView = view.findViewById(R.id.recyclerUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        userList = new ArrayList<>();
        dbHelper = new DatabaseHelper(getContext());

        // Load data
        loadUsers();

        // Set adapter
        adapter = new UserAdapter(getContext(), userList);
        recyclerView.setAdapter(adapter);

        return view;
    }

    private void loadUsers() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS, null);

        if (cursor.moveToFirst()) {
            do {
                UserModel user = new UserModel(
                        cursor.getString(0), // USER_ID
                        cursor.getString(1), // NAME
                        cursor.getString(2), // LASTNAME
                        cursor.getString(3), // EMAIL
                        cursor.getString(4), // PHONE
                        cursor.getString(6), // TYPE
                        cursor.getString(7)  // STATUS
                );

                userList.add(user);

            } while (cursor.moveToNext());
        }

        cursor.close();
    }
}