package com.smit.frenzyaptitude;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookmarkActivity extends AppCompatActivity {

    private AppDatabaseHelper dbHelper;
    private RecyclerView rvBookmarks;
    private View emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bookmark);

        View mainContainer = findViewById(R.id.mainBookmarkContainer);
        InsetUtils.applySystemBarInsets(mainContainer, null);

        dbHelper = AppDatabaseHelper.getInstance(this);

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        rvBookmarks = findViewById(R.id.rvBookmarks);
        emptyState = findViewById(R.id.emptyState);

        rvBookmarks.setLayoutManager(new LinearLayoutManager(this));
        loadBookmarks();
    }

    private void loadBookmarks() {
        List<Question> bookmarkedQuestions = dbHelper.getAllBookmarkedQuestions();
        if (bookmarkedQuestions == null || bookmarkedQuestions.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvBookmarks.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvBookmarks.setVisibility(View.VISIBLE);
            ResultAdapter adapter = new ResultAdapter(bookmarkedQuestions);
            rvBookmarks.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookmarks();
    }
}
