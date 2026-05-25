package com.agreee.game.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;

public class CongratulationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_congratulations);

        int totalTime = getIntent().getIntExtra(Constants.EXTRA_TOTAL_TIME, 0);
        int attempts = getIntent().getIntExtra(Constants.EXTRA_ATTEMPTS, 0);

        TextView tvFinalTime = findViewById(R.id.tvFinalTime);
        TextView tvFinalAttempts = findViewById(R.id.tvFinalAttempts);
        Button btnGoScoreboard = findViewById(R.id.btnGoScoreboard);
        Button btnGoMenu = findViewById(R.id.btnGoMenu);

        tvFinalTime.setText(getString(R.string.time_format, totalTime));
        tvFinalAttempts.setText(getString(R.string.attempts_format, attempts));

        btnGoScoreboard.setOnClickListener(v -> {
            startActivity(new Intent(this, ScoreboardActivity.class));
            finish();
        });

        btnGoMenu.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainMenuActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
