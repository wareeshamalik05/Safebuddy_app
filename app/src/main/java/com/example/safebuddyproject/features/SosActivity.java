package com.example.safebuddyproject.features;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.data.ReportStore;
import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.data.model.EmergencyContact;
import com.example.safebuddyproject.data.model.UserProfile;
import com.example.safebuddyproject.databinding.ActivitySosBinding;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;
import java.util.Locale;

/**
 * SOS screen: 5-second cancellable countdown, real GPS location (no Google Maps key needed),
 * then opens an SMS to ALL emergency contacts with the location link.
 */
public class SosActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int REQ_LOCATION = 101;

    private ActivitySosBinding binding;
    private CountDownTimer countDownTimer;
    private boolean isSosActive = false;
    private UserProfile userProfile;

    // Last known GPS position (hasLocation = false until we get one)
    private boolean hasLocation = false;
    private double latitude;
    private double longitude;
    private GoogleMap googleMapInstance;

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

        // Load guardian info saved at registration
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

        // Location: fetch now, and again whenever the status text is tapped
        fetchLocation();
        binding.tvLocationStatus.setOnClickListener(v -> fetchLocation());

        binding.btnOpenMap.setOnClickListener(v -> openInMaps());

        binding.btnTriggerSos.setOnClickListener(v -> {
            if (!isSosActive) {
                startSosCountdown();
            }
        });

        binding.btnCancelSos.setOnClickListener(v -> cancelSosCountdown());

        // Call guardian (opens the dialer; the user presses call)
        binding.btnCallGuardian.setOnClickListener(v -> {
            if (userProfile != null && userProfile.getSosContact() != null && !userProfile.getSosContact().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + userProfile.getSosContact()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "No guardian phone number saved. Please update in Edit Profile.", Toast.LENGTH_SHORT).show();
            }
        });

        // SMS guardian only
        binding.btnSmsGuardian.setOnClickListener(v -> {
            if (userProfile != null && userProfile.getSosContact() != null && !userProfile.getSosContact().isEmpty()) {
                openSmsComposer(userProfile.getSosContact());
            } else {
                Toast.makeText(this, "No guardian contact saved. Please update in Edit Profile.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ---------------------------------------------------------------- location

    private void fetchLocation() {
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        if (!fine && !coarse) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQ_LOCATION);
            return;
        }

        LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        Location best = null;
        try {
            if (lm != null) {
                for (String provider : lm.getProviders(true)) {
                    Location l = lm.getLastKnownLocation(provider);
                    if (l != null && (best == null || l.getAccuracy() < best.getAccuracy())) {
                        best = l;
                    }
                }
            }
        } catch (SecurityException e) {
            best = null;
        }

        if (best != null) {
            hasLocation = true;
            latitude = best.getLatitude();
            longitude = best.getLongitude();
            binding.tvLocationStatus.setText(String.format(Locale.US,
                    "GPS fixed: %.5f, %.5f (tap to refresh)", latitude, longitude));
            updateMapLocation();
        } else {
            hasLocation = false;
            binding.tvLocationStatus.setText("No GPS fix yet. Turn on Location and tap here to retry.");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            boolean granted = false;
            for (int r : grantResults) {
                if (r == PackageManager.PERMISSION_GRANTED) granted = true;
            }
            if (granted) {
                fetchLocation();
            } else {
                binding.tvLocationStatus.setText("Location permission denied. Alerts will be sent without GPS.");
            }
        }
    }

    private String locationLink() {
        if (!hasLocation) {
            return "Location unavailable";
        }
        return String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", latitude, longitude);
    }

    private void openInMaps() {
        if (!hasLocation) {
            Toast.makeText(this, "No GPS fix yet. Tap the location status to retry.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(locationLink()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No app found to open maps.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        googleMapInstance = googleMap;
        updateMapLocation();
        googleMap.getUiSettings().setZoomControlsEnabled(true);
    }

    private void updateMapLocation() {
        if (googleMapInstance != null) {
            LatLng currentLoc = hasLocation ? new LatLng(latitude, longitude) : new LatLng(37.7749, -122.4194);
            googleMapInstance.clear();
            googleMapInstance.addMarker(new MarkerOptions().position(currentLoc).title("Current Emergency Location"));
            googleMapInstance.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLoc, 15f));
        }
    }

    // --------------------------------------------------------------------- SMS

    private String buildSosMessage() {
        String who = (userProfile != null && userProfile.getFullName() != null) ? userProfile.getFullName() : "A SafeBuddy user";
        return "EMERGENCY SOS from " + who + "! I need immediate help. My location: " + locationLink();
    }

    private void openSmsComposer(String numbers) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + Uri.encode(numbers, ";,+")));
        intent.putExtra("sms_body", buildSosMessage());
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No SMS app found on this device.", Toast.LENGTH_LONG).show();
        }
    }

    /** All saved emergency contacts, joined with ';' so one SMS goes to everyone. */
    private String allContactNumbers() {
        StringBuilder sb = new StringBuilder();
        List<EmergencyContact> contacts = UserManager.getEmergencyContacts(this);
        for (EmergencyContact c : contacts) {
            if (c.getPhoneNumber() != null && !c.getPhoneNumber().trim().isEmpty()) {
                if (sb.length() > 0) sb.append(";");
                sb.append(c.getPhoneNumber().trim());
            }
        }
        if (sb.length() == 0 && userProfile != null && userProfile.getSosContact() != null) {
            sb.append(userProfile.getSosContact());
        }
        return sb.toString();
    }

    // --------------------------------------------------------------- countdown

    private void startSosCountdown() {
        isSosActive = true;
        binding.btnCancelSos.setVisibility(View.VISIBLE);
        binding.btnTriggerSos.setEnabled(false);
        fetchLocation(); // refresh GPS just before sending

        countDownTimer = new CountDownTimer(5000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsLeft = (millisUntilFinished / 1000) + 1;
                binding.tvSosTimer.setText("🚨 ALERT SENDING IN " + secondsLeft + "s...");
            }

            @Override
            public void onFinish() {
                binding.tvSosTimer.setText("🚨 SOS ALERT SENT TO YOUR CONTACTS!");
                binding.btnCancelSos.setVisibility(View.GONE);
                binding.btnTriggerSos.setEnabled(true);
                isSosActive = false;

                // Keep a record of the alert
                ReportStore.add(SosActivity.this, "SOS Alert", "Critical", locationLink(),
                        "SOS triggered from the SOS screen.");

                String numbers = allContactNumbers();
                if (numbers.isEmpty()) {
                    Toast.makeText(SosActivity.this, "No emergency contacts saved. Add one on the dashboard.", Toast.LENGTH_LONG).show();
                } else {
                    openSmsComposer(numbers);
                }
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
    protected void onResume() {
        super.onResume();
        fetchLocation();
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
