package com.example.geoculture;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LanguageSelectionActivity extends AppCompatActivity {
    private CardView englishCard, spanishCard, frenchCard, chineseCard;
    private Button continueButton;
    private String selectedLanguage = null;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_language_selection);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.language_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        englishCard = findViewById(R.id.card_english);
        spanishCard = findViewById(R.id.card_spanish);
        frenchCard = findViewById(R.id.card_french);
        chineseCard = findViewById(R.id.card_chinese);
        continueButton = findViewById(R.id.btn_continue);

        // Default to English selected
        selectLanguage("english");
        highlightCard(englishCard);
        continueButton.setEnabled(true);

        // Grey out unavailable languages but keep clicks to show toast
        CardView[] disabled = {spanishCard, frenchCard, chineseCard};
        for (CardView card : disabled) {
            card.setAlpha(0.5f);
            card.setOnClickListener(v -> Toast.makeText(this,
                "Sorry, this langauge isn't supported yet!", Toast.LENGTH_SHORT).show());
        }

        englishCard.setOnClickListener(v -> {
            selectLanguage("english");
            highlightCard(englishCard);
        });

        continueButton.setOnClickListener(v -> {
            if (selectedLanguage != null) {
                dbHelper.savePreference("selected_language", selectedLanguage);
                Intent intent = new Intent(LanguageSelectionActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Please select a language", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void selectLanguage(String language) {
        selectedLanguage = language;
        continueButton.setEnabled(true);
    }

    private void highlightCard(CardView card) {
        englishCard.setCardElevation(4);
        card.setCardElevation(12); // Highlight selected
    }
}
