package com.example.geoculture;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class HomeActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private TextView streakText, xpText;
    private ImageView profileIcon, cultureIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        dbHelper.updateStreak();

        streakText = findViewById(R.id.streak_text);
        xpText = findViewById(R.id.xp_text);
        profileIcon = findViewById(R.id.profile_icon);
        cultureIcon = findViewById(R.id.culture_icon);

        loadUserStats();
        loadCountries();

        profileIcon.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));
        cultureIcon.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, CultureOfTheDayActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserStats();
        loadCountries();
    }

    private void loadUserStats() {
        int streak = dbHelper.getCurrentStreak();
        int xp = dbHelper.getTotalXP();
        
        streakText.setText(String.valueOf(streak));
        xpText.setText(String.valueOf(xp));
    }

    private void loadCountries() {
        LinearLayout countriesContainer = findViewById(R.id.countries_container);
        countriesContainer.removeAllViews();

        List<DatabaseHelper.Country> countries = dbHelper.getAllCountries();
        
        for (DatabaseHelper.Country country : countries) {
            View countryView = getLayoutInflater().inflate(R.layout.item_country, countriesContainer, false);
            
            TextView countryName = countryView.findViewById(R.id.country_name);
            TextView countryStatus = countryView.findViewById(R.id.country_status);
            CardView countryCard = countryView.findViewById(R.id.country_card);
            View lockOverlay = countryView.findViewById(R.id.lock_overlay);
            
            countryName.setText(country.name);
            
            if (country.isUnlocked) {
                countryStatus.setText("Unlocked");
                countryStatus.setTextColor(ContextCompat.getColor(this, R.color.unlocked));
                lockOverlay.setVisibility(View.GONE);
                countryCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface));
                
                countryCard.setOnClickListener(v -> {
                    Intent intent = new Intent(HomeActivity.this, CountryDetailActivity.class);
                    intent.putExtra("country_id", country.id);
                    intent.putExtra("country_name", country.name);
                    startActivity(intent);
                });
            } else {
                countryStatus.setText("Locked");
                countryStatus.setTextColor(ContextCompat.getColor(this, R.color.locked));
                lockOverlay.setVisibility(View.VISIBLE);
                countryCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.background));
                
                countryCard.setOnClickListener(v -> {
                    Toast.makeText(this, getString(R.string.locked_country), Toast.LENGTH_SHORT).show();
                });
            }
            
            countriesContainer.addView(countryView);
        }

        // Footer message to hint at upcoming regions
        TextView footer = new TextView(this);
        footer.setText("More regions and countries coming soon!");
        footer.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        footer.setTextSize(14);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 24, 0, 24);
        countriesContainer.addView(footer);
    }
}
