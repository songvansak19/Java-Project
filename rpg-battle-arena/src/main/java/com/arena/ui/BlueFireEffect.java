package com.arena.ui;

import javafx.scene.Group;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

// The look of the Mage during the blue fire:
// an outline that blinks blue, yellow and white, and sparks that rise around the Mage
public class BlueFireEffect {
    private final Color[] COLORS = { Color.web("#1ea7ff"), Color.web("#ffd92e"), Color.WHITE };
    private final double COLOR_TIME = 0.25; // seconds per color, so 4 changes per second

    private final int SPARK_COUNT = 18;
    private final double SPARK_TIME = 0.9; // seconds to rise and fade
    private final double SPARK_HEIGHT = 55; // pixels

    private ImageView mage;
    private Group sparks = new Group(); // its 0, 0 is the middle of the Mage
    private double time = 0;

    public BlueFireEffect(ImageView mage) {
        this.mage = mage;
        for (int i = 0; i < SPARK_COUNT; i++) {
            double size = 3 + i % 3; // 3, 4 or 5 pixels
            Rectangle spark = new Rectangle(size, size, COLORS[i % COLORS.length]);
            spark.setX(-26 + Math.random() * 52);
            sparks.getChildren().add(spark);
        }
        sparks.setVisible(false);
    }

    public void start() {
        time = 0;
        sparks.setVisible(true);
    }

    public void stop() {
        mage.setEffect(null);
        sparks.setVisible(false);
    }

    public void update(double dt) {
        time += dt;
        Color color = COLORS[(int) (time / COLOR_TIME) % COLORS.length];

        // A sharp outline, then a soft glow around it
        DropShadow outline = new DropShadow(BlurType.THREE_PASS_BOX, color, 4, 0.95, 0, 0);
        DropShadow glow = new DropShadow(BlurType.THREE_PASS_BOX, color, 28, 0.35, 0, 0);
        glow.setInput(outline);
        mage.setEffect(glow);

        sparks.setLayoutX(mage.getLayoutX() + 100);
        sparks.setLayoutY(mage.getLayoutY() + 100);
        for (int i = 0; i < SPARK_COUNT; i++) {
            // Every spark starts at another moment. Progress goes from 0 to 1, then starts again.
            double progress = (time / SPARK_TIME + (double) i / SPARK_COUNT) % 1;
            sparks.getChildren().get(i).setTranslateY(22 - progress * SPARK_HEIGHT);
            sparks.getChildren().get(i).setOpacity(1 - progress);
        }
    }

    public Group getSparks() {
        return sparks;
    }
}
