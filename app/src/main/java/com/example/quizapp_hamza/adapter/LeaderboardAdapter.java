package com.example.quizapp_hamza.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizapp_hamza.R;
import com.example.quizapp_hamza.model.LeaderboardEntry;
import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {
    private List<LeaderboardEntry> entries;

    public LeaderboardAdapter(List<LeaderboardEntry> entries) {
        this.entries = entries;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_leaderboard, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LeaderboardEntry entry = entries.get(position);

        // Rank avec emoji pour le top 3
        String rankText;
        switch (position) {
            case 0: rankText = "🥇"; break;
            case 1: rankText = "🥈"; break;
            case 2: rankText = "🥉"; break;
            default: rankText = "#" + (position + 1);
        }
        holder.tvRank.setText(rankText);

        // Username
        holder.tvUsername.setText(entry.getUsername() != null ? entry.getUsername() : "Joueur");

        // Theme
        holder.tvTheme.setText(entry.getThemeName());

        // Score
        holder.tvScore.setText(entry.getScore() + " / " + entry.getTotal());
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvUsername, tvTheme, tvScore;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank     = itemView.findViewById(R.id.tvRankItem);
            tvUsername  = itemView.findViewById(R.id.tvUserItem);
            tvTheme    = itemView.findViewById(R.id.tvThemeItem);
            tvScore    = itemView.findViewById(R.id.tvScoreItem);
        }
    }
}
