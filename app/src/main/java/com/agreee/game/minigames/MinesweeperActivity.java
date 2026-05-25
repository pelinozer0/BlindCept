package com.agreee.game.minigames;

import android.os.Bundle;
import android.os.Handler;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;

public class MinesweeperActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_minesweeper);

        int level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 8);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));

        Button btnPara = findViewById(R.id.btnPara);
        Button btnAsk = findViewById(R.id.btnAsk);

        if (Math.random() < 0.75) {
            LinearLayout parent = (LinearLayout) btnPara.getParent();
            parent.removeView(btnPara);
            parent.removeView(btnAsk);
            parent.addView(btnAsk);
            parent.addView(btnPara);
        }

        // Aşk → robot değil → geçti (RESULT_OK)
        btnAsk.setOnClickListener(v -> {
            new Handler().postDelayed(() -> {
                setResult(RESULT_OK);
                finish();
            }, 800);
        });

        // Para → robot → kaybetti (RESULT_CANCELED)
        btnPara.setOnClickListener(v -> {
            new Handler().postDelayed(() -> {
                setResult(RESULT_CANCELED);
                finish();
            }, 800);
        });
    }
}
