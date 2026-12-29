package com.smit.frenzyaptitude;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.CircularProgressIndicator;

public class AnalyticsActivity extends AppCompatActivity {

    private AppDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_analytics);

        View mainContainer = findViewById(R.id.mainAnalyticsContainer);
        InsetUtils.applySystemBarInsets(mainContainer, null);

        dbHelper = AppDatabaseHelper.getInstance(this);

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        updateAnalytics();
    }

    private void updateAnalytics() {
        int accuracy = dbHelper.getOverallAccuracyPercentage();
        int totalQuestions = dbHelper.getTotalQuestionsAttempted();
        int avgSec = dbHelper.getAvgTimePerQuestionSec();

        TextView tvAccuracy = findViewById(R.id.tvAnalyticsAccuracy);
        CircularProgressIndicator accuracyProgress = findViewById(R.id.accuracyProgress);
        TextView tvTotalQuestions = findViewById(R.id.tvAnalyticsTotalQuestions);
        TextView tvAvgTime = findViewById(R.id.tvAnalyticsAvgTime);

        if (tvAccuracy != null) tvAccuracy.setText(accuracy + "%");
        if (accuracyProgress != null) accuracyProgress.setProgress(accuracy);
        if (tvTotalQuestions != null) tvTotalQuestions.setText(String.valueOf(totalQuestions));
        if (tvAvgTime != null) tvAvgTime.setText(avgSec > 0 ? avgSec + "s" : "--");
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateAnalytics();
    }
}
