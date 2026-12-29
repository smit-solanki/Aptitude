package com.smit.frenzyaptitude;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    private AdView mAdView;
    private static final String STREAK_PREFS_NAME = "streak_prefs";
    private static final String KEY_STREAK = "current_streak";
    private static final String KEY_LAST_OPEN_EPOCH_DAY = "last_open_epoch_day";

    private AppDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        dbHelper = AppDatabaseHelper.getInstance(this);

        // Apply system bar & ad banner insets safely
        View mainContainer = findViewById(R.id.mainDashboardContainer);
        mAdView = findViewById(R.id.adView);
        InsetUtils.applySystemBarInsets(mainContainer, mAdView);

        // 1. Initialize AdMob SDK
        MobileAds.initialize(this, initializationStatus -> {});

        // 2. Load the Banner Ad
        AdRequest adRequest = new AdRequest.Builder().build();
        if (mAdView != null) {
            mAdView.loadAd(adRequest);
        }

        // 3. Streak Count
        TextView streakCountText = findViewById(R.id.streakCountText);
        int streak = updateAndGetStreak();
        if (streakCountText != null) {
            streakCountText.setText(String.valueOf(streak));
        }

        // 4. Update Stats
        updateStats();

        // 5. Card Listeners
        MaterialCardView btnDailyChallenge = findViewById(R.id.btnDailyChallenge);
        if (btnDailyChallenge != null) {
            btnDailyChallenge.setOnClickListener(v -> {
                Intent i = new Intent(DashboardActivity.this, QuizActivity.class);
                i.putExtra("TOPIC_NAME", "Daily Challenge");
                i.putExtra("IS_DAILY_CHALLENGE", true);
                startActivity(i);
            });
        }

        MaterialCardView btnPracticeQuiz = findViewById(R.id.btnQuizOption);
        if (btnPracticeQuiz != null) {
            btnPracticeQuiz.setOnClickListener(v -> {
                Intent i = new Intent(DashboardActivity.this, MainActivity.class);
                startActivity(i);
            });
        }

        MaterialCardView btnFormula = findViewById(R.id.btnFormulaOption);
        if (btnFormula != null) {
            btnFormula.setOnClickListener(v -> {
                Intent i = new Intent(DashboardActivity.this, FormulaActivity.class);
                startActivity(i);
            });
        }

        MaterialCardView btnMockTest = findViewById(R.id.btnMockTest);
        if (btnMockTest != null) {
            btnMockTest.setOnClickListener(v -> {
                Intent i = new Intent(DashboardActivity.this, QuizActivity.class);
                i.putExtra("TOPIC_NAME", "Timed Mock Test");
                i.putExtra("IS_MOCK_TEST", true);
                startActivity(i);
            });
        }

        MaterialCardView btnMistakes = findViewById(R.id.btnMistakes);
        if (btnMistakes != null) {
            btnMistakes.setOnClickListener(v -> {
                if (dbHelper.getWrongAnswersCount() == 0) {
                    Toast.makeText(DashboardActivity.this, "No mistakes recorded yet! Keep practicing.", Toast.LENGTH_SHORT).show();
                } else {
                    Intent i = new Intent(DashboardActivity.this, MistakesActivity.class);
                    startActivity(i);
                }
            });
        }

        MaterialCardView btnBookmarks = findViewById(R.id.btnBookmarks);
        if (btnBookmarks != null) {
            btnBookmarks.setOnClickListener(v -> {
                Intent i = new Intent(DashboardActivity.this, BookmarkActivity.class);
                startActivity(i);
            });
        }

        MaterialCardView btnAnalytics = findViewById(R.id.btnAnalytics);
        if (btnAnalytics != null) {
            btnAnalytics.setOnClickListener(v -> {
                Intent i = new Intent(DashboardActivity.this, AnalyticsActivity.class);
                startActivity(i);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStats();
    }

    private void updateStats() {
        TextView tvAccuracyVal = findViewById(R.id.tvAccuracyVal);
        TextView tvSolvedVal = findViewById(R.id.tvSolvedVal);
        TextView tvAvgTimeVal = findViewById(R.id.tvAvgTimeVal);
        TextView tvDailyChallengeStatus = findViewById(R.id.tvDailyChallengeStatus);

        if (tvAccuracyVal != null) {
            tvAccuracyVal.setText(dbHelper.getOverallAccuracyPercentage() + "%");
        }
        if (tvSolvedVal != null) {
            tvSolvedVal.setText(String.valueOf(dbHelper.getTotalQuestionsAttempted()));
        }
        if (tvAvgTimeVal != null) {
            int avgSec = dbHelper.getAvgTimePerQuestionSec();
            tvAvgTimeVal.setText(avgSec > 0 ? avgSec + "s" : "--");
        }
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        boolean challengeDone = dbHelper.isDailyChallengeCompleted(todayDate);
        if (tvDailyChallengeStatus != null) {
            tvDailyChallengeStatus.setText(challengeDone ? "Completed for Today! ✓" : "10 Questions • Tap to Start");
        }
    }

    private int updateAndGetStreak() {
        SharedPreferences prefs = getSharedPreferences(STREAK_PREFS_NAME, MODE_PRIVATE);

        long today = todayEpochDay();
        long lastOpen = prefs.getLong(KEY_LAST_OPEN_EPOCH_DAY, -1);
        int streak = prefs.getInt(KEY_STREAK, 0);

        if (lastOpen == today) {
            // already counted today
        } else if (lastOpen == today - 1) {
            streak += 1;
        } else {
            streak = 1;
        }

        prefs.edit()
                .putInt(KEY_STREAK, streak)
                .putLong(KEY_LAST_OPEN_EPOCH_DAY, today)
                .apply();

        return streak;
    }

    private long todayEpochDay() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis() / (24L * 60 * 60 * 1000);
    }
}
