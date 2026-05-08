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
import com.example.quizapp_hamza.adapter.LeaderboardAdapter;
import com.example.quizapp_hamza.model.LeaderboardEntry;
import com.example.quizapp_hamza.network.ApiClient;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LeaderboardActivity extends AppCompatActivity {
    private RecyclerView rvLeaderboard;
    private Spinner spinnerFilterTheme;
    private List<LeaderboardEntry> allEntries = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        rvLeaderboard = findViewById(R.id.rvLeaderboard);
        spinnerFilterTheme = findViewById(R.id.spinnerFilterTheme);

        rvLeaderboard.setLayoutManager(new LinearLayoutManager(this));

        fetchLeaderboard();
    }

    private void fetchLeaderboard() {
        ApiClient.getApiService().getLeaderboard().enqueue(new Callback<List<LeaderboardEntry>>() {
            @Override
            public void onResponse(Call<List<LeaderboardEntry>> call, Response<List<LeaderboardEntry>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allEntries = response.body();
                    setupFilter();
                    updateRecyclerView(allEntries);
                } else {
                    Toast.makeText(LeaderboardActivity.this, "Erreur serveur", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<LeaderboardEntry>> call, Throwable t) {
                Toast.makeText(LeaderboardActivity.this, "Erreur réseau : " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupFilter() {
        List<String> themeNames = new ArrayList<>();
        themeNames.add("Tous les thèmes");

        // Extraire les noms de thèmes uniques
        for (LeaderboardEntry entry : allEntries) {
            String themeName = entry.getThemeName();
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
                    updateRecyclerView(allEntries);
                } else {
                    List<LeaderboardEntry> filtered = new ArrayList<>();
                    for (LeaderboardEntry e : allEntries) {
                        if (selectedTheme.equals(e.getThemeName())) {
                            filtered.add(e);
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

    private void updateRecyclerView(List<LeaderboardEntry> list) {
        LeaderboardAdapter adapter = new LeaderboardAdapter(list);
        rvLeaderboard.setAdapter(adapter);
    }
}
