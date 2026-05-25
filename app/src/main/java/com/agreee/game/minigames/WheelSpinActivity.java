package com.agreee.game.minigames;

import android.os.Bundle;
import android.os.Handler;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;
import java.util.Random;

public class WheelSpinActivity extends AppCompatActivity {
    private ProgressBar progressBar;
    private Button btnLeft, btnRight;
    private int progress = 0;
    private int level;
    private boolean isAcceptOnRight = true;
    private Random random = new Random();
    private boolean isGameOver = false;

    // Track when to swap buttons
    private int nextSwapTarget = 14;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_wheel);

        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 6);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));
        
        TextView tvTosText = findViewById(R.id.tvTosText);
        String customTos = "(1) Bu sözleşmeyi kabul etmeniz durumunda tüm kişisel haklarınızdan feragat edersiniz.\n\n" +
                "(2) Şakaydı veya derin bir anlam yok gibi bahaneler hiçbir yasal zeminde kabul edilmez.\n\n" + 
                "(3) Bu kişisel verileri silme büyüsünü aile ya da arkadaşlarınız tarafından açıkça görülür.\n\n" +
                "(4) Şirketimiz sizin yerinize dilediği gibi finansal işlem yapma yetkisine tam anlamıyla sahip olacaktır.\n\n" +
                "(5) Tüm sorumluluk tamamen reddedilir ve kullanıcı bu uygulamayı tamamen kendi riskine bağlı olarak kullanır.\n\n" +
                "(6) Oyunu oynadığınız süre boyunca cihazınızın tüm arka plan verileri incelenebilir.";
        tvTosText.setText(customTos);

        progressBar = findViewById(R.id.progressBar);
        btnLeft = findViewById(R.id.btnLeft);
        btnRight = findViewById(R.id.btnRight);

        setupButtons();
    }

    private void setupButtons() {
        btnLeft.setOnClickListener(v -> handleButtonClick(false));
        btnRight.setOnClickListener(v -> handleButtonClick(true));
        updateButtonUI();
    }

    private void handleButtonClick(boolean isRightButton) {
        if (isGameOver) return;

        boolean clickedAccept = (isRightButton && isAcceptOnRight) || (!isRightButton && !isAcceptOnRight);

        if (clickedAccept) {
            progress += 3;
            progressBar.setProgress(progress);

            if (progress >= 100) {
                isGameOver = true;
                btnLeft.setEnabled(false);
                btnRight.setEnabled(false);
                new Handler().postDelayed(() -> {
                    setResult(RESULT_OK);
                    finish();
                }, 1000);
            } else if (progress >= nextSwapTarget) {
                // Trap! Swap the buttons instantly
                isAcceptOnRight = !isAcceptOnRight;
                updateButtonUI();
                
                // Set the next swap target randomly (between 10% and 25% away)
                nextSwapTarget = progress + 7 + random.nextInt(10);
            }
        } else {
            // Clicked decline (probably because they were spamming and it swapped)
            isGameOver = true;
            btnLeft.setEnabled(false);
            btnRight.setEnabled(false);
            new Handler().postDelayed(() -> {
                setResult(RESULT_CANCELED);
                finish();
            }, 1500);
        }
    }

    private void updateButtonUI() {
        if (isAcceptOnRight) {
            btnLeft.setText(R.string.kabul_etme);
            btnLeft.setBackgroundResource(R.drawable.btn_decline_bg);
            btnRight.setText(R.string.kabul_et);
            btnRight.setBackgroundResource(R.drawable.btn_accept_bg);
        } else {
            btnLeft.setText(R.string.kabul_et);
            btnLeft.setBackgroundResource(R.drawable.btn_accept_bg);
            btnRight.setText(R.string.kabul_etme);
            btnRight.setBackgroundResource(R.drawable.btn_decline_bg);
        }
    }
}
