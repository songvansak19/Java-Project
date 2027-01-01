package com.arena;

import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

// The window of the game. F11 switches to full screen and back, and Esc leaves it.
// All screens are made for 800 x 600. In full screen everything gets bigger until it fits the height
// of the monitor. A wide monitor also shows more on the left and right.
public class GameWindow {
    private static final double WIDTH = 800;
    private static final double HEIGHT = 600;

    private final Stage stage;

    public GameWindow(Stage stage, String title) {
        this.stage = stage;
        stage.setTitle(title + " (F11: full screen)");
        stage.setResizable(false);
        stage.setFullScreenExitHint(""); // no big message every time
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH); // see pressKey
    }

    public Scene createScene(Region screen) {
        Scene scene = new Scene(new ScaledPane(screen), WIDTH, HEIGHT, Color.web("#111116"));
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> pressKey(e));
        return scene;
    }

    private void pressKey(KeyEvent e) {
        boolean leaves = e.getCode() == KeyCode.ESCAPE && stage.isFullScreen();
        if (e.getCode() == KeyCode.F11 || leaves) {
            stage.setFullScreen(!stage.isFullScreen());
            e.consume(); // the game doesn't get this key
        }
    }

    // Change to another screen, and stay in full screen
    public void show(Scene scene) {
        boolean isFullScreen = stage.isFullScreen();
        stage.setScene(scene);
        if (isFullScreen)
            stage.setFullScreen(true);
        else
            stage.centerOnScreen();
    }

    // Makes its screen bigger or smaller, so it always fits
    private static class ScaledPane extends Pane {
        private final Region screen;
        private final Group layer; // around the screen, because a screen can have its own scale (like the login)
        private final Scale scale = new Scale(1, 1);

        ScaledPane(Region screen) {
            this.screen = screen;
            layer = new Group(screen);
            layer.setAutoSizeChildren(false); // we choose the size
            layer.getTransforms().add(scale);
            getChildren().add(layer);
        }

        // JavaFX calls this when the size changes
        @Override
        protected void layoutChildren() {
            double size = Math.min(getWidth() / WIDTH, getHeight() / HEIGHT); // 1 in the normal window
            scale.setX(size);
            scale.setY(size);
            screen.resize(getWidth() / size, getHeight() / size);
        }
    }
}
