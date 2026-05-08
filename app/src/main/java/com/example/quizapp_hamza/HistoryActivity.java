package com.example.quizapp_hamza;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizapp_hamza.adapter.HistoryAdapter;
import com.example.quizapp_hamza.model.Score;
import com.example.quizapp_hamza.network.ApiClient;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity {
    private RecyclerView rvHistory;
    private Spinner spinnerFilterTheme;
    private List<Score> allScores = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        rvHistory = findViewById(R.id.rvHistory);
        spinnerFilterTheme = findViewById(R.id.spinnerFilterTheme);
        
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        fetchHistory();
    }

    private void fetchHistory() {
        com.example.quizapp_hamza.utils.SessionManager sessionManager = new com.example.quizapp_hamza.utils.SessionManager(this);
        String userId = sessionManager.getUserId();

        ApiClient.getApiService().getHistory(userId).enqueue(new Callback<List<Score>>() {
            @Override
            public void onResponse(Call<List<Score>> call, Response<List<Score>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allScores = response.body();
                    setupFilter();
                    updateRecyclerView(allScores);
                } else {
                    Toast.makeText(HistoryActivity.this, "Erreur serveur", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Score>> call, Throwable t) {
                Toast.makeText(HistoryActivity.this, "Erreur réseau : " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupFilter() {
        List<String> themeNames = new ArrayList<>();
        themeNames.add("Tous les thèmes"); // Option par défaut

        // Extraire les noms de thèmes uniques
        for (Score score : allScores) {
            String themeName = score.getThemeName();
            if (themeName != null && !themeName.isEmpty() && !themeNames.contains(themeName)) {
                themeNames.add(themeName);
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, themeNames);
        spinnerFilterTheme.setAdapter(adapter);

        spinnerFilterTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedTheme = themeNames.get(position);
                if (selectedTheme.equals("Tous les thèmes")) {
                    updateRecyclerView(allScores);
                } else {
                    List<Score> filtered = new ArrayList<>();
                    for (Score s : allScores) {
                        if (selectedTheme.equals(s.getThemeName())) {
                            filtered.add(s);
                        }
                    }
                    updateRecyclerView(filtered);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void updateRecyclerView(List<Score> list) {
        HistoryAdapter adapter = new HistoryAdapter(list);
        rvHistory.setAdapter(adapter);
    }
}
