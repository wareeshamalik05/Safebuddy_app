package com.example.safebuddyproject.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.safebuddyproject.data.model.UserProfile;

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
        editor.putString("user_" + emailKey + "_password", profile.getPassword());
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
        String guardian = prefs.getString("user_" + emailKey + "_guardian", "");
        String sos = prefs.getString("user_" + emailKey + "_sos", "");

        return new UserProfile(name, email, "", guardian, sos);
    }
}
