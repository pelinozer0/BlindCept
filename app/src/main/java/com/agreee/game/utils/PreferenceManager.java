package com.agreee.game.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "agreee_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_REMEMBER = "remember_me";
    private static final String KEY_SOUND = "sound_enabled";
    private static final String KEY_VOLUME = "volume";
    private static final String KEY_VIBRATION = "vibration";
    private static final String KEY_DIFFICULTY = "difficulty";

    private SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Login state
    public void saveLoginState(int userId, String username, boolean remember) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putBoolean(KEY_REMEMBER, remember);
        editor.apply();
    }

    public void clearLoginState() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USERNAME);
        editor.putBoolean(KEY_REMEMBER, false);
        editor.apply();
    }

    public boolean isRemembered() { return prefs.getBoolean(KEY_REMEMBER, false); }
    public int getUserId() { return prefs.getInt(KEY_USER_ID, -1); }
    public String getUsername() { return prefs.getString(KEY_USERNAME, ""); }

    // Settings
    public void setSoundEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_SOUND, enabled).apply(); }
    public boolean isSoundEnabled() { return prefs.getBoolean(KEY_SOUND, true); }

    public void setVolume(int volume) { prefs.edit().putInt(KEY_VOLUME, volume).apply(); }
    public int getVolume() { return prefs.getInt(KEY_VOLUME, 80); }

    public void setVibrationEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_VIBRATION, enabled).apply(); }
    public boolean isVibrationEnabled() { return prefs.getBoolean(KEY_VIBRATION, true); }

    public void setDifficulty(String difficulty) { prefs.edit().putString(KEY_DIFFICULTY, difficulty).apply(); }
    public String getDifficulty() { return prefs.getString(KEY_DIFFICULTY, "Normal"); }
}
