package com.desperatejunior.factory;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.EntityFactory;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.Spawns;
import com.desperatejunior.app.GameConfig;
import com.desperatejunior.component.CleanupComponent;
import com.desperatejunior.component.MoveLeftComponent;
import com.desperatejunior.component.PlayerComponent;
import com.desperatejunior.component.PowerUpComponent;
import com.desperatejunior.component.EnemyComponent;
import com.desperatejunior.type.EntityType;
import javafx.beans.property.DoubleProperty;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class GameEntityFactory implements EntityFactory {
    private DoubleProperty speed() {
        return FXGL.getWorldProperties().doubleProperty("speed");
    }

    private Node textureOrRect(String name, double w, double h, Color fallback) {
        try {
            var t = FXGL.texture(name);
            t.setPreserveRatio(false);
            t.setFitWidth(w);
            t.setFitHeight(h);

            // --- THIS LINE DISABLES BLURRING for sharp pixels ---
            t.setSmooth(false);

            return t;
        } catch (Exception e) {
            var r = new Rectangle(w, h);
            r.setFill(fallback);
            return r;
        }
    }

    // NO OTHER CHANGES below. The rest of the file is from your working version.

    @Spawns("PLAYER")
    public Entity newPlayer(SpawnData data) {
        double w = GameConfig.PLAYER_W;
        double h = GameConfig.PLAYER_H;

        var hit = new Rectangle(w, h);
        hit.setFill(Color.TRANSPARENT);
        hit.setMouseTransparent(true);

        var view = textureOrRect("player.png", w, h, Color.web("#4FC3F7"));

        return FXGL.entityBuilder(data)
                .type(EntityType.PLAYER)
                .viewWithBBox(hit)
                .view(view)
                .collidable()
                .with(new PlayerComponent())
                .with(new PowerUpComponent())
                .build();
    }

    @Spawns("GROUND")
    public Entity newGround(SpawnData data) {
        int w = GameConfig.WIDTH * 2;
        int h = 80;

        var hit = new Rectangle(w, h);
        hit.setFill(Color.TRANSPARENT);
        hit.setMouseTransparent(true);

        var view = textureOrRect("ground_strip.png", w, h, Color.web("#1E1E24"));

        return FXGL.entityBuilder(data)
                .type(EntityType.GROUND)
                .viewWithBBox(hit)
                .view(view)
                .collidable()
                .build();
    }

    @Spawns("BLOCK")
    public Entity newBlock(SpawnData data) {
        int h = data.get("height");
        int w = GameConfig.TILE;

        var hit = new Rectangle(w, h);
        hit.setFill(Color.TRANSPARENT);
        hit.setMouseTransparent(true);

        var view = textureOrRect("block.png", w, h, Color.web("#9FA8DA"));

        return FXGL.entityBuilder(data)
                .type(EntityType.BLOCK)
                .viewWithBBox(hit)
                .view(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("SPIKE")
    public Entity newSpike(SpawnData data) {
        int w = GameConfig.TILE;
        int h = GameConfig.TILE;

        var hit = new Rectangle(w, h);
        hit.setFill(Color.TRANSPARENT);
        hit.setMouseTransparent(true);

        var view = textureOrRect("spike.png", w, h, Color.web("#EF5350"));

        return FXGL.entityBuilder(data)
                .type(EntityType.SPIKE)
                .viewWithBBox(hit)
                .view(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("ENEMY")
    public Entity newEnemy(SpawnData data) {
        int w = 48;
        int h = 48;

        var hit = new Rectangle(w, h);
        hit.setFill(Color.TRANSPARENT);
        hit.setMouseTransparent(true);

        var view = textureOrRect("enemy.png", w, h, Color.web("#FFB74D"));

        double amp = data.hasKey("amp") ? ((Number) data.get("amp")).doubleValue() : 48.0;
        double hz = data.hasKey("hz") ? ((Number) data.get("hz")).doubleValue() : 1.2;

        return FXGL.entityBuilder(data)
                .type(EntityType.ENEMY)
                .viewWithBBox(hit)
                .view(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new EnemyComponent(amp, hz))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("SKILL")
    public Entity newSkill(SpawnData data) {
        int w = 28;
        int h = 28;

        var hit = new Rectangle(w, h);
        hit.setFill(Color.TRANSPARENT);
        hit.setMouseTransparent(true);

        var view = textureOrRect("skill.png", w, h, Color.web("#66BB6A"));

        return FXGL.entityBuilder(data)
                .type(EntityType.SKILL)
                .viewWithBBox(hit)
                .view(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("CERTIFICATE")
    public Entity newCertificate(SpawnData data) {
        int w = 36;
        int h = 28;

        var hit = new Rectangle(w, h);
        hit.setFill(Color.TRANSPARENT);
        hit.setMouseTransparent(true);

        var view = textureOrRect("certificate.png", w, h, Color.web("#FFD54F"));

        return FXGL.entityBuilder(data)
                .type(EntityType.CERTIFICATE)
                .viewWithBBox(hit)
                .view(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }

    @Spawns("SUPPORT")
    public Entity newSupport(SpawnData data) {
        int w = 32;
        int h = 32;

        var hit = new Rectangle(w, h);
        hit.setFill(Color.TRANSPARENT);
        hit.setMouseTransparent(true);

        var view = textureOrRect("support.png", w, h, Color.web("#AB47BC"));

        return FXGL.entityBuilder(data)
                .type(EntityType.SUPPORT)
                .viewWithBBox(hit)
                .view(view)
                .collidable()
                .with(new MoveLeftComponent(speed(), 1.0))
                .with(new CleanupComponent())
                .build();
    }
}