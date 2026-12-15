package com.example.safebuddyproject.features;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.data.SafetyApiService;
import com.example.safebuddyproject.databinding.ActivitySafetyTipsBinding;

import org.json.JSONObject;

public class SafetyTipsActivity extends AppCompatActivity {

    private ActivitySafetyTipsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivitySafetyTipsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnBackToDashboard.setOnClickListener(v -> finish());

        // Card Click Listeners for the 6 interactive safety categories
        binding.cardPersonalSafety.setOnClickListener(v -> showTipDetailDialog(
                "🚶 Personal Safety in Public",
                "• Stay aware of your surroundings; avoid looking at your phone while walking alone at night.\n\n" +
                        "• Keep emergency contacts on speed dial or use SafeBuddy's 1-Tap SOS.\n\n" +
                        "• Trust your instincts — if a situation feels unsafe, move into a well-lit public area immediately."
        ));

        binding.cardHomeProtection.setOnClickListener(v -> showTipDetailDialog(
                "🏠 Home & Kids Protection",
                "• Teach children their guardian's full name, home address, and emergency phone number.\n\n" +
                        "• Establish a family safe word for unexpected pickups.\n\n" +
                        "• Always lock all doors and windows, even when popping out for a short errand."
        ));

        binding.cardRoadSafety.setOnClickListener(v -> showTipDetailDialog(
                "🚗 Road & Vehicle Safety",
                "• Always wear your seatbelt and ensure child safety locks are enabled.\n\n" +
                        "• In case of a vehicle breakdown, pull over to the shoulder, turn on hazard lights, and stay inside with doors locked.\n\n" +
                        "• If involved in an accident, use SafeBuddy's 'Report Accident' tool immediately."
        ));

        binding.cardMedicalFirstAid.setOnClickListener(v -> showTipDetailDialog(
                "🩹 Medical & First Aid",
                "• Keep a first-aid kit accessible at home and in your vehicle at all times.\n\n" +
                        "• Perform CPR or basic bleeding control only if trained while waiting for paramedics.\n\n" +
                        "• Stay calm and speak clearly when providing location details to emergency dispatchers."
        ));

        binding.cardOnlineSafety.setOnClickListener(v -> showTipDetailDialog(
                "💻 Online Safety",
                "• Never share passwords or personal information with strangers online.\n\n" +
                        "• Avoid suspicious links and unverified file downloads.\n\n" +
                        "• Use strong passwords and tell a trusted adult about suspicious online interactions."
        ));

        binding.cardEmergencyPrep.setOnClickListener(v -> showTipDetailDialog(
                "🎒 Emergency Preparedness",
                "• Know your emergency contacts and guardian phone numbers by heart.\n\n" +
                        "• Keep essential emergency supplies and a flashlight accessible.\n\n" +
                        "• Learn how to use SafeBuddy's SOS alert feature quickly."
        ));

        binding.btnFetchApiAlerts.setOnClickListener(v -> {
            binding.tvApiResult.setText("Connecting to Web Service API...");
            SafetyApiService.fetchOnlineSafetyAlerts("https://jsonplaceholder.typicode.com/posts/1", new SafetyApiService.ApiCallback() {
                @Override
                public void onSuccess(String responseData) {
                    String formatted;
                    try {
                        JSONObject obj = new JSONObject(responseData);
                        String title = obj.optString("title", "Safety Update");
                        String body = obj.optString("body", responseData);
                        formatted = "📢 Live Safety Advisory:\n" + title.toUpperCase() + "\n\n" + body + "\n\n[Status: Synced successfully via REST API]";
                    } catch (Exception e) {
                        formatted = "✅ REST API Response:\n" + responseData;
                    }
                    binding.tvApiResult.setText(formatted);
                    Toast.makeText(SafetyTipsActivity.this, "Live Safety Bulletin Synced!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String errorMessage) {
                    binding.tvApiResult.setText("❌ API Error: " + errorMessage + "\n(Check internet connection or test endpoint)");
                    Toast.makeText(SafetyTipsActivity.this, "API Error: " + errorMessage, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showTipDetailDialog(String title, String content) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(content)
                .setPositiveButton("Got It!", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
