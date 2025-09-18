package com.desperatejunior.component;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;
import com.desperatejunior.app.GameConfig;
import com.desperatejunior.service.SaveService;
import com.desperatejunior.ui.GameOverView;

public class PlayerComponent extends Component {
    private double vY = 0;
    private boolean onGround = false;
    private double invuln = 0;
    private double coyote = 0;
    private double buffer = 0;
    private double jumpHeld = 0;
    private boolean jumpKeyHeld = false;

    @Override
    public void onUpdate(double tpf) {
        if (FXGL.getb("isGameOver")) return;

        if (invuln > 0) invuln -= tpf;
        if (!onGround && coyote > 0) coyote -= tpf;

        if (buffer > 0) {
            buffer -= tpf;
            if (canJumpNow()) {
                startJump();
                buffer = 0;
            }
        }

        // gravity
        vY += GameConfig.GRAVITY * tpf;

        // variable jump boost while held
        if (jumpKeyHeld && jumpHeld < GameConfig.JUMP_HOLD_TIME) {
            vY -= GameConfig.JUMP_HOLD_ACCEL * tpf;
            jumpHeld += tpf;
        }

        entity.translateY(vY * tpf);

        // floor clamp
        if (entity.getY() + GameConfig.PLAYER_H >= GameConfig.GROUND_Y) {
            entity.setY(GameConfig.GROUND_Y - GameConfig.PLAYER_H);
            if (vY > 0) {
                landOnGround();
            }
        }
    }

    public void jumpPress() {
        jumpKeyHeld = true;
        buffer = GameConfig.JUMP_BUFFER;
        if (canJumpNow()) {
            startJump();
            buffer = 0;
        }
    }

    public void jumpRelease() {
        jumpKeyHeld = false;
    }

    private boolean canJumpNow() {
        return onGround || coyote > 0;
    }

    private void startJump() {
        vY = GameConfig.JUMP_V0;
        onGround = false;
        coyote = 0;
        jumpHeld = 0;
        safePlay("jump.wav");
    }

    public void landOnGround() {
        if (!onGround) {
            onGround = true;
            vY = 0;
            // refresh coyote window while grounded
            coyote = GameConfig.COYOTE_TIME;
        }
    }

    public void damage() {
        if (invuln > 0 || FXGL.getb("isGameOver")) return;

        if (FXGL.getb("hasShield")) {
            FXGL.set("hasShield", false);
            FXGL.getGameScene().getViewport().shake(0.12, 6);
            invuln = GameConfig.INVULN_TIME;
            safePlay("shield_pop.wav");
            return;
        }

        FXGL.inc("hearts", -1);
        FXGL.getGameScene().getViewport().shake(0.12, 6);
        safePlay("hit.wav");
        invuln = GameConfig.INVULN_TIME;

        if (FXGL.geti("hearts") <= 0) {
            onDeath();
        } else {
            // new: play life lost cue if still alive
            safePlay("life_lost.wav");
        }
    }

    private void onDeath() {
        if (FXGL.getb("isGameOver")) return;
        FXGL.set("isGameOver", true);

        // freeze scroll
        FXGL.getWorldProperties().doubleProperty("speed").set(0);

        // new: stop music and play game over cue
        try {
            FXGL.getAudioPlayer().stopAllMusic();
        } catch (Exception ignored) {
        }
        safePlay("game_over.wav");

        int distance = FXGL.geti("distance");
        int skills = FXGL.geti("skills");
        int finalScore = distance + skills;

        // save high score
        SaveService.get().saveIfHighScore(finalScore);
        FXGL.set("highScore", Math.max(FXGL.geti("highScore"), finalScore));

        new GameOverView().show(finalScore);
    }

    private static void safePlay(String asset) {
        try {
            FXGL.play(asset);
        } catch (Exception ignored) {
        }
    }
}