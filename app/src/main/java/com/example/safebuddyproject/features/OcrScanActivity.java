package com.example.safebuddyproject.features;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.R;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class OcrScanActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private TextView tvOcrResult;
    private Uri selectedImageUri;
    private ActivityResultLauncher<String> imagePickerLauncher;
    private TextRecognizer textRecognizer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ocr_scan);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("AI OCR Document Scanner");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        ivPreview = findViewById(R.id.ivPreview);
        tvOcrResult = findViewById(R.id.tvOcrResult);
        Button btnSelectImage = findViewById(R.id.btnSelectImage);
        Button btnScanOcr = findViewById(R.id.btnScanOcr);

        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                selectedImageUri = uri;
                ivPreview.setImageURI(uri);
                tvOcrResult.setText("Image selected. Tap 'Scan AI OCR' to extract text.");
            }
        });

        btnSelectImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        btnScanOcr.setOnClickListener(v -> processOcrImage());
    }

    private void processOcrImage() {
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please choose an image first!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            InputImage image = InputImage.fromFilePath(this, selectedImageUri);
            tvOcrResult.setText("Processing image with Google ML Kit AI...");
            textRecognizer.process(image)
                    .addOnSuccessListener(visionText -> {
                        String resultText = visionText.getText();
                        if (resultText != null && !resultText.trim().isEmpty()) {
                            tvOcrResult.setText(resultText);
                            Toast.makeText(OcrScanActivity.this, "OCR Scan Completed!", Toast.LENGTH_SHORT).show();
                        } else {
                            tvOcrResult.setText("No text detected in the selected image.");
                        }
                    })
                    .addOnFailureListener(e -> {
                        tvOcrResult.setText("OCR Failed: " + e.getLocalizedMessage());
                        Toast.makeText(OcrScanActivity.this, "OCR Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            tvOcrResult.setText("Failed to load image: " + e.getLocalizedMessage());
        }
    }

    @Override
    protected void onDestroy() {
        if (textRecognizer != null) {
            textRecognizer.close();
        }
        super.onDestroy();
    }
}
