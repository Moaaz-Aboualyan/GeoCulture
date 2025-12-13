package com.example.geoculture;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private static final int SPLASH_DURATION = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.splash_logo);
        TextView tagline = findViewById(R.id.splash_tagline);

        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(1000);
        logo.startAnimation(fadeIn);
        tagline.startAnimation(fadeIn);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        String language = dbHelper.getPreference("selected_language", null);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Route to language selection or home based on prior selection
            Intent intent = language == null
                ? new Intent(SplashActivity.this, LanguageSelectionActivity.class)
                : new Intent(SplashActivity.this, HomeActivity.class);

            ActivityOptions options = ActivityOptions.makeCustomAnimation(
                SplashActivity.this, android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent, options.toBundle());
            finish();
        }, SPLASH_DURATION);
    }
}
