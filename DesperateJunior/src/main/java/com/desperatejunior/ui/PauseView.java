package com.desperatejunior.ui;

import com.almasb.fxgl.dsl.FXGL;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class PauseView {
    private static StackPane overlay;
    private static boolean visible = false;

    public static void toggle() {
        if (visible) {
            hide();
        } else {
            show();
        }
    }

    private static void show() {
        if (overlay != null) return;

        var w = FXGL.getAppWidth();
        var h = FXGL.getAppHeight();

        var dim = new Rectangle(w, h, Color.color(0, 0, 0, 0.5));
        var txt = new Text("Paused");
        txt.setFill(Color.WHITE);
        txt.setFont(Font.font(40));

        overlay = new StackPane(dim, txt);
        overlay.setAlignment(Pos.CENTER);

        FXGL.addUINode(overlay);
        FXGL.getGameController().pauseEngine();
        visible = true;
    }

    private static void hide() {
        if (overlay != null) {
            FXGL.getGameScene().removeUINode(overlay);
            overlay = null;
        }
        FXGL.getGameController().resumeEngine();
        visible = false;
    }
}