package com.example.geoculture;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class CountryDetailActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private int countryId;
    private String countryName;
    private boolean quizPassed;
    private boolean allLessonsDone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_country_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.country_detail_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        
        countryId = getIntent().getIntExtra("country_id", -1);
        countryName = getIntent().getStringExtra("country_name");

        TextView titleText = findViewById(R.id.country_detail_title);
        titleText.setText(countryName);

        ImageView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        loadLessons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLessons();
        loadQuizCard();
    }

    private void loadLessons() {
        LinearLayout lessonsContainer = findViewById(R.id.lessons_container);
        lessonsContainer.removeAllViews();

        List<DatabaseHelper.Lesson> lessons = dbHelper.getLessonsForCountry(countryId);

        for (DatabaseHelper.Lesson lesson : lessons) {
            View lessonView = getLayoutInflater().inflate(R.layout.item_lesson, lessonsContainer, false);
            
            TextView lessonNumber = lessonView.findViewById(R.id.lesson_number);
            TextView lessonTitle = lessonView.findViewById(R.id.lesson_title);
            TextView lessonXp = lessonView.findViewById(R.id.lesson_xp);
            View lockOverlay = lessonView.findViewById(R.id.lesson_lock_overlay);
            TextView lockIcon = lessonView.findViewById(R.id.lesson_lock_icon);
            
            lessonNumber.setText(String.valueOf(lesson.order));
            lessonTitle.setText(lesson.title);
            
            if (lesson.isCompleted) {
                lessonXp.setText("✓ Completed");
                lessonXp.setTextColor(ContextCompat.getColor(this, R.color.success));
                lockOverlay.setVisibility(View.GONE);
                lockIcon.setVisibility(View.GONE);
            } else if (lesson.isUnlocked) {
                lessonXp.setText("+" + lesson.xpReward + " XP");
                lockOverlay.setVisibility(View.GONE);
                lockIcon.setVisibility(View.GONE);
            } else {
                lessonXp.setText("Locked");
                lessonXp.setTextColor(ContextCompat.getColor(this, R.color.locked));
                lockOverlay.setVisibility(View.VISIBLE);
                lockIcon.setVisibility(View.VISIBLE);
            }
            
            if (lesson.isUnlocked && !lesson.isCompleted) {
                lessonView.setOnClickListener(v -> openLessonDetail(lesson));
            } else if (lesson.isCompleted) {
                lessonView.setOnClickListener(v -> openLessonDetail(lesson));
            } else {
                lessonView.setOnClickListener(v -> 
                    Toast.makeText(this, "Complete the previous lesson first", Toast.LENGTH_SHORT).show()
                );
            }
            
            lessonsContainer.addView(lessonView);
        }
    }

    private void loadQuizCard() {
        allLessonsDone = dbHelper.areAllLessonsCompleted(countryId);
        quizPassed = dbHelper.isQuizPassed(countryId);

        View quizCard = findViewById(R.id.quiz_card);
        TextView quizTitle = findViewById(R.id.quiz_title);
        TextView quizStatus = findViewById(R.id.quiz_status);

        quizTitle.setText("Final Quiz");

        if (quizPassed) {
            quizStatus.setText("Passed");
            quizStatus.setTextColor(ContextCompat.getColor(this, R.color.success));
            quizCard.setAlpha(1f);
            quizCard.setOnClickListener(v -> Toast.makeText(this, "Quiz already passed", Toast.LENGTH_SHORT).show());
        } else if (allLessonsDone) {
            quizStatus.setText("Ready");
            quizStatus.setTextColor(ContextCompat.getColor(this, R.color.accent));
            quizCard.setAlpha(1f);
            quizCard.setOnClickListener(v -> openQuiz());
        } else {
            quizStatus.setText("Complete all lessons to unlock");
            quizStatus.setTextColor(ContextCompat.getColor(this, R.color.locked));
            quizCard.setAlpha(0.6f);
            quizCard.setOnClickListener(v -> Toast.makeText(this, "Finish lessons first", Toast.LENGTH_SHORT).show());
        }
    }

    private void openQuiz() {
        Intent intent = new Intent(this, FinalQuizActivity.class);
        intent.putExtra("country_id", countryId);
        intent.putExtra("country_name", countryName);
        startActivity(intent);
    }

    private void openLessonDetail(DatabaseHelper.Lesson lesson) {
        Intent intent = new Intent(this, LessonDetailActivity.class);
        intent.putExtra("lesson_id", lesson.id);
        intent.putExtra("country_id", countryId);
        intent.putExtra("country_name", countryName);
        startActivity(intent);
    }
}
