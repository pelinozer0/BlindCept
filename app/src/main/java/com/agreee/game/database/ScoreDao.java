package com.agreee.game.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.agreee.game.models.Score;
import java.util.ArrayList;
import java.util.List;

public class ScoreDao {
    private DatabaseHelper dbHelper;

    public ScoreDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public long insertScore(int userId, int totalTime, int maxLevel, int attempts, boolean completed) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_SCORE_USER_ID, userId);
        values.put(DatabaseHelper.COL_TOTAL_TIME, totalTime);
        values.put(DatabaseHelper.COL_MAX_LEVEL, maxLevel);
        values.put(DatabaseHelper.COL_ATTEMPTS, attempts);
        values.put(DatabaseHelper.COL_COMPLETED, completed ? 1 : 0);
        return db.insert(DatabaseHelper.TABLE_SCORES, null, values);
    }

    public List<Score> getAllScores() {
        return getScores(null);
    }

    public List<Score> getTodayScores() {
        return getScores("date(" + DatabaseHelper.COL_PLAYED_AT + ") = date('now','localtime')");
    }

    public List<Score> getWeekScores() {
        return getScores(DatabaseHelper.COL_PLAYED_AT + " >= datetime('now','localtime','-7 days')");
    }

    private List<Score> getScores(String extraWhere) {
        List<Score> scores = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT s.*, u." + DatabaseHelper.COL_USERNAME
                + " FROM " + DatabaseHelper.TABLE_SCORES + " s"
                + " JOIN " + DatabaseHelper.TABLE_USERS + " u"
                + " ON s." + DatabaseHelper.COL_SCORE_USER_ID + " = u." + DatabaseHelper.COL_USER_ID;

        if (extraWhere != null && !extraWhere.isEmpty()) {
            query += " WHERE " + extraWhere;
        }

        query += " ORDER BY s." + DatabaseHelper.COL_COMPLETED + " DESC, s."
                + DatabaseHelper.COL_MAX_LEVEL + " DESC, s." + DatabaseHelper.COL_TOTAL_TIME + " ASC"
                + " LIMIT 50";

        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            Score score = new Score();
            score.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SCORE_ID)));
            score.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SCORE_USER_ID)));
            score.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USERNAME)));
            score.setTotalTime(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL_TIME)));
            score.setMaxLevel(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MAX_LEVEL)));
            score.setAttempts(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ATTEMPTS)));
            score.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COMPLETED)) == 1);
            score.setPlayedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PLAYED_AT)));
            scores.add(score);
        }
        cursor.close();
        return scores;
    }

    public List<Score> getUserScores(int userId) {
        List<Score> scores = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_SCORES, null,
                DatabaseHelper.COL_SCORE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, DatabaseHelper.COL_PLAYED_AT + " DESC");

        while (cursor.moveToNext()) {
            Score score = new Score();
            score.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SCORE_ID)));
            score.setTotalTime(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL_TIME)));
            score.setMaxLevel(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MAX_LEVEL)));
            score.setAttempts(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ATTEMPTS)));
            score.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COMPLETED)) == 1);
            score.setPlayedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PLAYED_AT)));
            scores.add(score);
        }
        cursor.close();
        return scores;
    }
}
