package com.arena.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// Wide rays of orange light that shine from behind the roaring Dragon and turn slowly
public class LightRays {
    private final double PIXEL = 8;
    private final double RADIUS = 340; // pixels
    private final double RAY = 36; // degrees from one ray to the next one
    private final double RAY_WIDTH = 15; // degrees
    private final double TURN_SPEED = 25; // degrees per second
    private final double DRAW_TIME = 0.05; // seconds between two pictures, like all pixel animations

    // From the middle to the end
    private final Color[] COLORS = { Color.web("#ffe08a", 0.5), Color.web("#ffb050", 0.4), Color.web("#ff8a2e", 0.28),
            Color.web("#f2641f", 0.16), Color.web("#d8431f", 0.08) };

    private final Canvas canvas = new Canvas(RADIUS * 2, RADIUS * 2);
    private double time = 0;
    private double drawLeft = 0;

    public LightRays() {
        canvas.setVisible(false);
    }

    // x, y: the middle. strength: from 0 to 1.
    public void show(double x, double y, double strength, double dt) {
        canvas.setVisible(strength > 0);
        canvas.setOpacity(strength);
        canvas.setLayoutX(x - RADIUS);
        canvas.setLayoutY(y - RADIUS);
        time += dt;
        drawLeft -= dt;
        if (strength > 0 && drawLeft <= 0) {
            drawLeft = DRAW_TIME;
            draw();
        }
    }

    private void draw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, RADIUS * 2, RADIUS * 2);
        for (double x = 0; x < RADIUS * 2; x += PIXEL) {
            for (double y = 0; y < RADIUS * 2; y += PIXEL) {
                double part = Math.hypot(x - RADIUS, y - RADIUS) / RADIUS; // 0 in the middle, 1 at the end
                double angle = Math.toDegrees(Math.atan2(y - RADIUS, x - RADIUS)) + 360 + time * TURN_SPEED;
                if (part >= 1 || angle % RAY > RAY_WIDTH)
                    continue;
                gc.setFill(COLORS[(int) (part * COLORS.length)]);
                gc.fillRect(x, y, PIXEL, PIXEL);
            }
        }
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
