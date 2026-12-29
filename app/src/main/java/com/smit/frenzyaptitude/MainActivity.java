package com.smit.frenzyaptitude;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private List<Topic> topicList;
    private TopicAdapter adapter;
    private AdView mAdView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View mainContainer = findViewById(R.id.mainTopicsContainer);
        mAdView = findViewById(R.id.adView);
        InsetUtils.applySystemBarInsets(mainContainer, mAdView);

        // 1. Initialize AdMob SDK
        MobileAds.initialize(this, initializationStatus -> {});
        AdRequest adRequest = new AdRequest.Builder().build();
        if (mAdView != null) {
            mAdView.loadAd(adRequest);
        }

        // Back Button
        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        recyclerView = findViewById(R.id.recyclerViewTopics);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Complete 20 Topic List
        topicList = new ArrayList<>();
        topicList.add(new Topic("Mixed Quiz (All Topic)"));
        topicList.add(new Topic("Chain Rule"));
        topicList.add(new Topic("Time and Work"));
        topicList.add(new Topic("Boats and Streams"));
        topicList.add(new Topic("Problems on Trains"));
        topicList.add(new Topic("Pipes and Cisterns"));
        topicList.add(new Topic("Percentages"));
        topicList.add(new Topic("Profit and Loss"));
        topicList.add(new Topic("Ratio and Proportion"));
        topicList.add(new Topic("Simple and Compound Interest"));
        topicList.add(new Topic("Averages"));
        topicList.add(new Topic("Permutations and Combinations"));
        topicList.add(new Topic("Probability"));
        topicList.add(new Topic("Number System"));
        topicList.add(new Topic("Logical Reasoning"));
        topicList.add(new Topic("Blood Relations"));
        topicList.add(new Topic("Time, Speed and Distance"));
        topicList.add(new Topic("Problems on Ages"));
        topicList.add(new Topic("Partnership"));
        topicList.add(new Topic("Mensuration & Area"));
        topicList.add(new Topic("Coding and Decoding"));

        adapter = new TopicAdapter(topicList, topic -> {
            Intent intent = new Intent(MainActivity.this, QuizActivity.class);
            intent.putExtra("TOPIC_NAME", topic.getName());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        // Live Search Filter
        EditText etSearch = findViewById(R.id.etSearchTopic);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterTopics(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void filterTopics(String query) {
        List<Topic> filteredList = new ArrayList<>();
        for (Topic t : topicList) {
            if (t.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(t);
            }
        }
        if (adapter != null) {
            adapter.filterList(filteredList);
        }
    }
}
