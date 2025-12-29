package com.example.userpanel;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class DeleteAccount extends AppCompatActivity {

    private TextView emailDisplay;
    private MaterialButton removeBtn;
    private FirebaseAuth firebaseAuth;
    private FirebaseUser loggedInUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_account);

        bindViews();
        setupFirebase();

        displayUserEmail();

        removeBtn.setOnClickListener(v -> confirmDeletion());
    }

    private void bindViews() {
        emailDisplay = findViewById(R.id.tvEmail);
        removeBtn = findViewById(R.id.btnDeleteAccount);
    }

    private void setupFirebase() {
        firebaseAuth = FirebaseAuth.getInstance();
        loggedInUser = firebaseAuth.getCurrentUser();
    }

    private void displayUserEmail() {
        if (loggedInUser != null && loggedInUser.getEmail() != null) {
            emailDisplay.setText("Signed in as: " + loggedInUser.getEmail());
        }
    }

    private void confirmDeletion() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Remove Account")
                .setMessage("Do you really want to remove your account? This cannot be undone.")
                .setPositiveButton("Remove", (dialog, which) -> performAccountDeletion())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void performAccountDeletion() {
        if (loggedInUser != null) {
            loggedInUser.delete()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Your account has been removed", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        } else if (task.getException() != null) {
                            Toast.makeText(this, "Deletion failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }
}
