package com.agreee.game.minigames;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;

public class HiddenButtonActivity extends AppCompatActivity {
    private int level;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_hidden);

        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 5);
        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));
        TextView tvTos = findViewById(R.id.tvTosText);
        tvTos.setText(Constants.TOS_TEXT_RES[level - 1]);

        Button btnDecline1 = findViewById(R.id.btnHiddenDecline1);
        Button btnDecline2 = findViewById(R.id.btnHiddenDecline2);
        Button btnAccept = findViewById(R.id.btnHiddenAccept);

        btnDecline1.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnDecline2.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnAccept.setOnClickListener(v -> {
            setResult(RESULT_OK);
            finish();
        });
    }
}
