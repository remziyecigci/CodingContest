Write-Host "🚀 Starting FULL FXGL DesperateJunior project setup..."

# --- Create Directory Structure ---
Write-Host "-> Creating directories..."
$dirs = "src/main/java/com/desperatejunior/app", "src/main/java/com/desperatejunior/component", "src/main/java/com/desperatejunior/factory", "src/main/java/com/desperatejunior/service", "src/main/java/com/desperatejunior/spawn", "src/main/java/com/desperatejunior/type", "src/main/java/com/desperatejunior/ui", "src/main/resources/assets/textures", "src/main/resources/assets/sounds", "src/main/resources/assets/music", "src/main/resources/ui/fonts", "src/main/resources/ui/css"
$dirs | ForEach-Object { New-Item -ItemType Directory -Force -Path $_ | Out-Null }

# --- Create Gradle Build Files ---
Write-Host "-> Generating Gradle files..."
@'
rootProject.name = "DesperateJunior"
'@ | Set-Content -Path "settings.gradle.kts"
@'
plugins {
    id("java")
    application
    id("org.openjfx.javafxplugin") version "0.0.13"
}
repositories {
    mavenCentral()
}
val fxglVersion = "17.3"
javafx {
    version = "17.0.2"
    modules("javafx.controls", "javafx.fxml", "javafx.media")
}
dependencies {
    implementation("com.github.almasb:fxgl:${fxglVersion}")
}
application {
    mainClass.set("com.desperatejunior.app.DesperateJuniorApp")
}
'@ | Set-Content -Path "build.gradle.kts"

# --- Create Java Source Files ---
Write-Host "-> Generating Java source files..."

# App Package
@'
package com.desperatejunior.app;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.input.KeyCode;
public class DesperateJuniorApp extends GameApplication {
    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(GameConfig.WIDTH);
        settings.setHeight(GameConfig.HEIGHT);
        settings.setTitle(GameConfig.TITLE);
        settings.setVersion(GameConfig.VERSION);
    }
    @Override
    protected void initInput() {
        FXGL.onKey(KeyCode.SPACE, "Jump", () -> { /* TODO */ });
    }
    @Override
    protected void initGame() {
        FXGL.getGameWorld().addEntityFactory(new com.desperatejunior.factory.GameEntityFactory());
        FXGL.spawn("PLAYER", 100, 100);
    }
    public static void main(String[] args) {
        launch(args);
    }
}
'@ | Set-Content -Path "src/main/java/com/desperatejunior/app/DesperateJuniorApp.java"
@'
package com.desperatejunior.app;
public final class GameConfig {
    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;
    public static final String TITLE = "Desperate Junior";
    public static final String VERSION = "0.1";
}
'@ | Set-Content -Path "src/main/java/com/desperatejunior/app/GameConfig.java"

# Other Packages
@'
package com.desperatejunior.type;
public enum EntityType {
    PLAYER, ENEMY, OBSTACLE, COLLECTIBLE
}
'@ | Set-Content -Path "src/main/java/com/desperatejunior/type/EntityType.java"
@'
package com.desperatejunior.factory;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.*;
import com.desperatejunior.type.EntityType;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
public class GameEntityFactory implements EntityFactory {
    @Spawns("PLAYER")
    public Entity newPlayer(SpawnData data) {
        return FXGL.entityBuilder(data)
                .type(EntityType.PLAYER)
                .viewWithBBox(new Rectangle(40, 60, Color.BLUE))
                .with(new com.desperatejunior.component.PlayerComponent())
                .collidable()
                .build();
    }
}
'@ | Set-Content -Path "src/main/java/com/desperatejunior/factory/GameEntityFactory.java"

# Components
@'
package com.desperatejunior.component;
import com.almasb.fxgl.entity.component.Component;
public class PlayerComponent extends Component { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/component/PlayerComponent.java"
@'
package com.desperatejunior.component;
import com.almasb.fxgl.entity.component.Component;
public class MoveLeftComponent extends Component {
    private double speed;
    public MoveLeftComponent(double s) { speed = s; }
    @Override
    public void onUpdate(double tpf) { entity.translateX(-speed * tpf); }
}
'@ | Set-Content -Path "src/main/java/com/desperatejunior/component/MoveLeftComponent.java"
@'
package com.desperatejunior.component;
import com.almasb.fxgl.entity.component.Component;
public class EnemyComponent extends Component { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/component/EnemyComponent.java"
@'
package com.desperatejunior.component;
import com.almasb.fxgl.entity.component.Component;
public class CollectibleComponent extends Component { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/component/CollectibleComponent.java"
@'
package com.desperatejunior.component;
import com.almasb.fxgl.entity.component.Component;
public class PowerUpComponent extends Component { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/component/PowerUpComponent.java"
@'
package com.desperatejunior.component;
import com.almasb.fxgl.entity.component.Component;
public class CleanupComponent extends Component {
    @Override
    public void onUpdate(double tpf) {
        if (entity.getRightX() < 0) {
            entity.removeFromWorld();
        }
    }
}
'@ | Set-Content -Path "src/main/java/com/desperatejunior/component/CleanupComponent.java"

# Spawn
@'
package com.desperatejunior.spawn;
public class Segment { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/spawn/Segment.java"
@'
package com.desperatejunior.spawn;
public class SegmentSpawner { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/spawn/SegmentSpawner.java"
@'
package com.desperatejunior.spawn;
public class SegmentRepo { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/spawn/SegmentRepo.java"

# UI
@'
package com.desperatejunior.ui;
public class HUD { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/ui/HUD.java"
@'
package com.desperatejunior.ui;
public class GameOverView { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/ui/GameOverView.java"
@'
package com.desperatejunior.ui;
public class PauseView { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/ui/PauseView.java"

# Service
@'
package com.desperatejunior.service;
public class SaveService { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/service/SaveService.java"
@'
package com.desperatejunior.service;
public class AchievementService { }
'@ | Set-Content -Path "src/main/java/com/desperatejunior/service/AchievementService.java"

# CSS
@'
.root { -fx-font-size: 18px; }
.label { -fx-text-fill: white; }
'@ | Set-Content -Path "src/main/resources/ui/css/app.css"

Write-Host ""
Write-Host "✅ FULL project 'DesperateJunior' created successfully!"
Write-Host "➡️ Next steps:"
Write-Host "1. Open this folder in IntelliJ IDEA and sync Gradle."
Write-Host "2. Open 'DesperateJuniorApp.java' and click the green 'play' button to run."