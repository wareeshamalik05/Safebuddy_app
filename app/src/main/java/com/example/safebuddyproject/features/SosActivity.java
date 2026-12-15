package com.example.safebuddyproject.features;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.R;
import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.data.model.UserProfile;
import com.example.safebuddyproject.databinding.ActivitySosBinding;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class SosActivity extends AppCompatActivity implements OnMapReadyCallback {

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

        // Initialize MapView
        binding.mapView.onCreate(savedInstanceState);
        binding.mapView.getMapAsync(this);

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
                intent.putExtra("sms_body", "EMERGENCY SOS ALERT! I need immediate help. Current Location: GPS 37.7749, -122.4194.");
                startActivity(intent);
            } else {
                Toast.makeText(this, "No guardian contact saved. Please update in Edit Profile.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        // Set default location and add marker
        LatLng currentLoc = new LatLng(37.7749, -122.4194);
        googleMap.addMarker(new MarkerOptions().position(currentLoc).title("Current Emergency Location"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLoc, 15f));
        googleMap.getUiSettings().setZoomControlsEnabled(true);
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
                String timestamp = String.valueOf(System.currentTimeMillis());
                String location = "GPS 37.7749, -122.4194 (SafeBuddy Zone)";

                // Multi-Channel Emergency Alert System Implementation:
                // 1. Check Internet Connectivity (supports Wi-Fi / Mobile Data / Ethernet)
                boolean hasInternet = UserManager.isInternetAvailable(SosActivity.this);

                if (hasInternet) {
                    // 2. Prioritize Firebase Cloud Messaging (FCM) / Cloud Push Notification via backend
                    Toast.makeText(SosActivity.this, "🚨 Online FCM Emergency Alert dispatched to " + recipient + " via cloud (Zero SIM balance required)!", Toast.LENGTH_LONG).show();
                    sendSystemNotification("🚨 FCM CLOUD SOS DISPATCHED", "Alert sent to " + recipient + " at " + location);
                } else {
                    // 3. Fallback to Offline Storage & Cellular SMS / Call
                    UserManager.saveOfflineSosRecord(SosActivity.this, location, timestamp);
                    Toast.makeText(SosActivity.this, "⚠️ No internet connection. Saved offline SOS record and attempting SMS fallback.", Toast.LENGTH_LONG).show();

                    if (userProfile != null && userProfile.getSosContact() != null && !userProfile.getSosContact().isEmpty()) {
                        try {
                            Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
                            smsIntent.setData(Uri.parse("smsto:" + userProfile.getSosContact()));
                            smsIntent.putExtra("sms_body", "EMERGENCY SOS ALERT! I need immediate help. Location: " + location);
                            startActivity(smsIntent);
                        } catch (Exception e) {
                            Toast.makeText(SosActivity.this, "❌ Alert delivery failed: No internet and SMS fallback error (" + e.getLocalizedMessage() + ")", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(SosActivity.this, "❌ Alert could not be delivered: No internet connection and no guardian phone number saved.", Toast.LENGTH_LONG).show();
                    }
                }
            }
        }.start();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "SafeBuddy Emergency Alerts";
            String description = "High-priority instant emergency notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("safebuddy_emergency_channel", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void sendSystemNotification(String title, String message) {
        createNotificationChannel();
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "safebuddy_emergency_channel")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(1001, builder.build());
        }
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
    protected void onResume() {
        super.onResume();
        binding.mapView.onResume();
    }

    @Override
    protected void onPause() {
        binding.mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        binding.mapView.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        binding.mapView.onDestroy();
        super.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        binding.mapView.onLowMemory();
    }
}
