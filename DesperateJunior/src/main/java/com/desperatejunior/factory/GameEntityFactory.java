// src/main/java/com/desperatejunior/factory/GameEntityFactory.java
package com.desperatejunior.factory;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.EntityFactory;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.Spawns;
import com.almasb.fxgl.entity.component.Component;
import com.desperatejunior.app.GameConfig;
import com.desperatejunior.component.CleanupComponent;
import com.desperatejunior.component.MoveLeftComponent;
import com.desperatejunior.component.PlayerComponent;
import com.desperatejunior.component.PowerUpComponent;
import com.desperatejunior.component.EnemyComponent;
import com.desperatejunior.type.EntityType;
import javafx.beans.property.DoubleProperty;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class GameEntityFactory implements EntityFactory {
    private static final Color COLOR_PLAYER = Color.web("#4FC3F7");
    private static final Color COLOR_BLOCK = Color.web("#9FA8DA");
    private static final Color COLOR_SPIKE = Color.web("#EF5350");
    private static final Color COLOR_ENEMY = Color.web("#FFB74D");
    private static final Color COLOR_SKILL = Color.web("#66BB6A");
    private static final Color COLOR_CERT = Color.web("#FFD54F");
    private static final Color COLOR_SUPPORT = Color.web("#AB47BC");
    private static final Color COLOR_GROUND = Color.web("#1E1E24");

    private DoubleProperty speed() {
        return FXGL.getWorldProperties().doubleProperty("speed");
    }

    @Spawns("PLAYER")
    public Entity newPlayer(SpawnData data) {
        var rect = new Rectangle(GameConfig.PLAYER_W, GameConfig.PLAYER_H);
        rect.setFill(COLOR_PLAYER);

        return FXGL.entityBuilder(data)
                .type(EntityType.PLAYER)
                .viewWithBBox(rect)
                .collidable()
                .with(new PlayerComponent())
                .with(new PowerUpComponent())
                .build();
    }

    @Spawns("GROUND")
    public Entity newGround(SpawnData data) {
        var ground = new Rectangle(GameConfig.WIDTH * 2, 80);
        ground.setFill(COLOR_GROUND);

        return FXGL.entityBuilder(data)
                .type(EntityType.GROUND)
                .viewWithBBox(ground)
                .collidable()
                .build();
    }

    @Spawns("BLOCK")
    public Entity newBlock(SpawnData data) {
        int height = data.get("height");
        var view = new Rectangle(GameConfig.TILE, height);
        view.setFill(COLOR_BLOCK);

        return FXGL.entityBuilder(data)
                .type(EntityType.BLOCK)
                .viewWithBBox(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("SPIKE")
    public Entity newSpike(SpawnData data) {
        var view = new Rectangle(GameConfig.TILE, GameConfig.TILE);
        view.setFill(COLOR_SPIKE);

        return FXGL.entityBuilder(data)
                .type(EntityType.SPIKE)
                .viewWithBBox(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("ENEMY")
    public Entity newEnemy(SpawnData data) {
        var view = new Rectangle(48, 48);
        view.setFill(COLOR_ENEMY);

        double amp = data.hasKey("amp") ? ((Number) data.get("amp")).doubleValue() : 48.0;
        double hz  = data.hasKey("hz")  ? ((Number) data.get("hz")).doubleValue()  : 1.2;

        return FXGL.entityBuilder(data)
                .type(EntityType.ENEMY)
                .viewWithBBox(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new EnemyComponent(amp, hz))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("SKILL")
    public Entity newSkill(SpawnData data) {
        var view = new Rectangle(28, 28);
        view.setFill(COLOR_SKILL);

        return FXGL.entityBuilder(data)
                .type(EntityType.SKILL)
                .viewWithBBox(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("CERTIFICATE")
    public Entity newCertificate(SpawnData data) {
        var view = new Rectangle(36, 28);
        view.setArcWidth(6);
        view.setArcHeight(6);
        view.setFill(COLOR_CERT);

        return FXGL.entityBuilder(data)
                .type(EntityType.CERTIFICATE)
                .viewWithBBox(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("SUPPORT")
    public Entity newSupport(SpawnData data) {
        var view = new Rectangle(32, 32);
        view.setArcWidth(8);
        view.setArcHeight(8);
        view.setFill(COLOR_SUPPORT);

        return FXGL.entityBuilder(data)
                .type(EntityType.SUPPORT)
                .viewWithBBox(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("PARALLAX")
    public Entity newParallax(SpawnData data) {
        int layer = data.get("layer");
        double mul = data.get("mul");

        var width = GameConfig.WIDTH;
        var height = switch (layer) {
            case 1 -> 180;
            case 2 -> 160;
            default -> 140;
        };

        var color = switch (layer) {
            case 1 -> Color.web("#1E1E24");
            case 2 -> Color.web("#15151A");
            default -> Color.web("#101015");
        };

        var view = new Rectangle(width, height);
        view.setFill(color);

        var e = FXGL.entityBuilder(data)
                .type(EntityType.PARALLAX)
                .view(view)
                .with(new MoveLeftComponent(speed(), mul))
                .build();

        e.addComponent(new Component() {
            @Override
            public void onUpdate(double tpf) {
                if (e.getRightX() < 0) {
                    e.setX(e.getX() + width * 2);
                }
            }
        });

        return e;
    }
}