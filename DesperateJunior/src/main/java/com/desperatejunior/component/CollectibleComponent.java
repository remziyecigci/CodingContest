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
                safePlay("item-collected.mp3");
            }
            case CERT -> {
                FXGL.inc("skills", com.desperatejunior.app.GameConfig.CERT_POINTS);
                FXGL.inc("certificates", 1);
                SaveService.get().addLifetimeCerts(1);
                safePlay("item-collected.mp3");
                safePlay("item-collected.mp3");
            }
            case SUPPORT -> {
                if (!FXGL.getb("hasShield")) {
                    FXGL.set("hasShield", true);
                } else {
                    FXGL.inc("skills", 5);
                }
                safePlay("item-collected.mp3");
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