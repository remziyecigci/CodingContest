package com.desperatejunior.component;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.desperatejunior.service.SaveService;

public class CollectibleComponent {
    public enum Type {SKILL, CERT, SUPPORT}

    public static void pick(Entity collectible, Type type) {
        switch (type) {
            case SKILL -> {
                FXGL.inc("skills", com.desperatejunior.app.GameConfig.SKILL_POINTS);
                safePlay("collect_skill.wav");
            }
            case CERT -> {
                FXGL.inc("skills", com.desperatejunior.app.GameConfig.CERT_POINTS);
                FXGL.inc("certificates", 1);
                SaveService.get().addLifetimeCerts(1);
                safePlay("collect_cert.wav");
                safePlay("milestone.wav");
            }
            case SUPPORT -> {
                if (!FXGL.getb("hasShield")) {
                    FXGL.set("hasShield", true);
                } else {
                    FXGL.inc("skills", 5);
                }
                safePlay("shield.wav");
            }
        }

        collectible.removeFromWorld();
    }

    private static void safePlay(String asset) {
        try {
            FXGL.play(asset);
        } catch (Exception ignored) {
        }
    }
}