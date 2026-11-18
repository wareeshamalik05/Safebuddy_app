package com.example.safebuddyproject.features;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.data.model.UserProfile;
import com.example.safebuddyproject.databinding.ActivitySosBinding;

public class SosActivity extends AppCompatActivity {

    private ActivitySosBinding binding;
    private CountDownTimer countDownTimer;
    private boolean isSosActive = false;
    private UserProfile userProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivitySosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Load Guardian Info
        userProfile = UserManager.getLoggedInUserProfile(this);
        if (userProfile != null) {
            String name = userProfile.getGuardianName() != null && !userProfile.getGuardianName().isEmpty()
                    ? userProfile.getGuardianName() : "Not specified";
            String phone = userProfile.getSosContact() != null && !userProfile.getSosContact().isEmpty()
                    ? userProfile.getSosContact() : "Not specified";

            binding.tvGuardianName.setText("Guardian: " + name);
            binding.tvGuardianPhone.setText("Phone: " + phone);
        } else {
            binding.tvGuardianName.setText("Guardian: None saved");
            binding.tvGuardianPhone.setText("Phone: None saved");
        }

        // Trigger SOS Timer
        binding.btnTriggerSos.setOnClickListener(v -> {
            if (!isSosActive) {
                startSosCountdown();
            }
        });

        // Cancel SOS Countdown
        binding.btnCancelSos.setOnClickListener(v -> cancelSosCountdown());

        // Call Guardian
        binding.btnCallGuardian.setOnClickListener(v -> {
            if (userProfile != null && userProfile.getSosContact() != null && !userProfile.getSosContact().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + userProfile.getSosContact()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "No guardian phone number saved. Please update in Edit Profile.", Toast.LENGTH_SHORT).show();
            }
        });

        // SMS Guardian
        binding.btnSmsGuardian.setOnClickListener(v -> {
            if (userProfile != null && userProfile.getSosContact() != null && !userProfile.getSosContact().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("smsto:" + userProfile.getSosContact()));
                intent.putExtra("sms_body", "EMERGENCY SOS ALERT! I need immediate help. Current Location: GPS 123 Safe St.");
                startActivity(intent);
            } else {
                Toast.makeText(this, "No guardian contact saved. Please update in Edit Profile.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startSosCountdown() {
        isSosActive = true;
        binding.btnCancelSos.setVisibility(View.VISIBLE);
        binding.btnTriggerSos.setEnabled(false);

        countDownTimer = new CountDownTimer(5000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsLeft = (millisUntilFinished / 1000) + 1;
                binding.tvSosTimer.setText("🚨 ALERT SENDING IN " + secondsLeft + "s...");
            }

            @Override
            public void onFinish() {
                binding.tvSosTimer.setText("🚨 SOS ALERT BROADCASTED!");
                binding.btnCancelSos.setVisibility(View.GONE);
                binding.btnTriggerSos.setEnabled(true);
                isSosActive = false;

                String recipient = (userProfile != null && userProfile.getGuardianName() != null)
                        ? userProfile.getGuardianName() : "Guardian & Emergency Services";
                Toast.makeText(SosActivity.this, "🚨 SOS Emergency alert sent to " + recipient + "!", Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    private void cancelSosCountdown() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isSosActive = false;
        binding.tvSosTimer.setText("Press button to send SOS");
        binding.btnCancelSos.setVisibility(View.GONE);
        binding.btnTriggerSos.setEnabled(true);
        Toast.makeText(this, "Emergency SOS alert canceled.", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        super.onDestroy();
    }
}
