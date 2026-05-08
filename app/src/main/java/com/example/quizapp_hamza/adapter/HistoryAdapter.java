package com.example.quizapp_hamza.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizapp_hamza.R;
import com.example.quizapp_hamza.model.Score;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private List<Score> scores;

    public HistoryAdapter(List<Score> scores) {
        this.scores = scores;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_score, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Score score = scores.get(position);

        holder.tvScore.setText(score.getScore() + " / " + score.getTotal());
        holder.tvDifficulty.setText(score.getDifficulty() != null ? score.getDifficulty() : "");
        holder.tvTheme.setText("Thème: " + score.getThemeName());
        holder.tvDate.setText(score.getCreatedAt() != null ? score.getCreatedAt().substring(0, 10) : "");
    }

    @Override
    public int getItemCount() {
        return scores.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvScore, tvDifficulty, tvTheme, tvDate;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvScore      = itemView.findViewById(R.id.tvScoreItem);
            tvDifficulty = itemView.findViewById(R.id.tvDiffItem);
            tvTheme      = itemView.findViewById(R.id.tvThemeItem);
            tvDate       = itemView.findViewById(R.id.tvDateItem);
        }
    }
}
