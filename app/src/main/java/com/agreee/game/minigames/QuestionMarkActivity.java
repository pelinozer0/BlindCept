package com.agreee.game.minigames;

import android.animation.*;
import android.os.Bundle;
import android.os.Handler;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;
import java.util.*;

public class QuestionMarkActivity extends AppCompatActivity {
    private Button[] buttons = new Button[12];
    private int acceptIndex;
    private boolean canClick = false;
    private GridLayout gridLayout;
    private int level;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_questionmark);

        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 4);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));

        gridLayout = findViewById(R.id.gridButtons);
        acceptIndex = new Random().nextInt(12);

        for (int i = 0; i < 12; i++) {
            Button btn = new Button(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = (int)(80 * getResources().getDisplayMetrics().density); // Fixed height 80dp
            params.columnSpec = GridLayout.spec(i % 3, 1f);
            params.rowSpec = GridLayout.spec(i / 3);
            params.setMargins(4, 4, 4, 4);
            btn.setLayoutParams(params);
            btn.setTextSize(18f);

            if (i == acceptIndex) {
                btn.setText("Kabul et");
                btn.setBackgroundResource(R.drawable.btn_accept_bg);
                btn.setTextColor(android.graphics.Color.WHITE);
            } else {
                btn.setText("Kabul etme");
                btn.setBackgroundResource(R.drawable.btn_decline_bg);
                btn.setTextColor(android.graphics.Color.WHITE);
            }

            final int index = i;
            btn.setOnClickListener(v -> onButtonClicked(index));
            buttons[i] = btn;
            gridLayout.addView(btn);
        }

        // Step 1: Show labels for 2 seconds
        // Step 2: All turn to "?" 
        // Step 3: Shuffle "?" buttons with animation - track with eyes!
        handler.postDelayed(() -> {
            turnAllToQuestionMark();
            handler.postDelayed(this::startShuffling, 800);
        }, 1700);
    }

    private void turnAllToQuestionMark() {
        for (int i = 0; i < 12; i++) {
            buttons[i].setText("?");
            buttons[i].setBackgroundResource(R.drawable.btn_retro_bg);
            buttons[i].setTextColor(android.graphics.Color.parseColor("#1A1A1A"));
            buttons[i].setTextSize(20);
        }
    }

    private void startShuffling() {
        Random random = new Random();
        int totalSwaps = 11;
        final int[] swapCount = {0};

        Runnable swapRunnable = new Runnable() {
            @Override
            public void run() {
                if (swapCount[0] >= totalSwaps) {
                    canClick = true;
                    return;
                }

                int a = random.nextInt(12);
                int b;
                do { b = random.nextInt(12); } while (b == a);

                // Make sure accept button is involved in some swaps
                if (swapCount[0] < 4 && random.nextBoolean()) {
                    a = acceptIndex;
                    do { b = random.nextInt(12); } while (b == a);
                }

                animateSwap(a, b);
                swapCount[0]++;
                handler.postDelayed(this, 460); // faster swaps
            }
        };

        handler.post(swapRunnable);
    }

    private void animateSwap(int indexA, int indexB) {
        Button btnA = buttons[indexA];
        Button btnB = buttons[indexB];

        float axInParent = btnA.getX();
        float ayInParent = btnA.getY();
        float bxInParent = btnB.getX();
        float byInParent = btnB.getY();

        // Highlight the two swapping buttons
        btnA.setScaleX(1.1f);
        btnA.setScaleY(1.1f);
        btnB.setScaleX(1.1f);
        btnB.setScaleY(1.1f);

        ObjectAnimator moveAx = ObjectAnimator.ofFloat(btnA, "translationX", 0, bxInParent - axInParent);
        ObjectAnimator moveAy = ObjectAnimator.ofFloat(btnA, "translationY", 0, byInParent - ayInParent);
        ObjectAnimator moveBx = ObjectAnimator.ofFloat(btnB, "translationX", 0, axInParent - bxInParent);
        ObjectAnimator moveBy = ObjectAnimator.ofFloat(btnB, "translationY", 0, ayInParent - byInParent);

        AnimatorSet animSet = new AnimatorSet();
        animSet.playTogether(moveAx, moveAy, moveBx, moveBy);
        animSet.setDuration(330);

        animSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                btnA.setTranslationX(0);
                btnA.setTranslationY(0);
                btnB.setTranslationX(0);
                btnB.setTranslationY(0);
                btnA.setScaleX(1f);
                btnA.setScaleY(1f);
                btnB.setScaleX(1f);
                btnB.setScaleY(1f);

                // Swap in array
                gridLayout.removeAllViews();
                Button temp = buttons[indexA];
                buttons[indexA] = buttons[indexB];
                buttons[indexB] = temp;

                if (indexA == acceptIndex) acceptIndex = indexB;
                else if (indexB == acceptIndex) acceptIndex = indexA;

                for (int i = 0; i < 12; i++) {
                    GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                    params.width = 0;
                    params.height = (int)(80 * getResources().getDisplayMetrics().density);
                    params.columnSpec = GridLayout.spec(i % 3, 1f);
                    params.rowSpec = GridLayout.spec(i / 3);
                    params.setMargins(4, 4, 4, 4);
                    buttons[i].setLayoutParams(params);
                    final int idx = i;
                    buttons[i].setOnClickListener(v -> onButtonClicked(idx));
                    gridLayout.addView(buttons[i]);
                }
            }
        });
        animSet.start();
    }

    private void onButtonClicked(int index) {
        if (!canClick) return;
        canClick = false;

        if (index == acceptIndex) {
            buttons[index].setText("Kabul et ✅");
            buttons[index].setBackgroundResource(R.drawable.btn_accept_bg);
            buttons[index].setTextColor(android.graphics.Color.WHITE);
            buttons[index].setTextSize(16); // Keeping it readable
            handler.postDelayed(() -> {
                setResult(RESULT_OK);
                finish();
            }, 800);
        } else {
            buttons[index].setText("❌");
            buttons[index].setBackgroundResource(R.drawable.btn_decline_bg);
            buttons[index].setTextColor(android.graphics.Color.WHITE);
            buttons[acceptIndex].setText("Kabul et ✅");
            buttons[acceptIndex].setBackgroundResource(R.drawable.btn_accept_bg);
            buttons[acceptIndex].setTextColor(android.graphics.Color.WHITE);
            buttons[acceptIndex].setTextSize(16); // Keeping it readable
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
