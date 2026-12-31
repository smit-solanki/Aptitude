package com.smit.frenzyaptitude;

import android.content.Intent;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.MobileAds;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.ArrayList;
import java.util.Locale;

public class ResultActivity extends AppCompatActivity {
    private ArrayList<Question> questionList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);

        View mainContainer = findViewById(R.id.mainResultContainer);
        InsetUtils.applySystemBarInsets(mainContainer, null);

        MobileAds.initialize(this, initializationStatus -> {});

        // 1. Get Data from Intent
        int score = getIntent().getIntExtra("FINAL_SCORE", 0);
        int total = getIntent().getIntExtra("TOTAL_QUESTIONS", 0);
        long timeTakenSec = getIntent().getLongExtra("TIME_TAKEN_SEC", 0);
        questionList = (ArrayList<Question>) getIntent().getSerializableExtra("QUESTION_LIST");

        // 2. Initialize Views
        TextView tvScoreText = findViewById(R.id.tvFinalScore);
        CircularProgressIndicator scoreProgress = findViewById(R.id.scoreProgress);
        TextView tvTimeTaken = findViewById(R.id.tvTimeTaken);
        RecyclerView rvReview = findViewById(R.id.rvReview);
        Button btnHome = findViewById(R.id.btnHome);
        View scoreContainer = findViewById(R.id.scoreContainer);

        // 3. Update Text
        if (tvScoreText != null) {
            tvScoreText.setText(score + "/" + total);
        }

        if (tvTimeTaken != null) {
            long min = timeTakenSec / 60;
            long sec = timeTakenSec % 60;
            tvTimeTaken.setText(String.format(Locale.getDefault(), "⏱ Total Time: %02d:%02d", min, sec));
        }

        // 4. Update Circular Progress & Celebration Animation
        if (scoreProgress != null && total > 0) {
            int percentage = (int) (((float) score / total) * 100);
            scoreProgress.setProgress(percentage);
        }

        if (scoreContainer != null) {
            scoreContainer.setScaleX(0.5f);
            scoreContainer.setScaleY(0.5f);
            scoreContainer.setAlpha(0.2f);
            scoreContainer.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(500)
                    .setInterpolator(new OvershootInterpolator(1.4f))
                    .start();
            scoreContainer.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }

        // 5. Setup Review RecyclerView
        if (rvReview != null) {
            rvReview.setLayoutManager(new LinearLayoutManager(this));
            ResultAdapter adapter = new ResultAdapter(questionList);
            rvReview.setAdapter(adapter);
        }

        // 6. Home Button
        if (btnHome != null) {
            btnHome.setOnClickListener(v -> {
                Intent i = new Intent(ResultActivity.this, DashboardActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish();
            });
        }
    }
}
