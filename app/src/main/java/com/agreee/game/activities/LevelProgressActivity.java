package com.agreee.game.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.agreee.game.R;
import com.agreee.game.utils.Constants;

public class LevelProgressActivity extends AppCompatActivity {
    public static final String EXTRA_CURRENT_LEVEL = "current_level";

    private final String[] clauseNames = {
            "Kullanici Haklari",
            "KVKK Haklari",
            "Gizlilik Esaslari",
            "Veri Isleme Izni",
            "Hesap Guvenligi",
            "Kullanim Sinirlari",
            "Sozlesme Degisikligi",
            "Fikri Mulkiyet",
            "Reklam Izinleri",
            "Onay Beyani",
            "Destek Sartlari",
            "Son Kabul Metni"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_progress);

        int currentLevel = getIntent().getIntExtra(EXTRA_CURRENT_LEVEL, 1);

        LinearLayout container = findViewById(R.id.levelListContainer);
        ProgressBar progressBar = findViewById(R.id.progressBar);
        TextView tvPercent = findViewById(R.id.tvProgressPercent);
        TextView tvTitle = findViewById(R.id.tvProgressTitle);
        Button btnContinue = findViewById(R.id.btnContinue);

        int completedLevels = currentLevel - 1;
        progressBar.setProgress(completedLevels);
        tvPercent.setText(completedLevels + " / 12 madde onaylandi (" + (completedLevels * 100 / 12) + "%)");
        tvPercent.setTextSize(15);

        if (currentLevel > Constants.TOTAL_LEVELS) {
            tvTitle.setText("Tum Maddeler Tamamlandi");
            btnContinue.setText("Sonuclari Gor");
        } else {
            tvTitle.setText("Siradaki Madde " + currentLevel);
            btnContinue.setText("Madde " + currentLevel + " Devam Et");
        }
        tvTitle.setTextSize(21);

        android.graphics.Typeface quicksand = ResourcesCompat.getFont(this, R.font.quicksand);

        for (int i = 0; i < Constants.TOTAL_LEVELS; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(12, 9, 12, 9);

            boolean isCompleted = (i + 1) < currentLevel;
            boolean isCurrent = (i + 1) == currentLevel;

            if (isCurrent) {
                row.setBackgroundColor(Color.parseColor("#E3F2FD"));
            } else if (isCompleted) {
                row.setBackgroundColor(Color.parseColor("#E8F5E9"));
            }

            TextView tvNumber = new TextView(this);
            tvNumber.setText("Madde " + (i + 1));
            tvNumber.setTextSize(14);
            tvNumber.setGravity(Gravity.CENTER_VERTICAL);
            tvNumber.setSingleLine(true);
            tvNumber.setTypeface(quicksand, android.graphics.Typeface.BOLD);
            tvNumber.setWidth(dp(82));
            row.addView(tvNumber);

            TextView tvName = new TextView(this);
            tvName.setText(clauseNames[i]);
            tvName.setTextSize(16);
            tvName.setSingleLine(true);
            tvName.setIncludeFontPadding(false);
            tvName.setTypeface(quicksand, android.graphics.Typeface.BOLD);
            tvName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            int textColor;
            if (isCompleted) {
                textColor = Color.parseColor("#4CAF50");
            } else if (isCurrent) {
                textColor = Color.parseColor("#1565C0");
            } else {
                textColor = Color.parseColor("#757575");
            }
            tvNumber.setTextColor(textColor);
            tvName.setTextColor(textColor);
            row.addView(tvName);

            final int targetLevel = i + 1;
            row.setClickable(true);
            row.setOnClickListener(v -> {
                android.content.Intent data = new android.content.Intent();
                data.putExtra("debug_level", targetLevel);
                setResult(RESULT_OK, data);
                Toast.makeText(this, "Madde " + targetLevel + " aciliyor", Toast.LENGTH_SHORT).show();
                finish();
            });

            container.addView(row);
            if (i < Constants.TOTAL_LEVELS - 1) {
                View divider = new View(this);
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1));
                divider.setBackgroundColor(Color.parseColor("#E0E0E0"));
                container.addView(divider);
            }
        }

        btnContinue.setOnClickListener(v -> {
            setResult(RESULT_OK);
            finish();
        });
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_OK);
        finish();
    }
}
