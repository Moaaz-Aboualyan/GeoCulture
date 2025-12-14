package com.example.geoculture;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CultureOfTheDayActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_culture_of_the_day);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.culture_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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
