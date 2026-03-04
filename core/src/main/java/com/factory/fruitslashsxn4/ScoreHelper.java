package com.factory.fruitslashsxn4;

import com.badlogic.gdx.Gdx;
import java.util.Arrays;

public class ScoreHelper {
    private ScoreHelper() {}

    public static int[] getTopScores() {
        var prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_SCORE_PREFIX + i, 0);
        }
        return scores;
    }

    public static int getHighScore() {
        return getTopScores()[0];
    }

    public static void saveScore(int newScore) {
        int[] existing = getTopScores();
        int[] all = Arrays.copyOf(existing, existing.length + 1);
        all[existing.length] = newScore;
        Arrays.sort(all);

        var prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            int val = all[all.length - 1 - i];
            prefs.putInteger(Constants.PREF_SCORE_PREFIX + i, val);
        }
        prefs.putInteger(Constants.PREF_HIGH_SCORE, all[all.length - 1]);
        prefs.flush();
    }
}
