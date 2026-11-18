package com.example.safebuddyproject.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.DashboardActivity;
import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.data.model.UserProfile;
import com.example.safebuddyproject.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // If user is already logged in, redirect directly to DashboardActivity
        if (UserManager.isLoggedIn(this)) {
            Intent intent = new Intent(RegisterActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);

        ActivityRegisterBinding binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnRegister.setOnClickListener(v -> performRegistration(binding));

        binding.tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void performRegistration(ActivityRegisterBinding binding) {
        String fullName = binding.etFullName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString();
        String confirmPassword = binding.etConfirmPassword.getText().toString();
        String guardianName = binding.etGuardianName.getText().toString().trim();
        String sosContact = binding.etSosContact.getText().toString().trim();

        if (fullName.isEmpty()) {
            binding.etFullName.setError("Full name is required");
            binding.etFullName.requestFocus();
            return;
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Enter a valid email address");
            binding.etEmail.requestFocus();
            return;
        }

        if (password.length() < 6) {
            binding.etPassword.setError("Password must be at least 6 characters");
            binding.etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            binding.etConfirmPassword.setError("Passwords do not match");
            binding.etConfirmPassword.requestFocus();
            return;
        }

        if (guardianName.isEmpty()) {
            binding.etGuardianName.setError("Guardian name is required");
            binding.etGuardianName.requestFocus();
            return;
        }

        if (sosContact.isEmpty()) {
            binding.etSosContact.setError("SOS emergency contact number is required");
            binding.etSosContact.requestFocus();
            return;
        }

        if (UserManager.isEmailRegistered(this, email)) {
            Toast.makeText(this, "An account with this email already exists! Please log in.", Toast.LENGTH_LONG).show();
            return;
        }

        UserProfile profile = new UserProfile(fullName, email, password, guardianName, sosContact);
        boolean saved = UserManager.registerUser(this, profile);

        if (saved) {
            UserManager.setLoggedInSession(this, email, true);
            Toast.makeText(this, "Account created successfully! Welcome " + fullName, Toast.LENGTH_LONG).show();

            Intent intent = new Intent(RegisterActivity.this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to create account. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
