package com.example.userpanel;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class Login extends AppCompatActivity {

    private EditText inputEmail, inputPassword;
    private MaterialButton btnSignIn;
    private TextView tvForgotPassword, tvCreateAccount;

    private FirebaseAuth auth;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        handleWindowInsets();

        inputEmail = findViewById(R.id.email);
        inputPassword = findViewById(R.id.pass);
        btnSignIn = findViewById(R.id.button_signin);
        tvForgotPassword = findViewById(R.id.Forget);
        tvCreateAccount = findViewById(R.id.CreateNewAcc);

        auth = FirebaseAuth.getInstance();

        tvForgotPassword.setOnClickListener(v -> startActivity(new Intent(this, Forget.class)));
        tvCreateAccount.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));

        btnSignIn.setOnClickListener(v -> performLogin());
    }

    private void handleWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainLayout), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void performLogin() {
        String emailText = inputEmail.getText().toString().trim();
        String passwordText = inputPassword.getText().toString().trim();

        if (!validateInputs(emailText, passwordText)) return;

        auth.signInWithEmailAndPassword(emailText, passwordText)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Successfully logged in", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, Profile.class));
                        finish();
                    } else if (task.getException() != null) {
                        Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validateInputs(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            inputEmail.setError("Email is required");
            inputEmail.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError("Enter a valid email");
            inputEmail.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            inputPassword.setError("Password is required");
            inputPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            inputPassword.setError("Password must be at least 6 characters");
            inputPassword.requestFocus();
            return false;
        }

        return true;
    }
}
