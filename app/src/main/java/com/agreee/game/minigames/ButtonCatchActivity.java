package com.agreee.game.minigames;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;
import java.util.Random;

public class ButtonCatchActivity extends AppCompatActivity {
    private Button btnAccept, btnDecline;
    private SeekBar seekTimer;
    private FrameLayout gameArea;
    private Random random = new Random();
    private CountDownTimer timer;
    private Handler handler = new Handler();
    private int jumpCount = 0;
    private int level;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_buttoncatch);

        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 2);

        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));
        TextView tvTos = findViewById(R.id.tvTosText);
        tvTos.setText(Constants.TOS_TEXT_RES[level - 1]);

        gameArea = findViewById(R.id.gameArea);
        btnAccept = findViewById(R.id.btnCatchAccept);
        btnDecline = findViewById(R.id.btnCatchDecline);
        seekTimer = findViewById(R.id.seekTimer);
        seekTimer.setMax(100);
        seekTimer.setProgress(100);
        seekTimer.setEnabled(false);

        btnAccept.setOnClickListener(v -> {
            if (timer != null) timer.cancel();
            setResult(RESULT_OK);
            finish();
        });

        btnDecline.setOnClickListener(v -> {
            if (timer != null) timer.cancel();
            setResult(RESULT_CANCELED);
            finish();
        });

        // Start button jumping - gets faster over time!
        Runnable jumpRunnable = new Runnable() {
            @Override
            public void run() {
                moveButtonRandomly();
                jumpCount++;
                // Gets faster: starts at 520ms, speeds up to 240ms
                int delay = Math.max(240, 520 - jumpCount * 20);
                handler.postDelayed(this, delay + random.nextInt(200));

                // Move decline button to block occasionally
                if (jumpCount % 2 == 0) {
                    moveDeclineRandomly();
                }
            }
        };

        gameArea.post(() -> {
            handler.postDelayed(jumpRunnable, 500);

            // Countdown timer - 8 seconds
            timer = new CountDownTimer(8000, 100) {
                @Override
                public void onTick(long millisUntilFinished) {
                    seekTimer.setProgress((int) (millisUntilFinished * 100 / 8000));
                }

                @Override
                public void onFinish() {
                    seekTimer.setProgress(0);
                    handler.removeCallbacksAndMessages(null);
                    new Handler().postDelayed(() -> {
                        setResult(RESULT_CANCELED);
                        finish();
                    }, 1000);
                }
            }.start();
        });
    }

    private void moveButtonRandomly() {
        int maxX = gameArea.getWidth() - btnAccept.getWidth();
        int maxY = gameArea.getHeight() - btnAccept.getHeight();
        if (maxX > 0 && maxY > 0) {
            btnAccept.setX(random.nextInt(maxX));
            btnAccept.setY(random.nextInt(maxY));
        }
    }

    private void moveDeclineRandomly() {
        int maxX = gameArea.getWidth() - btnDecline.getWidth();
        int maxY = gameArea.getHeight() - btnDecline.getHeight();
        if (maxX > 0 && maxY > 0) {
            btnDecline.setX(random.nextInt(maxX));
            btnDecline.setY(random.nextInt(maxY));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
        handler.removeCallbacksAndMessages(null);
    }
}
