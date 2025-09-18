package com.desperatejunior.service;

import java.util.prefs.Preferences;

/**

 Tiny Preferences-based save for high score and optional stats.
 */
public class SaveService {

    private static final String NODE = "com.desperatejunior.save";
    private static final String KEY_HIGH = "highScore";
    private static final String KEY_LIFETIME_CERTS = "lifetimeCerts";

    private static final SaveService INSTANCE = new SaveService();
    private final Preferences prefs = Preferences.userRoot().node(NODE);

    public static SaveService get() {
        return INSTANCE;
    }

    public int loadHighScore() {
        return prefs.getInt(KEY_HIGH, 0);
    }

    public void saveHighScore(int value) {
        prefs.putInt(KEY_HIGH, Math.max(value, loadHighScore()));
    }

    public boolean saveIfHighScore(int value) {
        int old = loadHighScore();
        if (value > old) {
            saveHighScore(value);
            return true;
        }
        return false;
    }

    public void addLifetimeCerts(int count) {
        prefs.putInt(KEY_LIFETIME_CERTS, prefs.getInt(KEY_LIFETIME_CERTS, 0) + count);
    }

    public int getLifetimeCerts() {
        return prefs.getInt(KEY_LIFETIME_CERTS, 0);
    }

}