package com.desperatejunior.app;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.core.collection.PropertyMap;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.input.UserAction;
import com.desperatejunior.component.PlayerComponent;
import com.desperatejunior.factory.GameEntityFactory;
import com.desperatejunior.spawn.SegmentSpawner;
import com.desperatejunior.type.EntityType;
import com.desperatejunior.ui.HUD;
import com.desperatejunior.ui.PauseView;
import com.desperatejunior.service.SaveService;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

public class DesperateJuniorApp extends GameApplication {
    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(GameConfig.WIDTH);
        settings.setHeight(GameConfig.HEIGHT);
        settings.setTitle(GameConfig.TITLE);
        settings.setVersion(GameConfig.VERSION);
        settings.setTicksPerSecond(60);
        settings.setProfilingEnabled(false);
        settings.setDeveloperMenuEnabled(false);
    }

    @Override
    protected void initGame() {
        FXGL.getGameWorld().addEntityFactory(new GameEntityFactory());

        FXGL.set("distance", 0);
        FXGL.set("skills", 0);
        FXGL.set("certificates", 0);
        FXGL.set("hearts", GameConfig.LIVES);
        FXGL.set("hasShield", false);
        FXGL.set("speed", GameConfig.START_SPEED);
        FXGL.set("timeSurvived", 0.0);
        FXGL.set("phase", 0);
        FXGL.set("isGameOver", false);

        int high = SaveService.get().loadHighScore();
        FXGL.set("highScore", high);

        FXGL.getGameScene().setBackgroundColor(Color.web("#0E0E10"));
        spawnParallax();

        FXGL.spawn("GROUND", 0, GameConfig.GROUND_Y);
        FXGL.spawn("PLAYER", GameConfig.PLAYER_X, GameConfig.GROUND_Y - GameConfig.PLAYER_H);

        FXGL.entityBuilder().with(new SegmentSpawner()).buildAndAttach();
    }

    @Override
    protected void initInput() {
        var input = FXGL.getInput();

        // FXGL 17: each action name can only be registered once.
        // Bind separate actions with unique names but same behavior.

        input.addAction(new UserAction("Jump") {
            @Override
            protected void onActionBegin() {
                var p = getPlayer();
                if (p != null) p.getComponent(PlayerComponent.class).jumpPress();
            }
            @Override
            protected void onActionEnd() {
                var p = getPlayer();
                if (p != null) p.getComponent(PlayerComponent.class).jumpRelease();
            }
        }, KeyCode.SPACE);

        input.addAction(new UserAction("Jump_W") {
            @Override
            protected void onActionBegin() {
                var p = getPlayer();
                if (p != null) p.getComponent(PlayerComponent.class).jumpPress();
            }
            @Override
            protected void onActionEnd() {
                var p = getPlayer();
                if (p != null) p.getComponent(PlayerComponent.class).jumpRelease();
            }
        }, KeyCode.W);

        input.addAction(new UserAction("Jump_UP") {
            @Override
            protected void onActionBegin() {
                var p = getPlayer();
                if (p != null) p.getComponent(PlayerComponent.class).jumpPress();
            }
            @Override
            protected void onActionEnd() {
                var p = getPlayer();
                if (p != null) p.getComponent(PlayerComponent.class).jumpRelease();
            }
        }, KeyCode.UP);

        input.addAction(new UserAction("Pause") {
            @Override
            protected void onActionBegin() {
                PauseView.toggle();
            }
        }, KeyCode.ESCAPE);

        input.addAction(new UserAction("Pause_P") {
            @Override
            protected void onActionBegin() {
                PauseView.toggle();
            }
        }, KeyCode.P);
    }

    @Override
    protected void initPhysics() {
        FXGL.onCollisionBegin(EntityType.PLAYER, EntityType.GROUND, (p, g) -> {
            p.getComponent(PlayerComponent.class).landOnGround();
        });

        FXGL.onCollisionBegin(EntityType.PLAYER, EntityType.SPIKE, (p, s) -> p.getComponent(PlayerComponent.class).damage());
        FXGL.onCollisionBegin(EntityType.PLAYER, EntityType.BLOCK, (p, b) -> p.getComponent(PlayerComponent.class).damage());
        FXGL.onCollisionBegin(EntityType.PLAYER, EntityType.ENEMY, (p, e) -> p.getComponent(PlayerComponent.class).damage());

        FXGL.onCollisionBegin(EntityType.PLAYER, EntityType.SKILL, (p, c) ->
                com.desperatejunior.component.CollectibleComponent.pick(c, com.desperatejunior.component.CollectibleComponent.Type.SKILL));
        FXGL.onCollisionBegin(EntityType.PLAYER, EntityType.CERTIFICATE, (p, c) ->
                com.desperatejunior.component.CollectibleComponent.pick(c, com.desperatejunior.component.CollectibleComponent.Type.CERT));
        FXGL.onCollisionBegin(EntityType.PLAYER, EntityType.SUPPORT, (p, c) ->
                com.desperatejunior.component.CollectibleComponent.pick(c, com.desperatejunior.component.CollectibleComponent.Type.SUPPORT));
    }

    @Override
    protected void initUI() {
        new HUD().attach();
    }

    @Override
    protected void onUpdate(double tpf) {
        if (FXGL.getb("isGameOver")) return;

        PropertyMap props = FXGL.getWorldProperties();

        double speed = props.getDouble("speed");
        FXGL.inc("distance", (int) Math.floor(speed * tpf / 10.0));
        FXGL.inc("timeSurvived", tpf);

        GameConfig.updateSpeed(props.doubleProperty("speed"), tpf);
        GameConfig.updatePhase(props);
    }

    private void spawnParallax() {
        FXGL.spawn("PARALLAX", new SpawnData(0, GameConfig.GROUND_Y - 360).put("layer", 1).put("mul", 0.3).put("index", 0));
        FXGL.spawn("PARALLAX", new SpawnData(GameConfig.WIDTH, GameConfig.GROUND_Y - 360).put("layer", 1).put("mul", 0.3).put("index", 1));

        FXGL.spawn("PARALLAX", new SpawnData(0, GameConfig.GROUND_Y - 300).put("layer", 2).put("mul", 0.5).put("index", 0));
        FXGL.spawn("PARALLAX", new SpawnData(GameConfig.WIDTH, GameConfig.GROUND_Y - 300).put("layer", 2).put("mul", 0.5).put("index", 1));

        FXGL.spawn("PARALLAX", new SpawnData(0, GameConfig.GROUND_Y - 240).put("layer", 3).put("mul", 0.8).put("index", 0));
        FXGL.spawn("PARALLAX", new SpawnData(GameConfig.WIDTH, GameConfig.GROUND_Y - 240).put("layer", 3).put("mul", 0.8).put("index", 1));
    }

    private Entity getPlayer() {
        var list = FXGL.getGameWorld().getEntitiesByType(EntityType.PLAYER);
        return list.isEmpty() ? null : list.get(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}