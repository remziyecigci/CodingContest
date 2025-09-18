package com.desperatejunior.ui;

import com.almasb.fxgl.dsl.FXGL;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class HUD {
    private final String[] tips = new String[]{
            "Build your network!\n" +
                    " → Connect with people, open up opportunities!",
            "Prepare yourself!\n" +
                    " → Be ready for interviews, highlight your strengths.",
            "Grow your soft skills!\n" +
                    " → Improve communication, teamwork, and problem-solving.",
            "You don't need perfection — just persistence."
    };

    private int tipIndex = 0;
    private Text tipText;

    public void attach() {
        var distance = makeText();
        distance.textProperty().bind(FXGL.getip("distance").asString("Distance: %d"));

        var skills = makeText();
        skills.textProperty().bind(FXGL.getip("skills").asString("Skill Points: %d"));

        var high = makeText();
        high.textProperty().bind(Bindings.createStringBinding(
                () -> "High Score: " + FXGL.geti("highScore"),
                FXGL.getWorldProperties().intProperty("highScore")
        ));

        var left = new VBoxPad(6, distance, skills, high);
        left.setTranslateX(16);
        left.setTranslateY(12);

        var hearts = new HBox(6, heart(1), heart(2), heart(3));
        hearts.setTranslateX(FXGL.getAppWidth() - 16 - 120);
        hearts.setTranslateY(12);

        var shield = makeText("Shield: ");
        var shieldVal = makeText();
        shieldVal.textProperty().bind(Bindings.createStringBinding(
                () -> FXGL.getb("hasShield") ? "ON" : "OFF",
                FXGL.getWorldProperties().booleanProperty("hasShield")
        ));
        var right = new HBox(8, shield, shieldVal);
        right.setTranslateX(FXGL.getAppWidth() - 16 - 180);
        right.setTranslateY(42);

        tipText = makeText(tips[0]);
        tipText.setTranslateY(FXGL.getAppHeight() - 24);

        FXGL.addUINode(left);
        FXGL.addUINode(hearts);
        FXGL.addUINode(right);
        FXGL.addUINode(tipText);

        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(10), e -> {
            tipIndex = (tipIndex + 1) % tips.length;
            tipText.setText(tips[tipIndex]);
        }));
        tl.setCycleCount(Timeline.INDEFINITE);
        tl.play();
    }

    private Text makeText() {
        return makeText("");
    }

    private Text makeText(String s) {
        var t = new Text(s);
        t.setFill(Color.WHITE);
        t.setFont(Font.font(18));
        return t;
    }

    private Node heart(int slot) {
        var c = new Circle(10);
        c.setFill(Color.DARKRED);
        c.setStroke(Color.WHITE);
        FXGL.getWorldProperties().intProperty("hearts").addListener((obs, oldV, newV) -> {
            c.setFill(newV.intValue() >= slot ? Color.RED : Color.DARKRED);
        });
        c.setFill(FXGL.geti("hearts") >= slot ? Color.RED : Color.DARKRED);
        return c;
    }

    private static class VBoxPad extends javafx.scene.layout.VBox {
        VBoxPad(double spacing, Node... children) {
            super(spacing, children);
            setPadding(new Insets(6));
        }
    }
}