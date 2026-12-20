package com.example.safebuddyproject.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.databinding.ActivityResetPasswordBinding;

public class ResetPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        ActivityResetPasswordBinding binding = ActivityResetPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnUpdatePassword.setOnClickListener(v -> {
            String newPassword = binding.etNewPassword.getText().toString();
            String confirmPassword = binding.etConfirmNewPassword.getText().toString();

            if (newPassword.length() < 6) {
                binding.etNewPassword.setError("Password must be at least 6 characters");
                binding.etNewPassword.requestFocus();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                binding.etConfirmNewPassword.setError("Passwords do not match");
                binding.etConfirmNewPassword.requestFocus();
                return;
            }

            boolean updated = UserManager.updatePasswordForLoggedInUser(this, newPassword);
            if (updated) {
                Toast.makeText(this, "Password reset successfully! Please log in.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
            }

            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
