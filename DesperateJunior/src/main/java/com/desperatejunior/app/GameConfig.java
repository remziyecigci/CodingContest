package com.desperatejunior.app;

import com.almasb.fxgl.core.collection.PropertyMap;
import javafx.beans.property.DoubleProperty;

public final class GameConfig {
    private GameConfig() {
    }

    // Window
    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;
    public static final String TITLE = "Desperate Junior";
    public static final String VERSION = "0.1";

    // World scale
    public static final int TILE = 64;
    public static final int GROUND_Y = 640; // top of ground strip
    public static final int PLAYER_X = 280;

    // Player
    public static final int PLAYER_W = 44;
    public static final int PLAYER_H = 60;

    // Gravity & jump feel
    public static final double GRAVITY = 1200.0;
    public static final double JUMP_V0 = -540.0;
    public static final double JUMP_HOLD_ACCEL = 1000.0;   // upward accel while held
    public static final double JUMP_HOLD_TIME = 0.12;      // seconds
    public static final double COYOTE_TIME = 0.12;         // seconds
    public static final double JUMP_BUFFER = 0.10;         // seconds
    public static final double INVULN_TIME = 1.0;          // seconds

    // Speed ramp
    public static final double START_SPEED = 250.0;
    public static final double SPEED_CAP = 520.0;
    public static final double SPEED_ACCEL = 0.25;
    public static final double ACCEL_INTERVAL = 0.5;       // increase speed every 0.5s

    // Gameplay
    public static final int LIVES = 3;

    // Scoring
    public static final int SKILL_POINTS = 10;
    public static final int CERT_POINTS = 50;

    // Internal
    private static double accelTimer = 0;

    public static void updateSpeed(DoubleProperty speed, double tpf) {
        accelTimer += tpf;
        if (accelTimer >= ACCEL_INTERVAL) {
            accelTimer -= ACCEL_INTERVAL;
            speed.set(Math.min(SPEED_CAP, speed.get() + SPEED_ACCEL));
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