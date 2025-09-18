package com.desperatejunior.component;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;
import com.desperatejunior.app.GameConfig;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Simple shield ring visual on the player, toggled by world var "hasShield".
 */
public class PowerUpComponent extends Component {

    private Circle ring;

    @Override
    public void onAdded() {
        ring = new Circle(Math.max(GameConfig.PLAYER_W, GameConfig.PLAYER_H) * 0.65);
        ring.setStroke(Color.web("#AB47BC"));
        ring.setStrokeWidth(3);
        ring.setFill(Color.TRANSPARENT);
        ring.setTranslateX(GameConfig.PLAYER_W / 2.0);
        ring.setTranslateY(GameConfig.PLAYER_H / 2.0);
        ring.setVisible(false);
        entity.getViewComponent().addChild(ring);
    }

    @Override
    public void onUpdate(double tpf) {
        ring.setVisible(FXGL.getb("hasShield"));
    }
}