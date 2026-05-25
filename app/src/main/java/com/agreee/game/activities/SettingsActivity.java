package com.agreee.game.activities;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.PreferenceManager;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        PreferenceManager pm = new PreferenceManager(this);

        Switch switchSound = findViewById(R.id.switchSound);
        SeekBar sliderVolume = findViewById(R.id.sliderVolume);
        Switch switchVibration = findViewById(R.id.switchVibration);
        RadioGroup rgDifficulty = findViewById(R.id.rgDifficulty);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnBack = findViewById(R.id.btnBack);

        // Load current settings
        switchSound.setChecked(pm.isSoundEnabled());
        sliderVolume.setProgress(pm.getVolume());
        switchVibration.setChecked(pm.isVibrationEnabled());
        String currentDiff = pm.getDifficulty();
        if ("Kolay".equals(currentDiff)) rgDifficulty.check(R.id.rbEasy);
        else if ("Zor".equals(currentDiff)) rgDifficulty.check(R.id.rbHard);
        else rgDifficulty.check(R.id.rbNormal);

        // Volume label update
        TextView tvVolumeVal = findViewById(R.id.tvVolumeVal);
        tvVolumeVal.setText(pm.getVolume() + "%");
        sliderVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvVolumeVal.setText(progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnSave.setOnClickListener(v -> {
            pm.setSoundEnabled(switchSound.isChecked());
            pm.setVolume(sliderVolume.getProgress());
            pm.setVibrationEnabled(switchVibration.isChecked());
            
            String diff = "Normal";
            int checkedId = rgDifficulty.getCheckedRadioButtonId();
            if (checkedId == R.id.rbEasy) diff = "Kolay";
            else if (checkedId == R.id.rbHard) diff = "Zor";
            
            pm.setDifficulty(diff);
            Toast.makeText(this, "Ayarlar kaydedildi!", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
