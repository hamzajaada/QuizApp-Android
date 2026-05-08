package com.example.quizapp_hamza;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizapp_hamza.model.Theme;
import com.example.quizapp_hamza.network.ApiClient;
import com.example.quizapp_hamza.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView tvWelcome;
    private Spinner spinnerTheme, spinnerDifficulty;
    private Button bStartQuiz, bHistory, bLeaderboard, bLogout;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    // Liste des thèmes chargés depuis l'API
    private List<Theme> themeList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        // Initialisation des vues
        tvWelcome      = findViewById(R.id.tvWelcome);
        spinnerTheme   = findViewById(R.id.spinnerTheme);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        bStartQuiz     = findViewById(R.id.bStartQuiz);
        bHistory       = findViewById(R.id.bHistory);
        bLeaderboard   = findViewById(R.id.bLeaderboard);
        bLogout        = findViewById(R.id.bLogout);
        progressBar    = findViewById(R.id.progressBar);

        // Message de bienvenue
        String username = sessionManager.getUsername();
        if (username != null) {
            tvWelcome.setText("Bonjour " + username);
        }

        // Spinner difficulté statique (enum du backend)
        String[] difficulties = {"easy", "medium", "hard"};
        ArrayAdapter<String> diffAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, difficulties);
        spinnerDifficulty.setAdapter(diffAdapter);

        // Désactiver le bouton tant que les thèmes ne sont pas chargés
        bStartQuiz.setEnabled(false);

        // Charger les thèmes depuis l'API
        loadThemes();

        // Bouton Commencer le Quiz
        bStartQuiz.setOnClickListener(v -> {
            int themePos = spinnerTheme.getSelectedItemPosition();
            if (themeList.isEmpty() || themePos < 0 || themePos >= themeList.size()) {
                Toast.makeText(this, "Aucun thème disponible", Toast.LENGTH_SHORT).show();
                return;
            }
            Theme selectedTheme = themeList.get(themePos);
            String difficulty = spinnerDifficulty.getSelectedItem().toString();

            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("themeId", selectedTheme.getId());
            intent.putExtra("themeName", selectedTheme.getName());
            intent.putExtra("difficulty", difficulty);
            startActivity(intent);
        });

        bHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        bLeaderboard.setOnClickListener(v -> startActivity(new Intent(this, LeaderboardActivity.class)));

        bLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    /**
     * Charge la liste des thèmes depuis GET /admin/api/themes
     * et peuple le Spinner avec uniquement les noms.
     */
    private void loadThemes() {
        progressBar.setVisibility(View.VISIBLE);
        spinnerTheme.setVisibility(View.GONE);

        ApiClient.getApiService().getThemes().enqueue(new Callback<List<Theme>>() {
            @Override
            public void onResponse(Call<List<Theme>> call, Response<List<Theme>> response) {
                progressBar.setVisibility(View.GONE);
                spinnerTheme.setVisibility(View.VISIBLE);

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    themeList = response.body();

                    // Extraire uniquement les noms pour le Spinner
                    List<String> names = new ArrayList<>();
                    for (Theme t : themeList) {
                        names.add(t.getName());
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            MainActivity.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            names);
                    spinnerTheme.setAdapter(adapter);
                    bStartQuiz.setEnabled(true);
                } else {
                    Toast.makeText(MainActivity.this,
                            "Erreur chargement des thèmes", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Theme>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                spinnerTheme.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this,
                        "Erreur chargement des thèmes : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
