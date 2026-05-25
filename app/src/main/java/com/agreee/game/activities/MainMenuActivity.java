package com.agreee.game.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.PreferenceManager;

public class MainMenuActivity extends AppCompatActivity {
    private PreferenceManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        prefManager = new PreferenceManager(this);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Hoş geldin, " + prefManager.getUsername() + "!");

        findViewById(R.id.btnPlay).setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnScoreboard).setOnClickListener(v ->
                startActivity(new Intent(this, ScoreboardActivity.class)));

        findViewById(R.id.btnSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            prefManager.clearLoginState();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        // Prevent going back to login
        moveTaskToBack(true);
    }
}
