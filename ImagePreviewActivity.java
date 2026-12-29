package com.example.livestock;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.io.File;

public class ImagePreviewActivity extends AppCompatActivity {

    ImageView fullImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_preview);

        fullImage = findViewById(R.id.fullImage);

        String imagePath = getIntent().getStringExtra("image");

        Log.d("IMG_DEBUG", "Path: " + imagePath);

        if (imagePath == null || imagePath.isEmpty()) {
            return;
        }

        // ================= FIX: HANDLE BOTH URI AND FILE =================

        if (imagePath.startsWith("content://") || imagePath.startsWith("android.resource://")) {

            // ✅ URI case (YOUR CURRENT SYSTEM)
            Uri uri = Uri.parse(imagePath);

            Glide.with(this)
                    .load(uri)
                    .into(fullImage);

        } else {

            // ✅ FILE PATH case (fallback)
            File file = new File(imagePath);

            Log.d("IMG_DEBUG", "Exists: " + file.exists());

            Glide.with(this)
                    .load(file)
                    .into(fullImage);
        }
    }
}