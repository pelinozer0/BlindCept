package com.agreee.game.minigames;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;
import java.util.*;

public class SimonSaysActivity extends AppCompatActivity {
    private Button btnRed, btnBlue, btnGreen, btnYellow;
    private Button[] colorButtons;
    private int[] colors;
    private int[] lightColors;
    private Button btnAccept, btnDecline;
    private ArrayList<Integer> sequence = new ArrayList<>();
    private int playerIndex = 0;
    private int round = 1;
    private final int ROUNDS_TO_WIN = 5;
    private boolean inputEnabled = false;
    private Handler handler = new Handler();
    private int level;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_simon);

        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 11);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));

        btnRed = findViewById(R.id.btnSimonRed);
        btnBlue = findViewById(R.id.btnSimonBlue);
        btnGreen = findViewById(R.id.btnSimonGreen);
        btnYellow = findViewById(R.id.btnSimonYellow);
        btnAccept = findViewById(R.id.btnSimonAccept);
        btnDecline = findViewById(R.id.btnSimonDecline);

        btnDecline.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        btnAccept.setOnClickListener(v -> {
            if (btnAccept.isEnabled()) {
                setResult(RESULT_OK);
                finish();
            }
        });

        colorButtons = new Button[]{btnRed, btnBlue, btnGreen, btnYellow};
        colors = new int[]{
                Color.parseColor("#FF1744"), Color.parseColor("#2979FF"),
                Color.parseColor("#00E676"), Color.parseColor("#FFEA00")
        };
        lightColors = new int[]{
                Color.parseColor("#FF8A80"), Color.parseColor("#82B1FF"),
                Color.parseColor("#B9F6CA"), Color.parseColor("#FFFF8D")
        };

        for (int i = 0; i < 4; i++) {
            setButtonColor(colorButtons[i], colors[i]);
            final int idx = i;
            colorButtons[i].setOnClickListener(v -> onColorPressed(idx));
        }

        // Start first round
        handler.postDelayed(this::nextRound, 700);
    }

    private void nextRound() {
        inputEnabled = false;
        playerIndex = 0;
        sequence.add(new Random().nextInt(4));

        // Play sequence
        for (int i = 0; i < sequence.size(); i++) {
            final int color = sequence.get(i);
            handler.postDelayed(() -> flashButton(color), (i + 1) * 420L);
        }

        handler.postDelayed(() -> inputEnabled = true, (sequence.size() + 1) * 420L);
    }

    private void setButtonColor(Button btn, int color) {
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(30f);
        gd.setStroke(4, Color.BLACK); // Added border
        btn.setBackground(gd);
    }

    private void flashButton(int idx) {
        setButtonColor(colorButtons[idx], lightColors[idx]);
        handler.postDelayed(() -> setButtonColor(colorButtons[idx], colors[idx]), 220);
    }

    private void onColorPressed(int idx) {
        if (!inputEnabled) return;

        flashButton(idx);

        if (idx == sequence.get(playerIndex)) {
            playerIndex++;
            if (playerIndex >= sequence.size()) {
                round++;
                if (round > ROUNDS_TO_WIN) {
                    inputEnabled = false;
                    btnAccept.setEnabled(true);
                    btnAccept.setAlpha(1.0f);
                    btnAccept.setBackgroundResource(R.drawable.btn_accept_bg);
                    btnAccept.setTextColor(Color.WHITE);
                } else {
                    handler.postDelayed(this::nextRound, 750);
                }
            }
        } else {
            inputEnabled = false;
            handler.postDelayed(() -> {
                setResult(RESULT_CANCELED);
                finish();
            }, 1500);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
