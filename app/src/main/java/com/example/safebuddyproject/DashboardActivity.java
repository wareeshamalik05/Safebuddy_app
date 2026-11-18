package com.example.safebuddyproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.data.model.UserProfile;
import com.example.safebuddyproject.features.EditProfileActivity;
import com.example.safebuddyproject.features.ReportAccidentActivity;
import com.example.safebuddyproject.features.SafetyTipsActivity;
import com.example.safebuddyproject.features.SosActivity;
import com.example.safebuddyproject.ui.login.WelcomeActivity;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        // Standard System Window Insets Configuration
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Fetch logged-in user profile (keeps reference active for session)
        UserProfile userProfile = UserManager.getLoggedInUserProfile(this);

        // Map CardViews & Logout Button
        CardView cardSos = findViewById(R.id.card_sos);
        CardView cardReportAccident = findViewById(R.id.card_report_accident);
        CardView cardSafetyTips = findViewById(R.id.card_safety_tips);
        CardView cardEditProfile = findViewById(R.id.card_edit_profile);
        Button btnLogout = findViewById(R.id.btn_logout);

        // SOS Card -> Open SosActivity
        cardSos.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, SosActivity.class);
            startActivity(intent);
        });

        // Report Accident Card -> Open ReportAccidentActivity
        cardReportAccident.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ReportAccidentActivity.class);
            startActivity(intent);
        });

        // Safety Tips Card -> Open SafetyTipsActivity
        cardSafetyTips.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, SafetyTipsActivity.class);
            startActivity(intent);
        });

        // Edit Profile Card -> Open EditProfileActivity
        cardEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        // Logout: Clears session state and redirects to WelcomeActivity
        btnLogout.setOnClickListener(v -> {
            UserManager.logout(this);
            Toast.makeText(this, "🚪 Logged out of SafeBuddy successfully.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
