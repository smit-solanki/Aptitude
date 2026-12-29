package com.smit.frenzyaptitude;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ViewHolder> {

    private List<Question> questionList;

    public ResultAdapter(List<Question> questionList) {
        this.questionList = questionList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_result_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Question q = questionList.get(position);
        holder.tvQuestion.setText((position + 1) + ". " + q.getQuestionText());

        String userAnsText = getOptionText(q, q.getUserSelectedOption());
        String correctAnsText = getOptionText(q, q.getCorrectAnsNo());

        holder.tvUserAns.setText("Your Answer: " + userAnsText);
        holder.tvCorrectAns.setText("Correct Answer: " + correctAnsText);

        boolean isCorrect = (q.getUserSelectedOption() == q.getCorrectAnsNo());
        if (isCorrect) {
            holder.tvUserAns.setTextColor(Color.parseColor("#2E7D32"));
            holder.viewStatusStrip.setBackgroundColor(Color.parseColor("#2E7D32"));
        } else {
            holder.tvUserAns.setTextColor(Color.parseColor("#D32F2F"));
            holder.viewStatusStrip.setBackgroundColor(Color.parseColor("#D32F2F"));
        }

        // Explanation
        if (q.getExplanation() != null && !q.getExplanation().trim().isEmpty()) {
            holder.explanationContainer.setVisibility(View.VISIBLE);
            holder.tvExplanation.setText(q.getExplanation());
        } else {
            holder.explanationContainer.setVisibility(View.GONE);
        }

        // Bookmark button
        AppDatabaseHelper dbHelper = AppDatabaseHelper.getInstance(holder.itemView.getContext());
        boolean isBookmarked = dbHelper.isQuestionBookmarked(q.getQuestionText());
        if (isBookmarked) {
            holder.btnBookmark.setColorFilter(Color.parseColor("#E8A33D"));
        } else {
            holder.btnBookmark.clearColorFilter();
        }

        holder.btnBookmark.setOnClickListener(v -> {
            boolean bookmarked = dbHelper.isQuestionBookmarked(q.getQuestionText());
            if (bookmarked) {
                dbHelper.removeQuestionBookmark(q.getQuestionText());
                holder.btnBookmark.clearColorFilter();
                Toast.makeText(v.getContext(), "Bookmark removed", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addQuestionBookmark(q, q.getCategory(), q.getExplanation());
                holder.btnBookmark.setColorFilter(Color.parseColor("#E8A33D"));
                Toast.makeText(v.getContext(), "Saved to Bookmarks!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getOptionText(Question q, int optionNo) {
        switch (optionNo) {
            case 1: return q.getOptA();
            case 2: return q.getOptB();
            case 3: return q.getOptC();
            case 4: return q.getOptD();
            default: return "Not Answered";
        }
    }

    @Override
    public int getItemCount() {
        return questionList != null ? questionList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestion, tvUserAns, tvCorrectAns, tvExplanation;
        View viewStatusStrip, explanationContainer;
        ImageView btnBookmark;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvResQuestion);
            tvUserAns = itemView.findViewById(R.id.tvResUserAns);
            tvCorrectAns = itemView.findViewById(R.id.tvResCorrectAns);
            tvExplanation = itemView.findViewById(R.id.tvResExplanation);
            viewStatusStrip = itemView.findViewById(R.id.viewStatusStrip);
            explanationContainer = itemView.findViewById(R.id.explanationContainer);
            btnBookmark = itemView.findViewById(R.id.btnItemBookmark);
        }
    }
}
