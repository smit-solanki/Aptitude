package com.smit.frenzyaptitude;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QuizActivity extends AppCompatActivity {

    private TextView tvQuizTitle, tvQuestion, tvCount, tvTimer;
    private ImageView btnBack, btnBookmark;
    private MaterialCardView card1, card2, card3, card4;
    private TextView tvOpt1, tvOpt2, tvOpt3, tvOpt4;
    private Button btnNext;
    private ProgressBar progressBar;
    private AdView mAdView;

    private List<Question> questionList;
    private int currentIdx = 0;
    private int score = 0;
    private int selectedOption = 0; // Tracks which card is clicked (1-4)

    private AppDatabaseHelper dbHelper;
    private boolean isMockTest = false;
    private boolean isDailyChallenge = false;
    private String topicName = "";

    // Timer tracking
    private CountDownTimer mockTestTimer;
    private long totalQuizStartTime = 0;
    private long questionStartTime = 0;
    private long totalTimeTakenSeconds = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);

        dbHelper = AppDatabaseHelper.getInstance(this);

        View mainContainer = findViewById(R.id.mainQuizContainer);
        mAdView = findViewById(R.id.adView);
        InsetUtils.applySystemBarInsets(mainContainer, mAdView);

        // AdMob
        MobileAds.initialize(this, initializationStatus -> {});
        AdRequest adRequest = new AdRequest.Builder().build();
        if (mAdView != null) {
            mAdView.loadAd(adRequest);
        }

        topicName = getIntent().getStringExtra("TOPIC_NAME");
        if (topicName == null) topicName = "Practice Quiz";
        isMockTest = getIntent().getBooleanExtra("IS_MOCK_TEST", false);
        isDailyChallenge = getIntent().getBooleanExtra("IS_DAILY_CHALLENGE", false);

        // 1. Initialize Views
        btnBack = findViewById(R.id.btnBack);
        tvQuizTitle = findViewById(R.id.tvQuizTitle);
        tvTimer = findViewById(R.id.tvTimer);
        btnBookmark = findViewById(R.id.btnBookmark);
        tvQuestion = findViewById(R.id.tvQuestionText);
        tvCount = findViewById(R.id.tvQuestionCount);
        card1 = findViewById(R.id.optionCard1);
        card2 = findViewById(R.id.optionCard2);
        card3 = findViewById(R.id.optionCard3);
        card4 = findViewById(R.id.optionCard4);
        tvOpt1 = findViewById(R.id.tvOption1);
        tvOpt2 = findViewById(R.id.tvOption2);
        tvOpt3 = findViewById(R.id.tvOption3);
        tvOpt4 = findViewById(R.id.tvOption4);
        btnNext = findViewById(R.id.btnNext);
        progressBar = findViewById(R.id.quizProgress);

        if (tvQuizTitle != null) tvQuizTitle.setText(topicName);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // 2. LOAD DATA
        loadQuestionsFromJSON();
        setupCardClicks();

        if (questionList != null && !questionList.isEmpty()) {
            progressBar.setMax(questionList.size());
            totalQuizStartTime = SystemClock.elapsedRealtime();
            startTimer();
            displayQuestion();
        } else {
            Toast.makeText(this, "No questions found!", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Bookmark Listener
        if (btnBookmark != null) {
            btnBookmark.setOnClickListener(v -> toggleBookmarkCurrentQuestion());
        }

        // Button Listener
        btnNext.setOnClickListener(v -> {
            if (selectedOption == 0) {
                Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }

            checkAnswer();
            currentIdx++;

            if (currentIdx < questionList.size()) {
                displayQuestion();
            } else {
                finishQuiz();
            }
        });
    }

    private void startTimer() {
        if (isMockTest) {
            // 10 minute Countdown Timer for Mock Test
            mockTestTimer = new CountDownTimer(10 * 60 * 1000, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long sec = millisUntilFinished / 1000;
                    long min = sec / 60;
                    sec = sec % 60;
                    if (tvTimer != null) {
                        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", min, sec));
                    }
                }

                @Override
                public void onFinish() {
                    Toast.makeText(QuizActivity.this, "Time's up!", Toast.LENGTH_SHORT).show();
                    finishQuiz();
                }
            }.start();
        } else {
            if (tvTimer != null) tvTimer.setText("Timed");
        }
    }

    private void setupCardClicks() {
        card1.setOnClickListener(v -> handleSelection(1));
        card2.setOnClickListener(v -> handleSelection(2));
        card3.setOnClickListener(v -> handleSelection(3));
        card4.setOnClickListener(v -> handleSelection(4));
    }

    private void handleSelection(int optionNum) {
        selectedOption = optionNum;
        resetCardStyles();

        MaterialCardView selected = getCardByNum(optionNum);
        if (selected != null) {
            selected.setScaleX(0.96f);
            selected.setScaleY(0.96f);
            selected.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
            selected.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);

            boolean isNight = (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            int primaryColor = isNight ? Color.parseColor("#60A5FA") : Color.parseColor("#3B82F6");
            int selectedBg = isNight ? Color.parseColor("#1E3A8A") : Color.parseColor("#EFF6FF");

            selected.setStrokeColor(ColorStateList.valueOf(primaryColor));
            selected.setStrokeWidth(6);
            selected.setCardBackgroundColor(selectedBg);
        }
    }

    private void resetCardStyles() {
        boolean isNight = (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        int defaultBg = isNight ? Color.parseColor("#1E293B") : Color.WHITE;
        int strokeColor = isNight ? Color.parseColor("#475569") : Color.parseColor("#CBD5E1");

        MaterialCardView[] cards = {card1, card2, card3, card4};
        for (MaterialCardView c : cards) {
            if (c != null) {
                c.setStrokeWidth(1);
                c.setStrokeColor(strokeColor);
                c.setCardBackgroundColor(defaultBg);
            }
        }
    }

    private MaterialCardView getCardByNum(int num) {
        if (num == 1) return card1;
        if (num == 2) return card2;
        if (num == 3) return card3;
        if (num == 4) return card4;
        return null;
    }

    private void displayQuestion() {
        Question q = questionList.get(currentIdx);
        tvQuestion.setText(q.getQuestionText());

        tvOpt1.setText(q.getOptA());
        tvOpt2.setText(q.getOptB());
        tvOpt3.setText(q.getOptC());
        tvOpt4.setText(q.getOptD());

        tvCount.setText("Question " + (currentIdx + 1) + "/" + questionList.size());
        progressBar.setProgress(currentIdx + 1);

        questionStartTime = SystemClock.elapsedRealtime();

        selectedOption = 0;
        resetCardStyles();
        updateBookmarkIcon();
    }

    private void updateBookmarkIcon() {
        if (btnBookmark == null || currentIdx >= questionList.size()) return;
        Question q = questionList.get(currentIdx);
        boolean bookmarked = dbHelper.isQuestionBookmarked(q.getQuestionText());
        if (bookmarked) {
            btnBookmark.setColorFilter(Color.parseColor("#E8A33D"));
        } else {
            btnBookmark.clearColorFilter();
        }
    }

    private void toggleBookmarkCurrentQuestion() {
        if (currentIdx >= questionList.size()) return;
        Question q = questionList.get(currentIdx);
        boolean isBookmarked = dbHelper.isQuestionBookmarked(q.getQuestionText());
        if (isBookmarked) {
            dbHelper.removeQuestionBookmark(q.getQuestionText());
            Toast.makeText(this, "Removed from Bookmarks", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.addQuestionBookmark(q, q.getCategory(), q.getExplanation());
            Toast.makeText(this, "Saved to Bookmarks!", Toast.LENGTH_SHORT).show();
        }
        updateBookmarkIcon();
    }

    private void checkAnswer() {
        Question q = questionList.get(currentIdx);
        q.setUserSelectedOption(selectedOption);

        long timeTaken = (SystemClock.elapsedRealtime() - questionStartTime) / 1000;
        q.setTimeTakenSeconds(timeTaken);

        if (selectedOption == q.getCorrectAnsNo()) {
            score++;
            dbHelper.removeWrongAnswer(q.getQuestionText());
        } else {
            dbHelper.recordWrongAnswer(q, q.getCategory(), q.getExplanation());
        }
    }

    private void finishQuiz() {
        if (mockTestTimer != null) {
            mockTestTimer.cancel();
        }

        totalTimeTakenSeconds = (SystemClock.elapsedRealtime() - totalQuizStartTime) / 1000;

        // Record Quiz Results in Analytics DB
        dbHelper.recordQuizResult(topicName, score, questionList.size(), totalTimeTakenSeconds, isMockTest);

        // Record Daily Challenge if active
        if (isDailyChallenge) {
            String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            dbHelper.recordDailyChallenge(todayDate, score, questionList.size());
        }

        Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
        intent.putExtra("FINAL_SCORE", score);
        intent.putExtra("TOTAL_QUESTIONS", questionList.size());
        intent.putExtra("TIME_TAKEN_SEC", totalTimeTakenSeconds);
        intent.putExtra("TOPIC_NAME", topicName);
        intent.putExtra("QUESTION_LIST", (ArrayList<Question>) questionList);
        startActivity(intent);
        finish();
    }

    private void loadQuestionsFromJSON() {
        questionList = new ArrayList<>();

        try {
            InputStream is = getAssets().open("questions.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");

            JSONArray jsonArray = new JSONArray(json);
            ArrayList<Question> tempFilteredList = new ArrayList<>();

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String cat = obj.optString("category", "");
                String exp = obj.optString("explanation", "");

                if (topicName.toLowerCase().contains("mixed") || isMockTest || isDailyChallenge || topicName.equalsIgnoreCase("Practice Quiz")) {
                    tempFilteredList.add(new Question(
                            obj.getString("question"),
                            obj.getString("optionA"),
                            obj.getString("optionB"),
                            obj.getString("optionC"),
                            obj.getString("optionD"),
                            obj.getInt("answer"),
                            cat,
                            exp
                    ));
                } else if (cat.equalsIgnoreCase(topicName)) {
                    tempFilteredList.add(new Question(
                            obj.getString("question"),
                            obj.getString("optionA"),
                            obj.getString("optionB"),
                            obj.getString("optionC"),
                            obj.getString("optionD"),
                            obj.getInt("answer"),
                            cat,
                            exp
                    ));
                }
            }

            Collections.shuffle(tempFilteredList);

            int limit = 10;
            if (topicName.toLowerCase().contains("mixed") || isMockTest) {
                limit = 15;
            }
            int finalCount = Math.min(tempFilteredList.size(), limit);

            for (int i = 0; i < finalCount; i++) {
                questionList.add(tempFilteredList.get(i));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mockTestTimer != null) {
            mockTestTimer.cancel();
        }
    }
}
