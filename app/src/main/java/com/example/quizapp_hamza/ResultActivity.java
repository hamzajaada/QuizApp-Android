package com.example.quizapp_hamza;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * ResultActivity : Écran de résultat final.
 * Affiche le score, le pourcentage, un message motivant.
 * Boutons : "Réessayer" (même thème + difficulté) et "Accueil".
 */
public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        int score  = getIntent().getIntExtra("score", 0);
        int total  = getIntent().getIntExtra("total", 0);
        String themeId    = getIntent().getStringExtra("themeId");
        String themeName  = getIntent().getStringExtra("themeName");
        String difficulty = getIntent().getStringExtra("difficulty");

        TextView tvScoreValue   = findViewById(R.id.tvScoreValue);
        TextView tvScoreLabel   = findViewById(R.id.tvScoreLabel);
        TextView tvScorePercent = findViewById(R.id.tvScorePercent);
        TextView tvScoreMessage = findViewById(R.id.tvScoreMessage);
        Button   bTryAgain      = findViewById(R.id.bTryAgain);
        Button   bBackHome      = findViewById(R.id.bBackHome);

        // Score
        tvScoreValue.setText(String.valueOf(score));
        tvScoreLabel.setText("/ " + total + " bonnes réponses");

        // Percentage
        int pct = total > 0 ? (score * 100 / total) : 0;
        tvScorePercent.setText(pct + "%");

        // Motivational message
        tvScoreMessage.setText(getMotivationalMessage(pct));

        // Try Again → relancer le même quiz
        bTryAgain.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, QuizActivity.class);
            intent.putExtra("themeId", themeId);
            intent.putExtra("themeName", themeName);
            intent.putExtra("difficulty", difficulty);
            startActivity(intent);
            finish();
        });

        // Back Home → retour à MainActivity
        bBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private String getMotivationalMessage(int pct) {
        if (pct == 100) return "🎉 Parfait ! Score parfait !";
        if (pct >= 80)  return "🔥 Excellent travail !";
        if (pct >= 60)  return "👍 Bien joué ! Continue !";
        if (pct >= 40)  return "💪 Pas mal, tu peux mieux faire !";
        return "📚 Révise et réessaie !";
    }
}
