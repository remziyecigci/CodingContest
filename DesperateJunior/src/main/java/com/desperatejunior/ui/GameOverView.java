package com.desperatejunior.ui;

import com.almasb.fxgl.dsl.FXGL;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class GameOverView {
    private StackPane overlay;

    public void show(int finalScore) {
        if (overlay != null) return;

        int w = FXGL.getAppWidth();
        int h = FXGL.getAppHeight();

        var dim = new Rectangle(w, h, Color.color(0, 0, 0, 0.6));

        var title = new Text("Your Journey");
        title.setFill(Color.WHITE);
        title.setFont(Font.font(36));

        int distance = FXGL.geti("distance");
        int skills = FXGL.geti("skills");
        int certs = FXGL.geti("certificates");
        int high = Math.max(FXGL.geti("highScore"), finalScore);

        var t1 = makeLine("Distance: " + distance);
        var t2 = makeLine("Skill Points: " + skills);
        var t3 = makeLine("Certificates: " + certs);
        var t4 = makeLine("Final Score: " + finalScore);
        var t5 = makeLine("High Score: " + high);

        var restart = new Button("Restart");
        restart.setOnAction(e -> {
            FXGL.getGameController().startNewGame();
        });

        var quit = new Button("Quit");
        quit.setOnAction(e -> {
            FXGL.getGameController().exit();
        });

        var buttons = new VBox(10, restart, quit);
        buttons.setAlignment(Pos.CENTER);

        var box = new VBox(12, title, t1, t2, t3, t4, t5, buttons);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(420);
        box.setStyle("-fx-background-color: rgba(30,30,40,0.85); -fx-background-radius: 10;");

        overlay = new StackPane(dim, box);
        overlay.setAlignment(Pos.CENTER);

        FXGL.addUINode(overlay);
    }

    private Node makeLine(String s) {
        var t = new Text(s);
        t.setFill(Color.WHITE);
        t.setFont(Font.font(20));
        return t;
    }
}