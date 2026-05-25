package com.agreee.game.minigames;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.agreee.game.R;
import com.agreee.game.utils.Constants;

import java.util.Random;

public class PopupTrapActivity extends AppCompatActivity {
    private int level;
    private int popupsToClose = 0;
    private final int totalPopups = 45;
    private int trapPopupIndex;
    private int currentX = 50;
    private int currentY = 100;
    private boolean challengeStarted = false;
    private boolean challengeCleared = false;
    private boolean failed = false;
    private final Handler handler = new Handler();

    private FrameLayout popupRoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_popup);

        popupRoot = findViewById(R.id.popupRoot);
        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 7);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Sozlesmeyi Onayla", level));

        Button btnAccept = findViewById(R.id.btnPopupAccept);
        btnAccept.setOnClickListener(v -> {
            if (challengeCleared) {
                setResult(RESULT_OK);
                finish();
                return;
            }

            if (!challengeStarted) {
                challengeStarted = true;
                btnAccept.setEnabled(false);
                btnAccept.setAlpha(0.5f);
                spawnPopups();
            }
        });
    }

    public void onDeclineClick(View view) {
        setResult(RESULT_CANCELED);
        finish();
    }

    private void spawnPopups() {
        Random random = new Random();
        popupsToClose = totalPopups;

        currentX = 50;
        currentY = 100;
        trapPopupIndex = random.nextInt(totalPopups);

        for (int i = 0; i < totalPopups; i++) {
            final boolean isTrap = (i == trapPopupIndex);
            handler.postDelayed(() -> showPopup(isTrap), i * 100L);
        }
    }

    private void showPopup(boolean isTrap) {
        if (failed || challengeCleared) {
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_error_popup, popupRoot, false);
        dialogView.setClipToOutline(true);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        int popupWidth = Math.min(800, screenWidth - 80);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                popupWidth,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );

        params.leftMargin = currentX;
        params.topMargin = currentY;

        currentX += 40;
        currentY += 50;

        if (currentX > screenWidth - popupWidth - 50) currentX = 50;
        if (currentY > screenHeight - 650) currentY = 100;

        dialogView.setLayoutParams(params);

        TextView btnTitleClose = dialogView.findViewById(R.id.btnTitleClose);
        Button btnPopupAction = dialogView.findViewById(R.id.btnPopupAction);

        if (isTrap) {
            btnPopupAction.setText("Kabul etme");
            btnPopupAction.setBackgroundColor(Color.parseColor("#9E9E9E"));
            btnPopupAction.setOnClickListener(v -> failTrap());

            btnTitleClose.setTextColor(Color.WHITE);
            btnTitleClose.setBackgroundResource(R.drawable.close_button_bg);
            btnTitleClose.setOnClickListener(v -> handleSafeClose(dialogView));
        } else {
            btnPopupAction.setText("Kapat");
            btnPopupAction.setBackgroundColor(Color.parseColor("#9E9E9E"));
            btnPopupAction.setOnClickListener(v -> handleSafeClose(dialogView));
            btnTitleClose.setTextColor(Color.WHITE);
            btnTitleClose.setBackgroundResource(R.drawable.close_button_bg);
            btnTitleClose.setOnClickListener(v -> handleSafeClose(dialogView));
        }

        popupRoot.addView(dialogView);
    }

    private void failTrap() {
        failed = true;
        handler.removeCallbacksAndMessages(null);
        popupRoot.removeAllViews();
        handler.postDelayed(() -> {
            setResult(RESULT_CANCELED);
            finish();
        }, 1000);
    }

    private void handleSafeClose(View dialogView) {
        if (dialogView.getParent() == null || failed || challengeCleared) {
            return;
        }

        popupRoot.removeView(dialogView);
        popupsToClose--;

        if (popupsToClose == 0) {
            challengeCleared = true;
            Button btnAccept = findViewById(R.id.btnPopupAccept);
            btnAccept.setEnabled(true);
            btnAccept.setAlpha(1.0f);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (popupRoot != null) {
            popupRoot.removeAllViews();
        }
    }
}
