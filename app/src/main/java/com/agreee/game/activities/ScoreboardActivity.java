package com.agreee.game.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.adapters.ScoreAdapter;
import com.agreee.game.database.ScoreDao;
import com.agreee.game.models.Score;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.agreee.game.api.ApiClient;
import com.agreee.game.api.ApiService;

public class ScoreboardActivity extends AppCompatActivity {
    private ScoreDao scoreDao;
    private ScoreAdapter scoreAdapter;
    private ListView listView;
    private TextView tvEmpty;
    private List<Score> currentScores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scoreboard);

        scoreDao = new ScoreDao(this);
        listView = findViewById(R.id.lvScores);
        tvEmpty = findViewById(R.id.tvEmpty);
        Spinner spinnerFilter = findViewById(R.id.spinnerFilter);
        Button btnBack = findViewById(R.id.btnScoreBack);

        // Önce yerel skorları yükle (çevrimdışı destek)
        currentScores = scoreDao.getAllScores();
        scoreAdapter = new ScoreAdapter(this, currentScores.isEmpty() ? new ArrayList<>() : currentScores);
        listView.setAdapter(scoreAdapter);
        updateEmptyState(currentScores);

        // Sonra global skorları çek
        fetchGlobalScores();

        // Filter spinner
        ArrayAdapter<CharSequence> filterAdapter = ArrayAdapter.createFromResource(this,
                R.array.score_filters, android.R.layout.simple_spinner_item);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                List<Score> filtered;
                switch (position) {
                    case 1: 
                        filtered = scoreDao.getTodayScores(); 
                        scoreAdapter.updateScores(filtered);
                        updateEmptyState(filtered);
                        break;
                    case 2: 
                        filtered = scoreDao.getWeekScores(); 
                        scoreAdapter.updateScores(filtered);
                        updateEmptyState(filtered);
                        break;
                    default: 
                        // "Tümü" seçildiğinde global skorları tekrar çekmeyi dene
                        fetchGlobalScores();
                        break;
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void fetchGlobalScores() {
        ApiService apiService = ApiClient.getApiService();
        apiService.getScores().enqueue(new Callback<List<Score>>() {
            @Override
            public void onResponse(Call<List<Score>> call, Response<List<Score>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentScores = response.body();
                    scoreAdapter.updateScores(currentScores);
                    updateEmptyState(currentScores);
                    Toast.makeText(ScoreboardActivity.this, "Dünya Sıralaması Yüklendi", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Score>> call, Throwable t) {
                Toast.makeText(ScoreboardActivity.this, "API'ye ulaşılamadı. Yerel skorlar gösteriliyor.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateEmptyState(List<Score> scores) {
        tvEmpty.setVisibility(scores.isEmpty() ? View.VISIBLE : View.GONE);
        listView.setVisibility(scores.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
