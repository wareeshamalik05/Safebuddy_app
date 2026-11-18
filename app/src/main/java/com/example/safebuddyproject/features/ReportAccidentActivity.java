package com.example.safebuddyproject.features;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.databinding.ActivityReportAccidentBinding;

public class ReportAccidentActivity extends AppCompatActivity {

    private ActivityReportAccidentBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityReportAccidentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup Accident Types Spinner
        String[] accidentTypes = {
                "Vehicle / Road Accident",
                "Medical Emergency",
                "Fire Outbreak",
                "Crime / Physical Assault",
                "Child / Kid Safety Incident",
                "Other Emergency"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, accidentTypes);
        binding.spinnerAccidentType.setAdapter(adapter);

        // Submit Button Click
        binding.btnSubmitReport.setOnClickListener(v -> submitReport());
    }

    private void submitReport() {
        String accidentType = binding.spinnerAccidentType.getSelectedItem().toString();
        String location = binding.etAccidentLocation.getText().toString().trim();
        String details = binding.etAccidentDetails.getText().toString().trim();

        int selectedSeverityId = binding.rgSeverity.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedSeverityId);
        String severity = selectedRadioButton != null ? selectedRadioButton.getText().toString() : "Medium";

        if (location.isEmpty()) {
            binding.etAccidentLocation.setError("Please enter the accident location");
            binding.etAccidentLocation.requestFocus();
            return;
        }

        if (details.isEmpty()) {
            binding.etAccidentDetails.setError("Please describe the incident");
            binding.etAccidentDetails.requestFocus();
            return;
        }

        String confirmationMsg = "📋 Accident Report Submitted!\nType: " + accidentType +
                "\nSeverity: " + severity +
                "\nLocation: " + location;

        Toast.makeText(this, confirmationMsg, Toast.LENGTH_LONG).show();
        finish();
    }
}
