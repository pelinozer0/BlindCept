package com.agreee.game.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.database.ScoreDao;
import com.agreee.game.minigames.*;
import com.agreee.game.utils.Constants;
import com.agreee.game.utils.PreferenceManager;

public class GameActivity extends AppCompatActivity {
    private int currentLevel = 1;
    private int attempts = 0;
    private long startTime;
    private TextView tvLevel, tvTimer;
    private PreferenceManager prefManager;
    private ScoreDao scoreDao;

    private final Class<?>[] MINIGAME_CLASSES = {
            SlotMachineActivity.class,    // 1
            ButtonCatchActivity.class,    // 2
            FlappyAgreeActivity.class,    // 3
            QuestionMarkActivity.class,   // 4
            HiddenButtonActivity.class,   // 5
            WheelSpinActivity.class,      // 6
            PopupTrapActivity.class,      // 7
            MinesweeperActivity.class,    // 8
            ReactionTestActivity.class,   // 9
            CheckboxTrapActivity.class,   // 10
            SimonSaysActivity.class,      // 11
            FinalBossActivity.class       // 12
    };

    private ActivityResultLauncher<Intent> miniGameLauncher;
    private ActivityResultLauncher<Intent> progressLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        prefManager = new PreferenceManager(this);
        scoreDao = new ScoreDao(this);

        tvLevel = findViewById(R.id.tvLevel);
        tvTimer = findViewById(R.id.tvTimer);

        miniGameLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        currentLevel++;
                        updateUI();
                        if (currentLevel > Constants.TOTAL_LEVELS) {
                            onGameComplete();
                        } else {
                            // Show progress screen before next level
                            showProgressScreen();
                        }
                    } else {
                        onGameFail();
                    }
                }
        );

        progressLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getData() != null && result.getData().hasExtra("debug_level")) {
                        currentLevel = result.getData().getIntExtra("debug_level", currentLevel);
                        updateUI();
                    }
                    // After progress screen, launch the next mini game (or debug selected one)
                    launchCurrentLevel();
                }
        );

        startTime = SystemClock.elapsedRealtime();
        updateUI();

        // Show initial progress screen for level 1
        showProgressScreen();
    }

    private void showProgressScreen() {
        Intent intent = new Intent(this, LevelProgressActivity.class);
        intent.putExtra(LevelProgressActivity.EXTRA_CURRENT_LEVEL, currentLevel);
        progressLauncher.launch(intent);
    }

    private void launchCurrentLevel() {
        if (currentLevel >= 1 && currentLevel <= MINIGAME_CLASSES.length) {
            Intent intent = new Intent(this, MINIGAME_CLASSES[currentLevel - 1]);
            intent.putExtra(Constants.EXTRA_LEVEL, currentLevel);
            miniGameLauncher.launch(intent);
        }
    }

    private void updateUI() {
        tvLevel.setText(String.format(getString(R.string.level_format), currentLevel));
        long elapsed = (SystemClock.elapsedRealtime() - startTime) / 1000;
        tvTimer.setText(String.format(getString(R.string.time_format), (int) elapsed));
    }

    private void onGameComplete() {
        int totalTime = (int) ((SystemClock.elapsedRealtime() - startTime) / 1000);
        scoreDao.insertScore(prefManager.getUserId(), totalTime, 12, attempts, true);
        
        postScoreToApi(12, totalTime, attempts, true);

        Intent intent = new Intent(this, CongratulationsActivity.class);
        intent.putExtra(Constants.EXTRA_TOTAL_TIME, totalTime);
        intent.putExtra(Constants.EXTRA_ATTEMPTS, attempts);
        startActivity(intent);
        finish();
    }

    private void onGameFail() {
        attempts++;
        int totalTime = (int) ((SystemClock.elapsedRealtime() - startTime) / 1000);
        scoreDao.insertScore(prefManager.getUserId(), totalTime, currentLevel, attempts, false);

        postScoreToApi(currentLevel, totalTime, attempts, false);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.game_over))
                .setMessage(getString(R.string.game_over_msg))
                .setPositiveButton(getString(R.string.btn_retry), (d, w) -> {
                    currentLevel = 1;
                    startTime = SystemClock.elapsedRealtime();
                    updateUI();
                    showProgressScreen();
                })
                .setNegativeButton(getString(R.string.btn_back), (d, w) -> finish())
                .setCancelable(false)
                .create();
        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(getDrawable(R.drawable.game_over_dialog_bg));
            }
        });
        dialog.show();
    }

    private void postScoreToApi(int level, int time, int attemptsCount, boolean completed) {
        com.agreee.game.api.ApiService apiService = com.agreee.game.api.ApiClient.getApiService();
        com.agreee.game.models.Score score = new com.agreee.game.models.Score();
        score.setUserId(prefManager.getUserId());
        score.setUsername(prefManager.getUsername());
        score.setMaxLevel(level);
        score.setTotalTime(time);
        score.setAttempts(attemptsCount);
        score.setCompleted(completed);

        apiService.postScore(score).enqueue(new retrofit2.Callback<com.agreee.game.models.Score>() {
            @Override
            public void onResponse(retrofit2.Call<com.agreee.game.models.Score> call, retrofit2.Response<com.agreee.game.models.Score> response) {
                // Arka planda senkronizasyon başarılı, kullanıcıya bildirmeye gerek yok
            }

            @Override
            public void onFailure(retrofit2.Call<com.agreee.game.models.Score> call, Throwable t) {
                // Senkronizasyon başarısız oldu ancak veri yerel veritabanında güvende
            }
        });
    }
}
