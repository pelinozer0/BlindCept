package com.agreee.game.minigames;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;
import java.util.Random;

public class FinalBossActivity extends AppCompatActivity {

    private View viewTargetColor, viewUserColor;
    private SeekBar seekR, seekG, seekB;
    private TextView tvDiffPercent, tvUnlockLabel;
    private Button btnFinalAccept, btnDecline, btnKontrol;
    private Handler handler = new Handler();

    // Hedef renk (rastgele oluşturulur)
    private int targetR, targetG, targetB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_final);

        int level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 12);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));

        viewTargetColor = findViewById(R.id.viewTargetColor);
        viewUserColor   = findViewById(R.id.viewUserColor);
        tvDiffPercent   = findViewById(R.id.tvDiffPercent);
        tvUnlockLabel   = findViewById(R.id.tvUnlockLabel);
        btnFinalAccept  = findViewById(R.id.btnFinalAccept);
        btnDecline      = findViewById(R.id.btnDecline);
        btnKontrol      = findViewById(R.id.btnKontrol);
        seekR = findViewById(R.id.seekR);
        seekG = findViewById(R.id.seekG);
        seekB = findViewById(R.id.seekB);

        // Rastgele hedef renk oluştur
        Random random = new Random();
        targetR = random.nextInt(206) + 25; // 25-230 arası (çok koyu/açık olmasın)
        targetG = random.nextInt(206) + 25;
        targetB = random.nextInt(206) + 25;
        applyColorToView(viewTargetColor, Color.rgb(targetR, targetG, targetB));

        // Başlangıç kullanıcı rengi (seekbar'lardaki başlangıç değerlerine göre)
        updateUserColor();

        // SeekBar değişince güncelle
        SeekBar.OnSeekBarChangeListener colorListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateUserColor();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        seekR.setOnSeekBarChangeListener(colorListener);
        seekG.setOnSeekBarChangeListener(colorListener);
        seekB.setOnSeekBarChangeListener(colorListener);

        // Kontrol butonu — farkı hesapla, %10 altındaysa Kabul et'i aktif et
        btnKontrol.setOnClickListener(v -> {
            double diff = getDifferencePercent();
            String diffStr = String.format("%.1f%%", diff);
            tvDiffPercent.setText(diffStr);

            if (diff < 7.0) {
                // Kilidi aç ve Kabul et'e otomatik bas
                tvUnlockLabel.setText("UNLOCK");
                tvUnlockLabel.setTextColor(Color.parseColor("#43A047"));
                btnFinalAccept.setEnabled(true);
                btnFinalAccept.setAlpha(1f);
                handler.postDelayed(() -> {
                    setResult(RESULT_OK);
                    finish();
                }, 900);
            } else {
                tvUnlockLabel.setText("LOCK");
                tvUnlockLabel.setTextColor(Color.parseColor("#E53935"));
            }
        });

        // Kabul etme butonu — direkt kaybettir
        btnDecline.setOnClickListener(v -> {
            handler.postDelayed(() -> {
                setResult(RESULT_CANCELED);
                finish();
            }, 800);
        });

        // Kabul et butonu — sadece kilidi açıkken kullanılabilir (normalde otomatik basılır)
        btnFinalAccept.setOnClickListener(v -> {
            double diff = getDifferencePercent();
            if (diff < 7.0) {
                handler.postDelayed(() -> {
                    setResult(RESULT_OK);
                    finish();
                }, 800);
            }
        });
    }

    private void updateUserColor() {
        int r = seekR.getProgress();
        int g = seekG.getProgress();
        int b = seekB.getProgress();
        applyColorToView(viewUserColor, Color.rgb(r, g, b));
    }

    private void applyColorToView(View v, int color) {
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(20f);
        gd.setStroke(6, Color.BLACK);
        v.setBackground(gd);
    }

    /**
     * İki renk arasındaki farkı 0-100 arasında yüzde olarak döndürür.
     * Her kanalın max farkı 255, 3 kanal için toplam max = 765.
     */
    private double getDifferencePercent() {
        int r = seekR.getProgress();
        int g = seekG.getProgress();
        int b = seekB.getProgress();

        int diffR = Math.abs(r - targetR);
        int diffG = Math.abs(g - targetG);
        int diffB = Math.abs(b - targetB);

        double totalDiff = diffR + diffG + diffB; // max 765
        return (totalDiff / 765.0) * 100.0;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
