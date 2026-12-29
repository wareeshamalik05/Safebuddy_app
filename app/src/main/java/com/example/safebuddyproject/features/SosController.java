package com.example.safebuddyproject.features;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.telephony.SmsManager;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.safebuddyproject.data.ReportStore;
import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.data.model.EmergencyContact;
import com.example.safebuddyproject.data.model.UserProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SosController {

    private static boolean isSosProcessing = false;

    public static void triggerSos(Context context) {
        if (isSosProcessing) {
            Toast.makeText(context, "⚠️ Emergency alert already in progress...", Toast.LENGTH_SHORT).show();
            return;
        }

        isSosProcessing = true;

        // Reset processing flag after 6 seconds to prevent permanent locking
        new Handler(Looper.getMainLooper()).postDelayed(() -> isSosProcessing = false, 6000);

        // 1. Validate emergency contacts
        List<String> numbers = getContactNumberList(context);
        if (numbers.isEmpty()) {
            Toast.makeText(context, "❌ No emergency contacts saved. Please add a contact on the dashboard.", Toast.LENGTH_LONG).show();
            isSosProcessing = false;
            return;
        }

        Toast.makeText(context, "🚨 One-Tap SOS Triggered! Automatically sending SMS and placing call...", Toast.LENGTH_SHORT).show();

        // 2. Fetch location quickly (non-blocking)
        String locationLink = fetchQuickLocation(context);

        // 3. Log to ReportStore
        try {
            ReportStore.add(context, "One-Tap SOS Alert", "Critical", locationLink, "Triggered directly from Dashboard.");
        } catch (Exception ignored) {}

        // 4. Trigger Automatic SMS
        dispatchSms(context, numbers, locationLink);

        // 5. Initiate Automatic Direct Call (Intent.ACTION_CALL without opening dialer dialog)
        dispatchCall(context, numbers.get(0));
    }

    private static List<String> getContactNumberList(Context context) {
        List<String> numbers = new ArrayList<>();
        UserProfile profile = UserManager.getLoggedInUserProfile(context);
        List<EmergencyContact> contacts = UserManager.getEmergencyContacts(context);

        if (contacts != null) {
            for (EmergencyContact c : contacts) {
                if (c.getPhoneNumber() != null && !c.getPhoneNumber().trim().isEmpty()) {
                    numbers.add(c.getPhoneNumber().trim());
                }
            }
        }
        if (numbers.isEmpty() && profile != null && profile.getSosContact() != null && !profile.getSosContact().trim().isEmpty()) {
            numbers.add(profile.getSosContact().trim());
        }
        return numbers;
    }

    private static String fetchQuickLocation(Context context) {
        try {
            boolean fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            boolean coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            if (!fine && !coarse) {
                return "Location permission not granted";
            }

            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            Location best = null;
            if (lm != null) {
                for (String provider : lm.getProviders(true)) {
                    Location l = lm.getLastKnownLocation(provider);
                    if (l != null && (best == null || l.getAccuracy() < best.getAccuracy())) {
                        best = l;
                    }
                }
            }

            if (best != null) {
                return String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", best.getLatitude(), best.getLongitude());
            }
        } catch (Exception ignored) {}
        return "Location unavailable";
    }

    private static void dispatchSms(Context context, List<String> numbers, String locationLink) {
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                UserProfile profile = UserManager.getLoggedInUserProfile(context);
                String who = (profile != null && profile.getFullName() != null) ? profile.getFullName() : "A SafeBuddy user";
                String message = "EMERGENCY SOS from " + who + "! I need immediate help. My location: " + locationLink;

                SmsManager sms = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        ? context.getSystemService(SmsManager.class) : SmsManager.getDefault();

                int sentCount = 0;
                for (String number : numbers) {
                    try {
                        ArrayList<String> parts = sms.divideMessage(message);
                        sms.sendMultipartTextMessage(number, null, parts, null, null);
                        sentCount++;
                    } catch (Exception ignored) {}
                }
                if (sentCount > 0) {
                    Toast.makeText(context, "🚨 Automatic SMS sent to " + sentCount + " contact(s).", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(context, "SMS dispatch error: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private static void dispatchCall(Context context, String primaryNumber) {
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(primaryNumber)));
                callIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(callIntent);
                Toast.makeText(context, "📞 Automatically placing emergency call to " + primaryNumber, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "⚠️ CALL_PHONE permission not granted. Please grant permission in settings for automatic calling.", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(context, "Call error: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
