package com.agreee.game.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "agreee_game.db";
    private static final int DB_VERSION = 1;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_CREATED_AT = "created_at";

    // Scores table
    public static final String TABLE_SCORES = "scores";
    public static final String COL_SCORE_ID = "id";
    public static final String COL_SCORE_USER_ID = "user_id";
    public static final String COL_TOTAL_TIME = "total_time";
    public static final String COL_MAX_LEVEL = "max_level";
    public static final String COL_ATTEMPTS = "attempts";
    public static final String COL_COMPLETED = "completed";
    public static final String COL_PLAYED_AT = "played_at";

    // Settings table
    public static final String TABLE_SETTINGS = "settings";
    public static final String COL_SETTINGS_USER_ID = "user_id";
    public static final String COL_SOUND_ENABLED = "sound_enabled";
    public static final String COL_SOUND_VOLUME = "sound_volume";
    public static final String COL_DIFFICULTY = "difficulty";
    public static final String COL_VIBRATION = "vibration";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_PASSWORD + " TEXT NOT NULL, "
                + COL_CREATED_AT + " TEXT DEFAULT (datetime('now','localtime'))"
                + ")";

        String createScores = "CREATE TABLE " + TABLE_SCORES + " ("
                + COL_SCORE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SCORE_USER_ID + " INTEGER NOT NULL, "
                + COL_TOTAL_TIME + " INTEGER DEFAULT 0, "
                + COL_MAX_LEVEL + " INTEGER DEFAULT 0, "
                + COL_ATTEMPTS + " INTEGER DEFAULT 0, "
                + COL_COMPLETED + " INTEGER DEFAULT 0, "
                + COL_PLAYED_AT + " TEXT DEFAULT (datetime('now','localtime')), "
                + "FOREIGN KEY (" + COL_SCORE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ")"
                + ")";

        String createSettings = "CREATE TABLE " + TABLE_SETTINGS + " ("
                + COL_SETTINGS_USER_ID + " INTEGER PRIMARY KEY, "
                + COL_SOUND_ENABLED + " INTEGER DEFAULT 1, "
                + COL_SOUND_VOLUME + " INTEGER DEFAULT 80, "
                + COL_DIFFICULTY + " TEXT DEFAULT 'Normal', "
                + COL_VIBRATION + " INTEGER DEFAULT 1, "
                + "FOREIGN KEY (" + COL_SETTINGS_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ")"
                + ")";

        db.execSQL(createUsers);
        db.execSQL(createScores);
        db.execSQL(createSettings);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}
