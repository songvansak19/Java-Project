package com.arena.ui.effect;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// The red circle on the floor that shows where the Dragon will attack.
// It fills up from the middle, and gets a bright edge when it can't move anymore.
public class CircleWarning {
    private final double PIXEL = 4; // the circle is made of squares of this size
    private final double EDGE_WIDTH = 5;
    private final double DASH = 45; // degrees from one dash of the edge to the next
    private final double DASH_GAP = 16;
    private final double TURN_SPEED = 90; // degrees per second

    private final Color EMPTY = Color.web("#ff2a2a", 0.18);
    private final Color FULL = Color.web("#ff2a2a", 0.4);
    private final Color EDGE = Color.web("#ff3c32", 0.86);
    private final Color LOCKED_EDGE = Color.web("#ffd9a0", 0.94);
    private final Color WHITE = Color.web("#ffffff", 0.45);
    private final Color WHITE_EDGE = Color.WHITE;

    private boolean isWhite = false;
    private double radius;
    private double middle; // the middle of the circle on the canvas
    private final Canvas canvas = new Canvas();

    public CircleWarning(double radius) {
        setRadius(radius);
        canvas.setVisible(false);
    }

    // The canvas gets bigger too, so the circle is never cut off
    public void setRadius(double radius) {
        this.radius = radius;
        middle = snap(radius) + 2 * PIXEL;
        canvas.setWidth(middle * 2);
        canvas.setHeight(middle * 2);
    }

    // The whole circle turns white: the last moment to get out
    public void setWhite(boolean isWhite) {
        this.isWhite = isWhite;
    }

    public void hide() {
        canvas.setVisible(false);
    }

    // x, y: the middle. time: seconds since it started. progress: from 0 to 1.
    public void draw(double x, double y, double time, double progress, boolean isLocked) {
        canvas.setVisible(true);
        canvas.setLayoutX(Math.round(x - middle));
        canvas.setLayoutY(Math.round(y - middle));
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Look at every square and choose its color
        for (double squareX = -middle; squareX < middle; squareX += PIXEL) {
            for (double squareY = -middle; squareY < middle; squareY += PIXEL) {
                double distance = Math.hypot(squareX, squareY);
                if (distance > radius)
                    continue;

                double angle = Math.toDegrees(Math.atan2(squareY, squareX)) + 180 + time * TURN_SPEED;
                boolean isDash = angle % DASH > DASH_GAP;
                if (isWhite)
                    gc.setFill(distance > radius - EDGE_WIDTH ? WHITE_EDGE : WHITE);
                else if (distance > radius - EDGE_WIDTH && (isLocked || isDash))
                    gc.setFill(isLocked ? LOCKED_EDGE : EDGE);
                else
                    gc.setFill(distance < radius * progress ? FULL : EMPTY);
                gc.fillRect(middle + squareX, middle + squareY, PIXEL, PIXEL);
            }
        }
    }

    // Move a number to the pixel grid
    private double snap(double value) {
        return Math.round(value / PIXEL) * PIXEL;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
