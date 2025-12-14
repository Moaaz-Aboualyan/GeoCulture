package com.example.geoculture;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class LessonDetailActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private int lessonId;
    private int countryId;
    private String countryName;
    private DatabaseHelper.Lesson lesson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lesson_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.lesson_detail_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        lessonId = getIntent().getIntExtra("lesson_id", -1);
        countryId = getIntent().getIntExtra("country_id", -1);
        countryName = getIntent().getStringExtra("country_name");

        ImageView backButton = findViewById(R.id.lesson_back_button);
        backButton.setOnClickListener(v -> finish());

        loadLesson();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLesson();
    }

    private void loadLesson() {
        lesson = dbHelper.getLessonById(lessonId);
        if (lesson == null) {
            Toast.makeText(this, "Lesson not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView headerCountry = findViewById(R.id.lesson_country_name);
        TextView title = findViewById(R.id.lesson_title);
        TextView content = findViewById(R.id.lesson_content);
        TextView xpBadge = findViewById(R.id.lesson_xp_badge);
        TextView status = findViewById(R.id.lesson_status);
        Button completeBtn = findViewById(R.id.complete_lesson_btn);

        headerCountry.setText(countryName);
        title.setText(lesson.title);
        content.setText(lesson.content);

        if (lesson.isCompleted) {
            xpBadge.setText("Completed");
            xpBadge.setBackgroundResource(R.drawable.badge_success);
            status.setText("You finished this lesson.");
            status.setTextColor(ContextCompat.getColor(this, R.color.success));
            completeBtn.setEnabled(false);
            completeBtn.setText("Completed");
        } else if (lesson.isUnlocked) {
            xpBadge.setText("+" + lesson.xpReward + " XP");
            xpBadge.setBackgroundResource(R.drawable.badge_accent);
            status.setText("Earn XP by completing this lesson.");
            status.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            completeBtn.setEnabled(true);
            completeBtn.setText("Complete Lesson");
        } else {
            xpBadge.setText("Locked");
            xpBadge.setBackgroundResource(R.drawable.badge_locked);
            status.setText("Complete the previous lesson to unlock.");
            status.setTextColor(ContextCompat.getColor(this, R.color.locked));
            completeBtn.setEnabled(false);
            completeBtn.setText("Locked");
        }

        completeBtn.setOnClickListener(v -> {
            if (lesson.isCompleted) {
                Toast.makeText(this, "Already completed", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!lesson.isUnlocked) {
                Toast.makeText(this, "Complete the previous lesson first", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.completeLesson(lesson.id);
            dbHelper.addXP(lesson.xpReward);
            Toast.makeText(this, "Earned " + lesson.xpReward + " XP!", Toast.LENGTH_SHORT).show();

            lesson.isCompleted = true;
            loadLesson();

            boolean allLessonsDone = dbHelper.areAllLessonsCompleted(countryId);
            if (allLessonsDone) {
                Toast.makeText(this, "All lessons done! Take the final quiz to unlock the next country.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
