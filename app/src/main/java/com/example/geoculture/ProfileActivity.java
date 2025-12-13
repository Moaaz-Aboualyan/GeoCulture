package com.example.geoculture;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private RadioButton englishRadio;
    private RadioButton spanishRadio;
    private RadioButton frenchRadio;
    private RadioButton chineseRadio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);

        ImageView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        englishRadio = findViewById(R.id.radio_english);
        spanishRadio = findViewById(R.id.radio_spanish);
        frenchRadio = findViewById(R.id.radio_french);
        chineseRadio = findViewById(R.id.radio_chinese);

        setupLanguageSection();
        loadProfileData();
    }

    private void setupLanguageSection() {
        // Default to English selected
        englishRadio.setChecked(true);

        // Grey out unsupported languages but keep click to show toast
        RadioButton[] disabled = {spanishRadio, frenchRadio, chineseRadio};
        for (RadioButton rb : disabled) {
            if (rb == null) continue;
            rb.setAlpha(0.5f);
            rb.setOnClickListener(v -> {
                Toast.makeText(this, "Sorry, this langauge isn't supported yet!", Toast.LENGTH_SHORT).show();
                if (rb != null) rb.setChecked(false);
                englishRadio.setChecked(true);
            });
        }

        String selected = dbHelper.getPreference("selected_language", "english");
        if ("english".equalsIgnoreCase(selected)) {
            englishRadio.setChecked(true);
        }

        englishRadio.setOnClickListener(v -> {
            dbHelper.savePreference("selected_language", "english");
        });
    }

    private void loadProfileData() {
        TextView totalXpText = findViewById(R.id.profile_xp);
        TextView currentStreakText = findViewById(R.id.profile_current_streak);
        
        int totalXp = dbHelper.getTotalXP();
        int currentStreak = dbHelper.getCurrentStreak();
        
        totalXpText.setText(totalXp + " XP");
        currentStreakText.setText(currentStreak + " days");
    }
}
