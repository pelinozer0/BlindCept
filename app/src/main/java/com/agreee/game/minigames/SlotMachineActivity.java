package com.agreee.game.minigames;

import android.os.Bundle;
import android.os.Handler;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;
import java.util.Random;

public class SlotMachineActivity extends AppCompatActivity {
    private TextView tvSlot1, tvSlot2, tvSlot3;
    private Button btnSpin, btnStop1, btnStop2, btnStop3, btnAccept;
    private String[] symbols = {"✓", "✗", "✓", "⭐", "✓"};
    private Random random = new Random();
    private Handler handler = new Handler();
    private boolean spinning = false;
    private boolean[] stopped = {false, false, false};
    private int[] currentIndex = {0, 0, 0};
    private int level;

    private Runnable spinRunnable1, spinRunnable2, spinRunnable3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_slot);

        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 1);

        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));
        TextView tvTos = findViewById(R.id.tvTosText);
        tvTos.setText(Constants.TOS_TEXT_RES[level - 1]);

        tvSlot1 = findViewById(R.id.tvSlot1);
        tvSlot2 = findViewById(R.id.tvSlot2);
        tvSlot3 = findViewById(R.id.tvSlot3);
        btnSpin = findViewById(R.id.btnSpin);
        btnStop1 = findViewById(R.id.btnStop1);
        btnStop2 = findViewById(R.id.btnStop2);
        btnStop3 = findViewById(R.id.btnStop3);
        btnAccept = findViewById(R.id.btnAccept);

        // Initial state
        btnAccept.setEnabled(false);
        btnAccept.setAlpha(0.5f);
        setStopButtonsEnabled(false);

        btnSpin.setOnClickListener(v -> startSpin());

        btnStop1.setOnClickListener(v -> stopReel(0));
        btnStop2.setOnClickListener(v -> stopReel(1));
        btnStop3.setOnClickListener(v -> stopReel(2));

        btnAccept.setOnClickListener(v -> {
            setResult(RESULT_OK);
            finish();
        });

        // Decline button
        Button btnDecline = findViewById(R.id.btnDecline);
        if (btnDecline != null) {
            btnDecline.setOnClickListener(v -> {
                setResult(RESULT_CANCELED);
                finish();
            });
        }
    }

    private void startSpin() {
        if (spinning) return;
        spinning = true;
        stopped[0] = false;
        stopped[1] = false;
        stopped[2] = false;
        currentIndex[0] = random.nextInt(symbols.length);
        currentIndex[1] = random.nextInt(symbols.length);
        currentIndex[2] = random.nextInt(symbols.length);

        btnSpin.setEnabled(false);
        btnSpin.setAlpha(0.5f);
        setStopButtonsEnabled(true);
        btnAccept.setEnabled(false);
        btnAccept.setAlpha(0.5f);

        // All reels spin at same speed (380ms) - still possible to time
        spinRunnable1 = new Runnable() {
            @Override
            public void run() {
                if (!stopped[0]) {
                    currentIndex[0] = (currentIndex[0] + 1) % symbols.length;
                    tvSlot1.setText(symbols[currentIndex[0]]);
                    handler.postDelayed(this, 380);
                }
            }
        };

        spinRunnable2 = new Runnable() {
            @Override
            public void run() {
                if (!stopped[1]) {
                    currentIndex[1] = (currentIndex[1] + 1) % symbols.length;
                    tvSlot2.setText(symbols[currentIndex[1]]);
                    handler.postDelayed(this, 380);
                }
            }
        };

        spinRunnable3 = new Runnable() {
            @Override
            public void run() {
                if (!stopped[2]) {
                    currentIndex[2] = (currentIndex[2] + 1) % symbols.length;
                    tvSlot3.setText(symbols[currentIndex[2]]);
                    handler.postDelayed(this, 380);
                }
            }
        };

        handler.post(spinRunnable1);
        handler.post(spinRunnable2);
        handler.post(spinRunnable3);
    }

    private void stopReel(int reelIndex) {
        if (stopped[reelIndex]) return;
        stopped[reelIndex] = true;

        switch (reelIndex) {
            case 0:
                btnStop1.setEnabled(false);
                btnStop1.setAlpha(0.5f);
                btnStop1.setText("✔");
                break;
            case 1:
                btnStop2.setEnabled(false);
                btnStop2.setAlpha(0.5f);
                btnStop2.setText("✔");
                break;
            case 2:
                btnStop3.setEnabled(false);
                btnStop3.setAlpha(0.5f);
                btnStop3.setText("✔");
                break;
        }

        // Check if all reels stopped
        if (stopped[0] && stopped[1] && stopped[2]) {
            spinning = false;
            checkResult();
        }
    }

    private void checkResult() {
        String r1 = tvSlot1.getText().toString();
        String r2 = tvSlot2.getText().toString();
        String r3 = tvSlot3.getText().toString();

        if (r1.equals("✓") && r2.equals("✓") && r3.equals("✓")) {
            // All check marks - WIN!
            btnAccept.setEnabled(true);
            btnAccept.setAlpha(1.0f);
        } else if (r1.equals("✗") && r2.equals("✗") && r3.equals("✗")) {
            // All X - instant fail
            handler.postDelayed(() -> {
                setResult(RESULT_CANCELED);
                finish();
            }, 1500);
        } else {
            // Mixed - can retry
            btnSpin.setEnabled(true);
            btnSpin.setAlpha(1.0f);
            resetStopButtons();
        }
    }

    private void setStopButtonsEnabled(boolean enabled) {
        btnStop1.setEnabled(enabled);
        btnStop2.setEnabled(enabled);
        btnStop3.setEnabled(enabled);
        float alpha = enabled ? 1.0f : 0.5f;
        btnStop1.setAlpha(alpha);
        btnStop2.setAlpha(alpha);
        btnStop3.setAlpha(alpha);
    }

    private void resetStopButtons() {
        btnStop1.setText("DURDUR");
        btnStop2.setText("DURDUR");
        btnStop3.setText("DURDUR");
        setStopButtonsEnabled(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
