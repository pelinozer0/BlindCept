package com.agreee.game.minigames;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.agreee.game.R;
import com.agreee.game.utils.Constants;

public class CheckboxTrapActivity extends AppCompatActivity {

    private static final int CB_COUNT = 10;
    private final CheckBox[] checkboxes = new CheckBox[CB_COUNT];
    private Button btnAccept, btnDeclineTrap, btnDeclineBottom;
    private int checkedCount = 0;
    private final Handler handler = new Handler();
    private float lastTouchX = 0;
    private float lastTouchY = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_checkbox);

        int level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 10);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));

        GridLayout cbContainer = findViewById(R.id.cbContainer);
        TextView tvClauses = findViewById(R.id.tvClauses);
        btnAccept = findViewById(R.id.btnCheckAccept);
        btnDeclineTrap = findViewById(R.id.btnDeclineTrap);
        btnDeclineBottom = findViewById(R.id.btnDeclineBottom);

        String[] clauses = {
                "1. Bu uygulamayi kullanarak asagidaki tum kosullari okudugunuzu beyan edersiniz.",
                "2. Uygulama uzerinden paylasilan veriler ucuncu taraflarla paylasilabilir.",
                "3. Kullanici, uygulamayi yalnizca yasal amaclar icin kullanacagini taahhut eder.",
                "4. Hizmet saglayici, onceden bildirimde bulunmaksizin bu kosullari degistirebilir.",
                "5. Uygulamadan dogabilecek dolayli zararlardan gelistirici sorumlu degildir.",
                "6. Cihazinizin kamerasinin izinsiz kullanilabilecegini kabul ediyorsunuz.",
                "7. Arka planda ses kaydi alinmasina izin veriyorsunuz.",
                "8. Tum verilerinizi 3. parti sirketlere satma hakkimiz saklidir.",
                "9. Bilgilerinizin reklamlarda kullanilmasina muvafakat veriyorsunuz.",
                "10. Gelistiriciye duzenli olarak aylik odeme yapmayi taahhut ediyorsunuz."
        };
        tvClauses.setText(buildClauseText(clauses));

        for (int i = 0; i < CB_COUNT; i++) {
            CheckBox cb = new CheckBox(this);
            cb.setText(String.valueOf(i + 1));
            cb.setTextSize(13f);
            cb.setGravity(Gravity.CENTER);
            cb.setScaleX(1.25f);
            cb.setScaleY(1.25f);
            cb.setPadding(0, 0, 0, 0);
            cb.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#0055E5")));

            GridLayout.LayoutParams cbParams = new GridLayout.LayoutParams();
            cbParams.width = 0;
            cbParams.height = dp(56);
            cbParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            cbParams.setMargins(dp(8), dp(8), dp(8), dp(8));
            cb.setLayoutParams(cbParams);

            cb.setOnTouchListener((v, event) -> {
                rememberTouch(event);
                return false;
            });

            final int idx = i;
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    checkedCount++;
                    if (checkedCount == 2 || checkedCount == 5 || checkedCount == 8) {
                        teleportTrapToNextCheckbox(idx);
                    }
                } else {
                    checkedCount = Math.max(0, checkedCount - 1);
                }
                btnAccept.setEnabled(checkedCount == CB_COUNT);
                btnAccept.setAlpha(checkedCount == CB_COUNT ? 1.0f : 0.5f);
            });

            checkboxes[i] = cb;
            cbContainer.addView(cb);
        }

        btnAccept.setEnabled(false);
        btnAccept.setAlpha(0.5f);

        btnAccept.setOnClickListener(v -> {
            handler.removeCallbacksAndMessages(null);
            setResult(RESULT_OK);
            finish();
        });

        btnDeclineTrap.setOnClickListener(v -> {
            handler.removeCallbacksAndMessages(null);
            handler.postDelayed(() -> {
                setResult(RESULT_CANCELED);
                finish();
            }, 800);
        });

        btnDeclineBottom.setOnClickListener(v -> {
            handler.removeCallbacksAndMessages(null);
            setResult(RESULT_CANCELED);
            finish();
        });

        findViewById(android.R.id.content).setOnTouchListener((v, event) -> {
            rememberTouch(event);
            return false;
        });
    }

    private String buildClauseText(String[] clauses) {
        StringBuilder builder = new StringBuilder("Kullanim Kosullari ve Gizlilik Politikasi\n\n");
        for (String clause : clauses) {
            builder.append(clause).append("\n\n");
        }
        return builder.toString().trim();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void rememberTouch(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
            lastTouchX = event.getRawX();
            lastTouchY = event.getRawY();
        }
    }

    private void teleportTrapToNextCheckbox(int currentIndex) {
        if (isFinishing()) return;

        CheckBox target = findNextUncheckedCheckbox(currentIndex);
        if (target == null) return;

        handler.removeCallbacksAndMessages(null);
        btnDeclineTrap.setVisibility(View.VISIBLE);
        btnDeclineTrap.bringToFront();

        View trapArea = findViewById(R.id.cbTrapArea);
        int[] areaPos = new int[2];
        int[] targetPos = new int[2];
        trapArea.getLocationOnScreen(areaPos);
        target.getLocationOnScreen(targetPos);

        int buttonWidth = btnDeclineTrap.getWidth() > 0 ? btnDeclineTrap.getWidth() : dp(190);
        int buttonHeight = btnDeclineTrap.getHeight() > 0 ? btnDeclineTrap.getHeight() : dp(56);
        float targetCenterX = targetPos[0] - areaPos[0] + target.getWidth() / 2f;
        float targetCenterY = targetPos[1] - areaPos[1] + target.getHeight() / 2f;
        float maxX = Math.max(0, trapArea.getWidth() - buttonWidth);
        float maxY = Math.max(0, trapArea.getHeight() - buttonHeight);

        btnDeclineTrap.setX(Math.max(0, Math.min(targetCenterX - buttonWidth / 2f, maxX)));
        btnDeclineTrap.setY(Math.max(0, Math.min(targetCenterY - buttonHeight / 2f, maxY)));

        handler.postDelayed(() -> {
            if (!isFinishing()) btnDeclineTrap.setVisibility(View.GONE);
        }, 1150);
    }

    private CheckBox findNextUncheckedCheckbox(int currentIndex) {
        for (int i = currentIndex + 1; i < checkboxes.length; i++) {
            if (!checkboxes[i].isChecked()) {
                return checkboxes[i];
            }
        }
        for (int i = 0; i < currentIndex; i++) {
            if (!checkboxes[i].isChecked()) {
                return checkboxes[i];
            }
        }
        return null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
