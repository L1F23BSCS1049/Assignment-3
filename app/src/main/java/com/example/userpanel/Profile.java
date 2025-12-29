package com.example.userpanel;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class Profile extends AppCompatActivity {

    private MaterialButton btnViewProfile, btnAddBook, btnUpdateBook, btnDeleteBook, btnViewBooks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnViewProfile = findViewById(R.id.button_viewprofile);
        btnAddBook = findViewById(R.id.button_addbook);
        btnUpdateBook = findViewById(R.id.button_updatebook);
        btnDeleteBook = findViewById(R.id.button_deletebook);
        btnViewBooks = findViewById(R.id.button_viewbooks);

        btnViewProfile.setOnClickListener(v -> openActivity(DeleteAccount.class));
        btnAddBook.setOnClickListener(v -> openActivity(addbook.class));
        btnUpdateBook.setOnClickListener(v -> openActivity(updateBook.class));
        btnDeleteBook.setOnClickListener(v -> openActivity(DeleteBook.class));
        btnViewBooks.setOnClickListener(v -> openActivity(viewBook.class));
    }

    private void openActivity(Class<?> targetActivity) {
        Intent intent = new Intent(Profile.this, targetActivity);
        startActivity(intent);
    }
}
