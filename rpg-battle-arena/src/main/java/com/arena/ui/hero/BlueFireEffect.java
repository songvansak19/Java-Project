package com.arena.ui.hero;

import javafx.scene.Group;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

// The look of the Mage during the blue fire: an outline that blinks blue, yellow and white,
// a magic circle on the floor, and sparks that rise around the Mage
public class BlueFireEffect {
    private final Color[] COLORS = { Color.web("#1ea7ff"), Color.web("#ffd92e"), Color.WHITE };
    private final Color CIRCLE_COLOR = Color.web("#0099db");
    private final double COLOR_TIME = 0.25; // seconds per color, so 4 changes per second
    private final double PIXEL = 4; // all squares stay on a grid of this size

    private final int SPARK_COUNT = 22;
    private final double SPARK_TIME = 0.9; // seconds to rise and fade
    private final double SPARK_HEIGHT = 64; // pixels

    private final int CIRCLE_SQUARES = 48;
    private final int CIRCLE_LIGHTS = 4; // bright tails that run around the circle
    private final double CIRCLE_TURNS = 0.5; // per second
    private final double CIRCLE_WIDTH = 42; // from the middle to the side
    private final double CIRCLE_HEIGHT = 20; // flatter than wide, so it lies on the floor

    private ImageView mage;
    private Group sparks = new Group(); // its 0, 0 is the middle of the Mage
    private Group circle = new Group(); // its 0, 0 is between the feet
    private double time = 0;

    public BlueFireEffect(ImageView mage) {
        this.mage = mage;
        for (int i = 0; i < SPARK_COUNT; i++) {
            double size = i % 4 == 0 ? 2 * PIXEL : PIXEL;
            Rectangle spark = new Rectangle(size, size, COLORS[i % COLORS.length]);
            spark.setX(snap(-32 + Math.random() * 60));
            sparks.getChildren().add(spark);
        }
        for (int i = 0; i < CIRCLE_SQUARES; i++) {
            double angle = 2 * Math.PI * i / CIRCLE_SQUARES;
            Rectangle square = new Rectangle(PIXEL, PIXEL);
            square.setX(snap(Math.cos(angle) * CIRCLE_WIDTH));
            square.setY(snap(Math.sin(angle) * CIRCLE_HEIGHT));
            circle.getChildren().add(square);
        }
        showAll(false);
    }

    private void showAll(boolean visible) {
        sparks.setVisible(visible);
        circle.setVisible(visible);
    }

    public void start() {
        time = 0;
        showAll(true);
    }

    public void stop() {
        mage.setEffect(null);
        showAll(false);
    }

    public void update(double dt) {
        time += dt;
        Color color = COLORS[(int) (time / COLOR_TIME) % COLORS.length];
        double centerX = Math.round(mage.getLayoutX() + 100);
        double centerY = Math.round(mage.getLayoutY() + 100);

        // A sharp outline, then a soft glow around it
        DropShadow outline = new DropShadow(BlurType.THREE_PASS_BOX, color, 4, 0.95, 0, 0);
        DropShadow glow = new DropShadow(BlurType.THREE_PASS_BOX, color, 28, 0.35, 0, 0);
        glow.setInput(outline);
        mage.setEffect(glow);

        updateSparks(centerX, centerY);
        updateCircle(centerX, centerY + 16, color);
    }

    private void updateSparks(double x, double y) {
        sparks.setLayoutX(x);
        sparks.setLayoutY(y);
        for (int i = 0; i < SPARK_COUNT; i++) {
            // Every spark starts at another moment. Progress goes from 0 to 1, then starts again.
            double progress = (time / SPARK_TIME + (double) i / SPARK_COUNT) % 1;
            sparks.getChildren().get(i).setTranslateY(snap(20 - progress * SPARK_HEIGHT));
            sparks.getChildren().get(i).setOpacity(1 - Math.floor(progress * 4) / 4); // fades in 4 steps
        }
    }

    // The bright lights run around the circle and leave a tail behind
    private void updateCircle(double x, double y, Color lightColor) {
        circle.setLayoutX(x);
        circle.setLayoutY(y);
        for (int i = 0; i < CIRCLE_SQUARES; i++) {
            // How far this square is behind the next light: 0 is the light itself, 1 is the end of the tail
            double place = (double) i / CIRCLE_SQUARES;
            double behind = ((time * CIRCLE_TURNS - place) * CIRCLE_LIGHTS % 1 + 1) % 1;
            Rectangle square = (Rectangle) circle.getChildren().get(i);
            square.setFill(behind < 0.25 ? lightColor : CIRCLE_COLOR);
            square.setOpacity(behind < 0.5 ? 1 : 0.5);
        }
    }

    // Move a number to the pixel grid
    private double snap(double value) {
        return Math.round(value / PIXEL) * PIXEL;
    }

    public Group getSparks() {
        return sparks;
    }

    public Group getCircle() {
        return circle;
    }
}
