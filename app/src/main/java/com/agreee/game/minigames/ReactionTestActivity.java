package com.agreee.game.minigames;

import android.os.Bundle;
import android.os.Handler;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;
import java.util.Random;

public class ReactionTestActivity extends AppCompatActivity {
    private FrameLayout bgFrame;
    private Button btnReact;
    private TextView tvStatus;
    private SeekBar seekReaction;
    private boolean greenShown = false;
    private boolean tooEarly = false;
    private long greenTime;
    private int level;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_reaction);

        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 9);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));

        bgFrame = findViewById(R.id.reactionBg);
        btnReact = findViewById(R.id.btnReact);
        tvStatus = findViewById(R.id.tvReactionStatus);
        seekReaction = findViewById(R.id.seekReaction);
        seekReaction.setMax(100);
        seekReaction.setEnabled(false);

        bgFrame.setBackgroundColor(getResources().getColor(R.color.game_red));
        tvStatus.setText("Bekle...");
        btnReact.setText(getString(R.string.kabul_et));

        // Random delay before turning green
        int delay = 2000 + new Random().nextInt(4000);

        btnReact.setOnClickListener(v -> {
            if (!greenShown) {
                tooEarly = true;
                tvStatus.setText("ÇOK ERKEN! 😤");
                new Handler().postDelayed(() -> {
                    setResult(RESULT_CANCELED);
                    finish();
                }, 1500);
            } else {
                long reaction = System.currentTimeMillis() - greenTime;
                int progress = Math.max(0, 100 - (int)(reaction / 10));
                seekReaction.setProgress(progress);

                if (reaction < 420) {
                    tvStatus.setText("Harika! " + reaction + "ms 🎉");
                    new Handler().postDelayed(() -> {
                        setResult(RESULT_OK);
                        finish();
                    }, 1000);
                } else {
                    tvStatus.setText("Çok yavaş! " + reaction + "ms 😴");
                    new Handler().postDelayed(() -> {
                        setResult(RESULT_CANCELED);
                        finish();
                    }, 1500);
                }
            }
        });

        new Handler().postDelayed(() -> {
            if (!tooEarly) {
                greenShown = true;
                greenTime = System.currentTimeMillis();
                bgFrame.setBackgroundColor(getResources().getColor(R.color.game_green));
                tvStatus.setText("ŞİMDİ BAS! 💚");

                // Auto-fail after 2 seconds
                new Handler().postDelayed(() -> {
                    if (greenShown && !isFinishing()) {
                        tvStatus.setText("Çok geç! ⏰");
                        new Handler().postDelayed(() -> {
                            setResult(RESULT_CANCELED);
                            finish();
                        }, 1000);
                    }
                }, 1600);
            }
        }, delay);
    }
}
