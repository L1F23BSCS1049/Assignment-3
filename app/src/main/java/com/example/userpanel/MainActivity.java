package com.example.userpanel;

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

public class MainActivity extends AppCompatActivity {

    private EditText inputName, inputEmail, inputPassword;
    private MaterialButton btnSignUp;
    private TextView tvAlreadyAccount;

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainLayout), (v, insets) -> {
            Insets systemInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemInsets.left, systemInsets.top, systemInsets.right, systemInsets.bottom);
            return insets;
        });

        initializeViews();
        firebaseAuth = FirebaseAuth.getInstance();

        tvAlreadyAccount.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, Login.class))
        );

        btnSignUp.setOnClickListener(v -> registerUser());
    }

    private void initializeViews() {
        inputName = findViewById(R.id.ename);
        inputEmail = findViewById(R.id.email);
        inputPassword = findViewById(R.id.pass);
        btnSignUp = findViewById(R.id.button_signup);
        tvAlreadyAccount = findViewById(R.id.already);
    }

    private void registerUser() {
        String name = inputName.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        if (!validateInput(name, email, password)) return;

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(MainActivity.this, Login.class));
                        finish();
                    } else {
                        Toast.makeText(MainActivity.this,
                                task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validateInput(String name, String email, String password) {
        if (TextUtils.isEmpty(name)) {
            inputName.setError("Enter your name");
            inputName.requestFocus();
            return false;
        }
        if (name.length() < 3) {
            inputName.setError("Name too short");
            inputName.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            inputEmail.setError("Email required");
            inputEmail.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError("Enter a valid email");
            inputEmail.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            inputPassword.setError("Password required");
            inputPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            inputPassword.setError("Password must be 6+ characters");
            inputPassword.requestFocus();
            return false;
        }

        return true;
    }
}
