package com.example.librarymanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;

    private Button btnLogin;
    private Button btnRegister;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Initialize Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Check if user is already logged in
        if (mAuth.getCurrentUser() != null) {

            Intent intent = new Intent(
                    MainActivity.this,
                    DashboardActivity.class
            );

            startActivity(intent);
            finish();

            return;
        }

        // Connect XML views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // Login
        btnLogin.setOnClickListener(v -> loginUser());

        // Register
        btnRegister.setOnClickListener(v -> registerUser());
    }

    // =========================================
    // REGISTER USER
    // =========================================

    private void registerUser() {

        String email =
                etEmail.getText()
                        .toString()
                        .trim();

        String password =
                etPassword.getText()
                        .toString()
                        .trim();

        // Email validation
        if (TextUtils.isEmpty(email)) {

            etEmail.setError(
                    "Enter email"
            );

            etEmail.requestFocus();
            return;
        }

        // Password validation
        if (TextUtils.isEmpty(password)) {

            etPassword.setError(
                    "Enter password"
            );

            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {

            etPassword.setError(
                    "Password must be at least 6 characters"
            );

            etPassword.requestFocus();
            return;
        }

        // Create Firebase account
        mAuth.createUserWithEmailAndPassword(
                        email,
                        password
                )
                .addOnCompleteListener(
                        this,
                        task -> {

                            if (task.isSuccessful()) {

                                Toast.makeText(
                                        MainActivity.this,
                                        "Registration successful. You can now login.",
                                        Toast.LENGTH_LONG
                                ).show();

                                // Clear password
                                etPassword.setText("");

                            } else {

                                String errorMessage =
                                        "Registration failed";

                                if (task.getException()
                                        != null) {

                                    errorMessage =
                                            task.getException()
                                                    .getMessage();
                                }

                                Toast.makeText(
                                        MainActivity.this,
                                        errorMessage,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );
    }

    // =========================================
    // LOGIN USER
    // =========================================

    private void loginUser() {

        String email =
                etEmail.getText()
                        .toString()
                        .trim();

        String password =
                etPassword.getText()
                        .toString()
                        .trim();

        // Email validation
        if (TextUtils.isEmpty(email)) {

            etEmail.setError(
                    "Enter email"
            );

            etEmail.requestFocus();
            return;
        }

        // Password validation
        if (TextUtils.isEmpty(password)) {

            etPassword.setError(
                    "Enter password"
            );

            etPassword.requestFocus();
            return;
        }

        // Firebase login
        mAuth.signInWithEmailAndPassword(
                        email,
                        password
                )
                .addOnCompleteListener(
                        this,
                        task -> {

                            if (task.isSuccessful()) {

                                Toast.makeText(
                                        MainActivity.this,
                                        "Login successful",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent intent =
                                        new Intent(
                                                MainActivity.this,
                                                DashboardActivity.class
                                        );

                                startActivity(intent);

                                // Prevent going back
                                // to Login screen
                                finish();

                            } else {

                                String errorMessage =
                                        "Login failed";

                                if (task.getException()
                                        != null) {

                                    errorMessage =
                                            task.getException()
                                                    .getMessage();
                                }

                                Toast.makeText(
                                        MainActivity.this,
                                        errorMessage,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );
    }
}