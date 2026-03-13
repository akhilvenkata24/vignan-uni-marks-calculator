package com.example.internalcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView background = findViewById(R.id.background);
        TextView designedBy = findViewById(R.id.designedBy);
        
        // Use the previous zoom animation for the background
        Animation zoomAnim = AnimationUtils.loadAnimation(this, R.anim.bg_zoom);
        background.startAnimation(zoomAnim);

        // Simple fade in for the credit text
        designedBy.setAlpha(0f);
        designedBy.animate()
                .alpha(1f)
                .setDuration(1000)
                .setStartDelay(500)
                .start();

        // Transition to MainActivity after 3 seconds
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 3000);
    }
}
