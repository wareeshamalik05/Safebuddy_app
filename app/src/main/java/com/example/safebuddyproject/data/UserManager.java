package com.example.safebuddyproject.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import com.example.safebuddyproject.data.model.EmergencyContact;
import com.example.safebuddyproject.data.model.UserProfile;

import java.util.ArrayList;
import java.util.List;

public class UserManager {

    private static final String PREF_NAME = "SafeBuddyUserPrefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_LOGGED_IN_EMAIL = "logged_in_email";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static boolean registerUser(Context context, UserProfile profile) {
        if (profile == null || profile.getEmail() == null || profile.getEmail().trim().isEmpty()) {
            return false;
        }

        String emailKey = profile.getEmail().trim().toLowerCase();
        SharedPreferences prefs = getPrefs(context);

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user_" + emailKey + "_name", profile.getFullName());
        editor.putString("user_" + emailKey + "_email", profile.getEmail().trim());
        if (profile.getPassword() != null && !profile.getPassword().isEmpty()) {
            editor.putString("user_" + emailKey + "_password", profile.getPassword());
        }
        editor.putString("user_" + emailKey + "_guardian", profile.getGuardianName());
        editor.putString("user_" + emailKey + "_sos", profile.getSosContact());
        editor.apply();

        return true;
    }

    public static boolean isEmailRegistered(Context context, String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailKey = email.trim().toLowerCase();
        SharedPreferences prefs = getPrefs(context);
        return prefs.contains("user_" + emailKey + "_password");
    }

    public static boolean validateLogin(Context context, String email, String password) {
        if (email == null || password == null) {
            return false;
        }
        String emailKey = email.trim().toLowerCase();
        SharedPreferences prefs = getPrefs(context);

        String savedPassword = prefs.getString("user_" + emailKey + "_password", null);
        if (savedPassword != null && savedPassword.equals(password)) {
            setLoggedInSession(context, emailKey, true);
            return true;
        }
        return false;
    }

    public static void setLoggedInSession(Context context, String email, boolean isLoggedIn) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        if (isLoggedIn && email != null) {
            editor.putString(KEY_LOGGED_IN_EMAIL, email.trim().toLowerCase());
        } else {
            editor.remove(KEY_LOGGED_IN_EMAIL);
        }
        editor.apply();
    }

    public static boolean isLoggedIn(Context context) {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public static void logout(Context context) {
        setLoggedInSession(context, null, false);
    }

    public static UserProfile getLoggedInUserProfile(Context context) {
        SharedPreferences prefs = getPrefs(context);
        String emailKey = prefs.getString(KEY_LOGGED_IN_EMAIL, null);
        if (emailKey == null) {
            return null;
        }

        String name = prefs.getString("user_" + emailKey + "_name", "User");
        String email = prefs.getString("user_" + emailKey + "_email", emailKey);
        String password = prefs.getString("user_" + emailKey + "_password", "");
        String guardian = prefs.getString("user_" + emailKey + "_guardian", "");
        String sos = prefs.getString("user_" + emailKey + "_sos", "");

        return new UserProfile(name, email, password, guardian, sos);
    }

    public static boolean updatePasswordForLoggedInUser(Context context, String newPassword) {
        SharedPreferences prefs = getPrefs(context);
        String emailKey = prefs.getString(KEY_LOGGED_IN_EMAIL, null);
        if (emailKey == null) {
            return false;
        }
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user_" + emailKey + "_password", newPassword);
        editor.apply();
        return true;
    }

    public static List<EmergencyContact> getEmergencyContacts(Context context) {
        SharedPreferences prefs = getPrefs(context);
        String emailKey = prefs.getString(KEY_LOGGED_IN_EMAIL, "default_user");
        int count = prefs.getInt("contacts_count_" + emailKey, -1);
        List<EmergencyContact> contacts = new ArrayList<>();
        if (count == -1) {
            UserProfile profile = getLoggedInUserProfile(context);
            if (profile != null && profile.getGuardianName() != null && !profile.getGuardianName().isEmpty()) {
                contacts.add(new EmergencyContact("1", profile.getGuardianName(), "Guardian", profile.getSosContact()));
            }
            saveEmergencyContacts(context, contacts);
        } else {
            for (int i = 0; i < count; i++) {
                String id = prefs.getString("contact_" + emailKey + "_" + i + "_id", String.valueOf(i));
                String name = prefs.getString("contact_" + emailKey + "_" + i + "_name", "");
                String relation = prefs.getString("contact_" + emailKey + "_" + i + "_relation", "");
                String phone = prefs.getString("contact_" + emailKey + "_" + i + "_phone", "");
                contacts.add(new EmergencyContact(id, name, relation, phone));
            }
        }
        return contacts;
    }

    public static void saveEmergencyContacts(Context context, List<EmergencyContact> contacts) {
        SharedPreferences prefs = getPrefs(context);
        String emailKey = prefs.getString(KEY_LOGGED_IN_EMAIL, "default_user");
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("contacts_count_" + emailKey, contacts.size());
        for (int i = 0; i < contacts.size(); i++) {
            EmergencyContact c = contacts.get(i);
            editor.putString("contact_" + emailKey + "_" + i + "_id", c.getId());
            editor.putString("contact_" + emailKey + "_" + i + "_name", c.getName());
            editor.putString("contact_" + emailKey + "_" + i + "_relation", c.getRelationship());
            editor.putString("contact_" + emailKey + "_" + i + "_phone", c.getPhoneNumber());
        }
        editor.apply();
    }

    public static boolean isInternetAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            Network network = cm.getActiveNetwork();
            if (network != null) {
                NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
                return capabilities != null && (
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                );
            }
        }
        return false;
    }

    public static void saveOfflineSosRecord(Context context, String location, String timestamp) {
        SharedPreferences prefs = getPrefs(context);
        String emailKey = prefs.getString(KEY_LOGGED_IN_EMAIL, "default_user");
        int offlineCount = prefs.getInt("offline_sos_count_" + emailKey, 0);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("offline_sos_" + emailKey + "_" + offlineCount + "_loc", location);
        editor.putString("offline_sos_" + emailKey + "_" + offlineCount + "_time", timestamp);
        editor.putInt("offline_sos_count_" + emailKey, offlineCount + 1);
        editor.apply();
    }
}
