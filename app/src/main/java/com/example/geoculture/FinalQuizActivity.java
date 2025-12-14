package com.example.geoculture;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class FinalQuizActivity extends AppCompatActivity {
    private static final int PASS_SCORE = 4; // minimum score to pass

    private DatabaseHelper dbHelper;
    private int countryId;
    private String countryName;
    private List<DatabaseHelper.QuizQuestion> questions;
    private int currentIndex = 0;
    private int score = 0;

    private TextView titleText;
    private TextView questionCounter;
    private TextView questionText;
    private RadioGroup optionsGroup;
    private RadioButton optA, optB, optC, optD;
    private Button nextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_final_quiz);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.final_quiz_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        countryId = getIntent().getIntExtra("country_id", -1);
        countryName = getIntent().getStringExtra("country_name");

        titleText = findViewById(R.id.quiz_country_title);
        questionCounter = findViewById(R.id.quiz_counter);
        questionText = findViewById(R.id.quiz_question);
        optionsGroup = findViewById(R.id.quiz_options);
        optA = findViewById(R.id.option_a);
        optB = findViewById(R.id.option_b);
        optC = findViewById(R.id.option_c);
        optD = findViewById(R.id.option_d);
        nextButton = findViewById(R.id.quiz_next_btn);

        titleText.setText(countryName + " - Final Quiz");

        questions = dbHelper.getQuizQuestions(countryId);
        if (questions == null || questions.size() == 0) {
            Toast.makeText(this, "No questions available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindQuestion();

        nextButton.setOnClickListener(v -> {
            if (!validateSelection()) return;
            checkAnswer();
            currentIndex++;
            if (currentIndex < questions.size()) {
                optionsGroup.clearCheck();
                bindQuestion();
            } else {
                finishQuiz();
            }
        });

        findViewById(R.id.quiz_back_button).setOnClickListener(v -> finish());
    }

    private void bindQuestion() {
        DatabaseHelper.QuizQuestion q = questions.get(currentIndex);
        questionCounter.setText("Question " + (currentIndex + 1) + " of " + questions.size());
        questionText.setText(q.question);
        optA.setText(q.optionA);
        optB.setText(q.optionB);
        optC.setText(q.optionC);
        optD.setText(q.optionD);
        nextButton.setText(currentIndex == questions.size() - 1 ? "Submit" : "Next");
    }

    private boolean validateSelection() {
        if (optionsGroup.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void checkAnswer() {
        int selected = -1;
        int checkedId = optionsGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.option_a) selected = 1;
        else if (checkedId == R.id.option_b) selected = 2;
        else if (checkedId == R.id.option_c) selected = 3;
        else if (checkedId == R.id.option_d) selected = 4;

        DatabaseHelper.QuizQuestion q = questions.get(currentIndex);
        if (selected == q.correctOption) {
            score++;
        }
    }

    private void finishQuiz() {
        boolean passed = score >= PASS_SCORE;
        dbHelper.saveQuizResult(countryId, score, passed);

        if (passed) {
            unlockNextCountry();
            Toast.makeText(this, "Passed! Score: " + score + "/" + questions.size(), Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Try again. Score: " + score + "/" + questions.size(), Toast.LENGTH_LONG).show();
            score = 0;
            currentIndex = 0;
            optionsGroup.clearCheck();
            bindQuestion();
        }
    }

    private void unlockNextCountry() {
        List<DatabaseHelper.Country> countries = dbHelper.getAllCountries();
        for (int i = 0; i < countries.size(); i++) {
            if (countries.get(i).id == countryId && i + 1 < countries.size()) {
                DatabaseHelper.Country nextCountry = countries.get(i + 1);
                if (!nextCountry.isUnlocked) {
                    dbHelper.unlockCountry(nextCountry.id);
                }
                break;
            }
        }
    }
}
