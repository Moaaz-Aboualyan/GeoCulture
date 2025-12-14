package com.example.geoculture;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ProfileActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private RadioButton englishRadio;
    private RadioButton spanishRadio;
    private RadioButton frenchRadio;
    private RadioButton chineseRadio;
    private ActivityResultLauncher<String[]> importPicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        importPicker = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri == null) return;
            try {
                String json = readTextFromUri(uri);
                boolean ok = dbHelper.importProgressFromJson(json);
                if (ok) {
                    Toast.makeText(this, "Progress imported", Toast.LENGTH_SHORT).show();
                    setupLanguageSection();
                    loadProfileData();
                } else {
                    Toast.makeText(this, "Import failed", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Import failed", Toast.LENGTH_SHORT).show();
            }
        });

        ImageView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        englishRadio = findViewById(R.id.radio_english);
        spanishRadio = findViewById(R.id.radio_spanish);
        frenchRadio = findViewById(R.id.radio_french);
        chineseRadio = findViewById(R.id.radio_chinese);

        Button importProgress = findViewById(R.id.btn_import_progress);
        Button exportProgress = findViewById(R.id.btn_export_progress);
        Button clearProgress = findViewById(R.id.btn_clear_progress);

        setupLanguageSection();
        loadProfileData();

        importProgress.setOnClickListener(v -> importPicker.launch(new String[]{"application/json", "*/*"}));

        exportProgress.setOnClickListener(v -> {
            String path = dbHelper.exportProgressToFile();
            if (path != null) {
                Toast.makeText(this, "Exported to " + path, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Export failed", Toast.LENGTH_SHORT).show();
            }
        });

        clearProgress.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Clear all progress?")
                .setMessage("This will reset lessons, quizzes, XP, and streaks.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear", (dialog, which) -> {
                    dbHelper.clearAllProgress();
                    setupLanguageSection();
                    loadProfileData();
                    Toast.makeText(this, "Progress cleared", Toast.LENGTH_SHORT).show();
                })
                .show();
        });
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
                rb.setChecked(false);
                englishRadio.setChecked(true);
            });
        }

        String selected = dbHelper.getPreference("selected_language", "english");
        if ("english".equalsIgnoreCase(selected)) {
            englishRadio.setChecked(true);
        }

        englishRadio.setOnClickListener(v -> dbHelper.savePreference("selected_language", "english"));
    }

    private void loadProfileData() {
        TextView totalXpText = findViewById(R.id.profile_xp);
        TextView currentStreakText = findViewById(R.id.profile_current_streak);

        int totalXp = dbHelper.getTotalXP();
        int currentStreak = dbHelper.getCurrentStreak();

        totalXpText.setText(totalXp + " XP");
        currentStreakText.setText(currentStreak + " days");
    }

    private String readTextFromUri(Uri uri) throws Exception {
        try (InputStream is = getContentResolver().openInputStream(uri); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            if (is == null) return null;
            byte[] buffer = new byte[4096];
            int n;
            while ((n = is.read(buffer)) > 0) {
                bos.write(buffer, 0, n);
            }
            if (bos.size() == 0) return null;
            return bos.toString(StandardCharsets.UTF_8.name());
        }
    }
}
