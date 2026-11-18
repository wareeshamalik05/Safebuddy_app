package com.example.safebuddyproject.features;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.data.model.UserProfile;
import com.example.safebuddyproject.databinding.ActivityEditProfileBinding;

public class EditProfileActivity extends AppCompatActivity {

    private ActivityEditProfileBinding binding;
    private UserProfile currentUserProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Load existing profile data
        currentUserProfile = UserManager.getLoggedInUserProfile(this);
        if (currentUserProfile != null) {
            binding.etEditFullName.setText(currentUserProfile.getFullName());
            binding.etEditEmail.setText(currentUserProfile.getEmail());
            binding.etEditGuardianName.setText(currentUserProfile.getGuardianName());
            binding.etEditSosContact.setText(currentUserProfile.getSosContact());
        }

        binding.btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String fullName = binding.etEditFullName.getText().toString().trim();
        String email = binding.etEditEmail.getText().toString().trim();
        String guardianName = binding.etEditGuardianName.getText().toString().trim();
        String sosContact = binding.etEditSosContact.getText().toString().trim();

        if (fullName.isEmpty()) {
            binding.etEditFullName.setError("Full name cannot be empty");
            binding.etEditFullName.requestFocus();
            return;
        }

        if (guardianName.isEmpty()) {
            binding.etEditGuardianName.setError("Guardian name cannot be empty");
            binding.etEditGuardianName.requestFocus();
            return;
        }

        if (sosContact.isEmpty()) {
            binding.etEditSosContact.setError("SOS contact cannot be empty");
            binding.etEditSosContact.requestFocus();
            return;
        }

        String password = currentUserProfile != null ? currentUserProfile.getPassword() : "";
        UserProfile updatedProfile = new UserProfile(fullName, email, password, guardianName, sosContact);
        boolean saved = UserManager.registerUser(this, updatedProfile);

        if (saved) {
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update profile. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
