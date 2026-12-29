package com.example.safebuddyproject.features;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.telephony.SmsManager;
import android.text.TextUtils;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * SOS screen: 5-second cancellable countdown, real GPS location,
 * automatic SMS dispatch to all contacts, and direct automatic call using Intent.ACTION_CALL.
 */
public class SosActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int REQ_LOCATION = 101;
    private static final int REQ_SOS_PERMS = 102;

    private ActivitySosBinding binding;
    private CountDownTimer countDownTimer;
    private boolean isSosActive = false;
    private UserProfile userProfile;

    // Last known GPS position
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

        // Initialize MapView safely
        try {
            binding.mapView.onCreate(savedInstanceState);
            binding.mapView.getMapAsync(this);
        } catch (Exception e) {
            if (binding.mapView != null) {
                binding.mapView.setVisibility(View.GONE);
            }
        }

        // Load guardian info saved at registration
        loadGuardianInfo();

        // Request permissions early so user is prepared
        requestSosPermissionsIfNeeded();

        // Location: fetch now, and again whenever the status text is tapped
        fetchLocation();
        binding.tvLocationStatus.setOnClickListener(v -> fetchLocation());

        if (binding.btnOpenMap != null) {
            binding.btnOpenMap.setOnClickListener(v -> openInMaps());
        }

        binding.btnTriggerSos.setOnClickListener(v -> {
            if (!isSosActive) {
                startSosCountdown();
            }
        });

        binding.btnCancelSos.setOnClickListener(v -> cancelSosCountdown());

        // Call guardian (automatic call using ACTION_CALL if permitted, fallback to DIAL)
        binding.btnCallGuardian.setOnClickListener(v -> {
            String phone = getValidSosContactNumber();
            if (phone != null && !phone.isEmpty()) {
                try {
                    if (hasPermission(Manifest.permission.CALL_PHONE)) {
                        Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(phone)));
                        startActivity(callIntent);
                    } else {
                        requestSosPermissionsIfNeeded();
                        Intent intent = new Intent(Intent.ACTION_DIAL);
                        intent.setData(Uri.parse("tel:" + Uri.encode(phone)));
                        startActivity(intent);
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Could not initiate call: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No guardian phone number saved. Please update in Edit Profile.", Toast.LENGTH_SHORT).show();
            }
        });

        // SMS guardian only
        binding.btnSmsGuardian.setOnClickListener(v -> {
            String phone = getValidSosContactNumber();
            if (phone != null && !phone.isEmpty()) {
                openSmsComposer(phone);
            } else {
                Toast.makeText(this, "No guardian contact saved. Please update in Edit Profile.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadGuardianInfo() {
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
    }

    private String getValidSosContactNumber() {
        if (userProfile != null && userProfile.getSosContact() != null && !userProfile.getSosContact().trim().isEmpty()) {
            return userProfile.getSosContact().trim();
        }
        List<EmergencyContact> contacts = UserManager.getEmergencyContacts(this);
        if (contacts != null && !contacts.isEmpty()) {
            for (EmergencyContact c : contacts) {
                if (c.getPhoneNumber() != null && !c.getPhoneNumber().trim().isEmpty()) {
                    return c.getPhoneNumber().trim();
                }
            }
        }
        return null;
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
            binding.tvLocationStatus.setText("No GPS fix yet. Location optional (SOS will send without GPS).");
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

    private boolean hasPermission(String permission) {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestSosPermissionsIfNeeded() {
        List<String> needed = new ArrayList<>();
        if (!hasPermission(Manifest.permission.SEND_SMS)) {
            needed.add(Manifest.permission.SEND_SMS);
        }
        if (!hasPermission(Manifest.permission.CALL_PHONE)) {
            needed.add(Manifest.permission.CALL_PHONE);
        }
        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (!needed.isEmpty()) {
            try {
                ActivityCompat.requestPermissions(this, needed.toArray(new String[0]), REQ_SOS_PERMS);
            } catch (Exception ignored) {}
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
            try {
                LatLng currentLoc = hasLocation ? new LatLng(latitude, longitude) : new LatLng(37.7749, -122.4194);
                googleMapInstance.clear();
                googleMapInstance.addMarker(new MarkerOptions().position(currentLoc).title("Current Emergency Location"));
                googleMapInstance.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLoc, 15f));
            } catch (Exception ignored) {}
        }
    }

    // --------------------------------------------------------------------- SMS

    private String buildSosMessage() {
        String who = (userProfile != null && userProfile.getFullName() != null) ? userProfile.getFullName() : "A SafeBuddy user";
        return "EMERGENCY SOS from " + who + "! I need immediate help. My location: " + locationLink();
    }

    private void openSmsComposer(String numbers) {
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:" + Uri.encode(numbers, ";,+")));
            intent.putExtra("sms_body", buildSosMessage());
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No SMS app found on this device.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not open SMS composer: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private List<String> allContactNumberList() {
        List<String> numbers = new ArrayList<>();
        List<EmergencyContact> contacts = UserManager.getEmergencyContacts(this);
        for (EmergencyContact c : contacts) {
            if (c.getPhoneNumber() != null && !c.getPhoneNumber().trim().isEmpty()) {
                numbers.add(c.getPhoneNumber().trim());
            }
        }
        if (numbers.isEmpty() && userProfile != null && userProfile.getSosContact() != null
                && !userProfile.getSosContact().trim().isEmpty()) {
            numbers.add(userProfile.getSosContact().trim());
        }
        return numbers;
    }

    private int sendSosSmsToAll(List<String> numbers) {
        try {
            SmsManager sms = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    ? getSystemService(SmsManager.class) : SmsManager.getDefault();
            String message = buildSosMessage();
            int sent = 0;
            for (String number : numbers) {
                try {
                    ArrayList<String> parts = sms.divideMessage(message);
                    sms.sendMultipartTextMessage(number, null, parts, null, null);
                    sent++;
                } catch (Exception e) {
                    // Ignore individual failure, continue to others
                }
            }
            return sent;
        } catch (Exception e) {
            return 0;
        }
    }

    private void dispatchSosAlert() {
        List<String> numbers = allContactNumberList();
        if (numbers.isEmpty()) {
            Toast.makeText(this, "No emergency contacts saved. Please add an emergency contact on the dashboard.", Toast.LENGTH_LONG).show();
            binding.btnTriggerSos.setEnabled(true);
            isSosActive = false;
            return;
        }

        // 1. Automatically send SMS to saved contacts
        if (hasPermission(Manifest.permission.SEND_SMS)) {
            try {
                int sent = sendSosSmsToAll(numbers);
                if (sent > 0) {
                    Toast.makeText(this, "🚨 Emergency SMS successfully sent to " + sent + " contact(s).", Toast.LENGTH_LONG).show();
                } else {
                    openSmsComposer(TextUtils.join(";", numbers));
                }
            } catch (Exception e) {
                openSmsComposer(TextUtils.join(";", numbers));
            }
        } else {
            openSmsComposer(TextUtils.join(";", numbers));
        }

        // 2. Automatically initiate phone call using ACTION_CALL (directly calls without dialer screen) to primary contact
        String primaryNumber = numbers.get(0);
        if (primaryNumber != null && !primaryNumber.trim().isEmpty()) {
            try {
                if (hasPermission(Manifest.permission.CALL_PHONE)) {
                    Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(primaryNumber)));
                    startActivity(callIntent);
                    Toast.makeText(this, "📞 Automatically initiating emergency call to " + primaryNumber, Toast.LENGTH_SHORT).show();
                } else {
                    requestSosPermissionsIfNeeded();
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(primaryNumber)));
                    startActivity(dialIntent);
                }
            } catch (Exception e) {
                try {
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(primaryNumber)));
                    startActivity(dialIntent);
                } catch (Exception ignored) {}
            }
        }
    }

    // --------------------------------------------------------------- countdown

    private void startSosCountdown() {
        isSosActive = true;
        binding.btnCancelSos.setVisibility(View.VISIBLE);
        binding.btnTriggerSos.setEnabled(false);
        fetchLocation(); // refresh GPS just before sending
        requestSosPermissionsIfNeeded();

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

                dispatchSosAlert();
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
        loadGuardianInfo();
        fetchLocation();
        try {
            binding.mapView.onResume();
        } catch (Exception ignored) {}
    }

    @Override
    protected void onPause() {
        try {
            binding.mapView.onPause();
        } catch (Exception ignored) {}
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        try {
            binding.mapView.onSaveInstanceState(outState);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        try {
            binding.mapView.onDestroy();
        } catch (Exception ignored) {}
        super.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        try {
            binding.mapView.onLowMemory();
        } catch (Exception ignored) {}
    }
}
