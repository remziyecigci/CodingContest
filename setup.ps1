# The name of the new game module (lowercase for package names)
$gameName = "desperatejunior"
# The name for classes (PascalCase)
$className = "DesperateJunior"

Write-Host "🚀 Scaffolding new game module: $className"

# --- Create Java package directory ---
Write-Host "-> Creating Java package..."
New-Item -ItemType Directory -Force -Path "src/main/java/com/almasb/fxglgames/$gameName" | Out-Null

# --- Create asset directories ---
Write-Host "-> Creating asset folders..."
New-Item -ItemType Directory -Force -Path "src/main/resources/assets/textures/$gameName" | Out-Null
New-Item -ItemType Directory -Force -Path "src/main/resources/assets/sounds/$gameName" | Out-Null
New-Item -ItemType Directory -Force -Path "src/main/resources/assets/music/$gameName" | Out-Null

# --- Create the main App class ---
Write-Host "-> Creating $($className)App.java"
@"
package com.almasb.fxglgames.$gameName;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;

import static com.almasb.fxglgames.$gameName.$($className)EntityType.*;

public class $($className)App extends GameApplication {

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1280);
        settings.setHeight(720);
        settings.setTitle("$className");
        settings.setVersion("0.1");
    }

    @Override
    protected void initGame() {
        FXGL.getGameWorld().addEntityFactory(new $($className)Factory());

        // Spawn a player entity to see something on screen
        FXGL.spawn("PLAYER", FXGL.getAppWidth() / 2.0, FXGL.getAppHeight() / 2.0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
"@ | Set-Content -Path "src/main/java/com/almasb/fxglgames/$gameName/$($className)App.java"

# --- Create the EntityType enum ---
Write-Host "-> Creating $($className)EntityType.java"
@"
package com.almasb.fxglgames.$gameName;

public enum $($className)EntityType {
    PLAYER, ENEMY, COIN // Add your entity types here
}
"@ | Set-Content -Path "src/main/java/com/almasb/fxglgames/$gameName/$($className)EntityType.java"

# --- Create the Factory class ---
Write-Host "-> Creating $($className)Factory.java"
@"
package com.almasb.fxglgames.$gameName;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.EntityFactory;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.Spawns;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import static com.almasb.fxglgames.$gameName.$($className)EntityType.*;

public class $($className)Factory implements EntityFactory {

    @Spawns("PLAYER")
    public Entity newPlayer(SpawnData data) {
        return FXGL.entityBuilder(data)
                .type(PLAYER)
                .viewWithBBox(new Rectangle(40, 40, Color.BLUE))
                .collidable()
                .build();
    }
}
"@ | Set-Content -Path "src/main/java/com/almasb/fxglgames/$gameName/$($className)Factory.java"

Write-Host ""
Write-Host "✅ New game module '$className' created successfully!"
Write-Host "➡️ Next steps in IntelliJ IDEA:"
Write-Host "1. The new 'desperatejunior' package should appear in the project view."
Write-Host "2. Navigate to 'DesperateJuniorApp.java'."
Write-Host "3. Click the green 'play' button next to the main method to run your new game!"