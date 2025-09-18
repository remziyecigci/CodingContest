package com.desperatejunior.app;

import com.almasb.fxgl.core.collection.PropertyMap;
import javafx.beans.property.DoubleProperty;

public final class GameConfig {
    private GameConfig() {
    }

    // --- Window constants (unchanged) ---
    public static final int WIDTH = 640;
    public static final int HEIGHT = 360;
    public static final String TITLE = "Desperate Junior";
    public static final String VERSION = "0.1";

    // === Player and World Scale (Final "Chunky" Proportions) ===
    public static final int TILE = 80;      // was 64. Obstacles are now larger.
    public static final int GROUND_Y = 320;
    public static final int PLAYER_X = 140;
    public static final int PLAYER_W = 60;  // was 50
    public static final int PLAYER_H = 84;  // was 70

    // === Physics Tuned for the New Large Scale ===
    public static final double GRAVITY = 2000.0;        // was 1600.0. Higher gravity for a weightier feel.
    public static final double JUMP_V0 = -850.0;        // was -680.0. Much stronger jump to clear tall 80px obstacles.
    public static final double JUMP_HOLD_ACCEL = 1500.0; // was 1200.0
    public static final double JUMP_HOLD_TIME = 0.12;
    public static final double COYOTE_TIME = 0.12;
    public static final double JUMP_BUFFER = 0.10;
    public static final double INVULN_TIME = 1.0;

    // === Faster Movement for the Larger World ===
    public static final double START_SPEED = 500.0;     // was 450.0
    public static final double SPEED_ACCEL = 0.6;       // was 0.5
    public static final double ACCEL_INTERVAL = 0.5;
    // Speed caps increased to match the faster pace
    public static final double SPEED_CAP_PHASE_0 = 850.0;   // was 750.0
    public static final double SPEED_CAP_PHASE_1 = 1100.0;  // was 950.0
    public static final double SPEED_CAP_PHASE_2 = 1400.0;  // was 1200.0

    public static final int LIVES = 3;
    public static final int SKILL_POINTS = 10;
    public static final int CERT_POINTS = 50;

    private static double accelTimer = 0;

    public static void updateSpeed(DoubleProperty speed, int phase, double tpf) {
        accelTimer += tpf;
        if (accelTimer >= ACCEL_INTERVAL) {
            accelTimer -= ACCEL_INTERVAL;

            double currentCap;
            switch (phase) {
                case 1 -> currentCap = SPEED_CAP_PHASE_1;
                case 2 -> currentCap = SPEED_CAP_PHASE_2;
                default -> currentCap = SPEED_CAP_PHASE_0;
            }

            speed.set(Math.min(currentCap, speed.get() + SPEED_ACCEL));
        }
    }

    public static void updatePhase(PropertyMap props) {
        double t = props.getDouble("timeSurvived");
        int phase = t < 30 ? 0 : (t < 60 ? 1 : 2);
        if (phase != props.getInt("phase")) {
            props.setValue("phase", phase);
        }
    }
}