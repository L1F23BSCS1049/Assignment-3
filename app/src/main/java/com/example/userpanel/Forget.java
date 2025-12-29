package com.example.userpanel;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class Forget extends AppCompatActivity {

    private EditText inputEmail;
    private MaterialButton btnResetPassword;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forget);

        adjustWindowInsets();

        inputEmail = findViewById(R.id.email);
        btnResetPassword = findViewById(R.id.button_reset);
        firebaseAuth = FirebaseAuth.getInstance();

        btnResetPassword.setOnClickListener(v -> handlePasswordReset());
    }

    private void adjustWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainLayout), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void handlePasswordReset() {
        String emailText = inputEmail.getText().toString().trim();

        if (!validateEmail(emailText)) return;

        firebaseAuth.sendPasswordResetEmail(emailText)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this,
                                "Password reset link sent to your email",
                                Toast.LENGTH_LONG).show();
                        finish(); // return to login
                    } else if (task.getException() != null) {
                        Toast.makeText(this,
                                "Error: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validateEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            inputEmail.setError("Please enter your email");
            inputEmail.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError("Please enter a valid email");
            inputEmail.requestFocus();
            return false;
        }
        return true;
    }
}
