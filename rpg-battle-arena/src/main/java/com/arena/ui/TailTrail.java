package com.arena.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// The bright trail on the floor behind the Dragon's tail, shaped like a moon:
// pointed at the tail, then wide, then thinner and darker to its end.
public class TailTrail {
    private final double PIXEL = 4; // made of squares of this size
    private final double INNER_RADIUS = 50; // the trail starts here and ends at the red circle
    private final double LENGTH = 150; // degrees
    private final double POINT = 35; // degrees until it is wide

    private final Color[] COLORS = { Color.web("#fff8e0", 0.9), Color.web("#e0d0b0", 0.65),
            Color.web("#a08c90", 0.4) };
    private final Color[] FIRE_COLORS = { Color.web("#fee761", 0.95), Color.web("#feae34", 0.8),
            Color.web("#b5311c", 0.55) };

    private final double radius;
    private final double middle; // the middle of the circle on the canvas
    private final Canvas canvas;

    public TailTrail(double radius) {
        this.radius = radius;
        middle = Math.round(radius / PIXEL) * PIXEL + 2 * PIXEL;
        canvas = new Canvas(middle * 2, middle * 2);
        canvas.setVisible(false);
    }

    public void hide() {
        canvas.setVisible(false);
    }

    // x, y: the middle. angle: where the tail is now, in degrees.
    // way: 1 if the tail turns clockwise, -1 if not. turned: degrees since the spin started.
    public void draw(double x, double y, double angle, int way, double turned, boolean isFire) {
        canvas.setVisible(true);
        canvas.setLayoutX(Math.round(x - middle));
        canvas.setLayoutY(Math.round(y - middle));
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        Color[] colors = isFire ? FIRE_COLORS : COLORS;
        double length = Math.min(turned, LENGTH);
        for (double squareX = -middle; squareX < middle; squareX += PIXEL) {
            for (double squareY = -middle; squareY < middle; squareY += PIXEL) {
                double distance = Math.hypot(squareX, squareY);
                if (distance < INNER_RADIUS || distance > radius)
                    continue;

                // How many degrees the tail is already past this square
                double squareAngle = Math.toDegrees(Math.atan2(squareY, squareX));
                double behind = (way * (angle - squareAngle) % 360 + 360) % 360;
                double age = behind / LENGTH; // from 0 at the tail to 1 at the end of the trail
                double width = (radius - INNER_RADIUS) * (1 - age) * Math.min(0.15 + behind / POINT, 1);
                if (behind > length || distance < radius - width)
                    continue;

                gc.setFill(colors[(int) (Math.min(age, 0.99) * colors.length)]);
                gc.fillRect(middle + squareX, middle + squareY, PIXEL, PIXEL);
            }
        }
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
