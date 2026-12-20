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

import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.databinding.ActivityForgotPasswordBinding;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        ActivityForgotPasswordBinding binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnSendRecovery.setOnClickListener(v -> {
            String email = binding.etForgotEmail.getText().toString().trim();
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.etForgotEmail.setError("Please enter a valid email address");
                binding.etForgotEmail.requestFocus();
                return;
            }

            if (!UserManager.isEmailRegistered(this, email)) {
                binding.etForgotEmail.setError("This email address is not registered");
                binding.etForgotEmail.requestFocus();
                return;
            }

            Toast.makeText(this, "Recovery instructions verified for " + email, Toast.LENGTH_LONG).show();

            // Navigate to Reset Password Screen
            Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
            finish();
        });

        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }
}
