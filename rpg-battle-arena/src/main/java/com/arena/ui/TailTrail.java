package com.arena.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// What the Dragon's tail does to the air, drawn on the floor inside the red circle.
// Before the spin: three thin lines of wind that turn faster and faster, and meet at the tail.
// During the spin: a bright trail behind the tail, shaped like a moon. It is pointed at the tail,
// then wide, then thinner and darker to its end. The faster the tail, the longer and wider it is.
public class TailTrail {
    private final double PIXEL = 4; // made of squares of this size
    private final double INNER_RADIUS = 50; // the trail starts here and ends at the red circle
    private final double LENGTH = 280; // degrees, at full speed
    private final double POINT = 35; // degrees until it is wide

    private final double[] WIND_RADIUS = { 68, 88, 106 }; // one line for each
    private final double WIND_LENGTH = 75; // degrees
    private final double WIND_TURNS = 1.25;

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

    // An empty canvas with its middle at x, y
    private GraphicsContext startDrawing(double x, double y) {
        canvas.setVisible(true);
        canvas.setLayoutX(Math.round(x - middle));
        canvas.setLayoutY(Math.round(y - middle));
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        return gc;
    }

    // How many degrees something at this angle is already past a square. way: see draw().
    private double getBehind(double angle, int way, double squareX, double squareY) {
        double squareAngle = Math.toDegrees(Math.atan2(squareY, squareX));
        return (way * (angle - squareAngle) % 360 + 360) % 360;
    }

    // The wind before the spin. It turns faster and faster, and the three lines meet at the tail.
    // angle: where the tail is, in degrees. progress: from 0 to 1. way: see draw().
    public void drawWind(double x, double y, double angle, double progress, int way, boolean isFire) {
        GraphicsContext gc = startDrawing(x, y);
        double left = 1 - progress * progress; // from 1 to 0, slow at first
        drawLines(gc, angle - way * 360 * WIND_TURNS * left, 120 * left, WIND_LENGTH * (0.3 + 0.7 * progress), way,
                isFire ? FIRE_COLORS : COLORS);
    }

    // angle: where the first line starts. gap: degrees from one line to the next.
    private void drawLines(GraphicsContext gc, double angle, double gap, double length, int way, Color[] colors) {
        for (double squareX = -middle; squareX < middle; squareX += PIXEL) {
            for (double squareY = -middle; squareY < middle; squareY += PIXEL) {
                double distance = Math.hypot(squareX, squareY);
                for (int i = 0; i < WIND_RADIUS.length; i++) {
                    double behind = getBehind(angle - way * gap * i, way, squareX, squareY);
                    if (Math.abs(distance - WIND_RADIUS[i]) > PIXEL * 0.6 || behind >= length)
                        continue;
                    gc.setFill(colors[(int) (behind / length * colors.length)]);
                    gc.fillRect(middle + squareX, middle + squareY, PIXEL, PIXEL);
                }
            }
        }
    }

    // The trail of the spin. x, y: the middle. angle: where the tail is now, in degrees.
    // way: 1 if the tail turns clockwise, -1 if not. speed: from 0 to 1.
    // isStart: in the first half of the spin, the lines of wind get shorter while the trail grows.
    public void draw(double x, double y, double angle, int way, double speed, boolean isStart, boolean isFire) {
        GraphicsContext gc = startDrawing(x, y);
        Color[] colors = isFire ? FIRE_COLORS : COLORS;
        if (isStart && speed < 0.25)
            drawLines(gc, angle, 0, WIND_LENGTH * (1 - 4 * speed), way, colors);

        double length = LENGTH * speed;
        double widest = (radius - INNER_RADIUS) * (0.35 + 0.65 * speed);
        for (double squareX = -middle; squareX < middle; squareX += PIXEL) {
            for (double squareY = -middle; squareY < middle; squareY += PIXEL) {
                double distance = Math.hypot(squareX, squareY);
                if (distance < INNER_RADIUS || distance > radius)
                    continue;

                double behind = getBehind(angle, way, squareX, squareY);
                double age = behind / length; // from 0 at the tail to 1 at the end of the trail
                double width = widest * (1 - age) * Math.min(0.15 + behind / POINT, 1);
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
