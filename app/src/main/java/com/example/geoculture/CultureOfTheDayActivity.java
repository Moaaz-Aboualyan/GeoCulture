package com.example.geoculture;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CultureOfTheDayActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_culture_of_the_day);

        dbHelper = new DatabaseHelper(this);

        ImageView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        loadCultureFact();
    }

    private void loadCultureFact() {
        DatabaseHelper.CultureFact fact = dbHelper.getRandomCultureFact();
        
        if (fact != null) {
            TextView countryName = findViewById(R.id.culture_country);
            TextView factTitle = findViewById(R.id.culture_title);
            TextView factContent = findViewById(R.id.culture_content);
            
            countryName.setText(fact.countryName);
            factTitle.setText(fact.title);
            factContent.setText(fact.content);
        }
    }
}
