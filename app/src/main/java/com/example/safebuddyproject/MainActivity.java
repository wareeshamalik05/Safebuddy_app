package com.example.safebuddyproject;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.ui.login.WelcomeActivity;

public class MainActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private ValueAnimator progressAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        progressBar = findViewById(R.id.progressBar2);

        // Smooth progress animation using ValueAnimator (hardware-synced, memory-leak safe)
        progressAnimator = ValueAnimator.ofInt(0, 100);
        progressAnimator.setDuration(2200); // Smooth 2.2s splash loading
        progressAnimator.addUpdateListener(animation -> {
            if (progressBar != null) {
                progressBar.setProgress((int) animation.getAnimatedValue());
            }
        });
        progressAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (!isFinishing() && !isDestroyed()) {
                    Intent intent;
                    if (UserManager.isLoggedIn(MainActivity.this)) {
                        intent = new Intent(MainActivity.this, DashboardActivity.class);
                    } else {
                        intent = new Intent(MainActivity.this, WelcomeActivity.class);
                    }
                    startActivity(intent);
                    finish();
                }
            }
        });
        progressAnimator.start();
    }

    @Override
    protected void onDestroy() {
        if (progressAnimator != null) {
            progressAnimator.cancel();
        }
        super.onDestroy();
    }
}
