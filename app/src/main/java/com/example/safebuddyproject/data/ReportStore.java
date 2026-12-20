package com.example.safebuddyproject.data;

import android.content.Context;
import android.content.SharedPreferences;

public class ReportStore {
    private static final String PREF_NAME = "SafeBuddyReports";

    public static void add(Context context, String title, String severity, String location, String details) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int count = prefs.getInt("report_count", 0);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("report_" + count + "_title", title);
        editor.putString("report_" + count + "_severity", severity);
        editor.putString("report_" + count + "_location", location);
        editor.putString("report_" + count + "_details", details);
        editor.putString("report_" + count + "_time", String.valueOf(System.currentTimeMillis()));
        editor.putInt("report_count", count + 1);
        editor.apply();
    }
}
