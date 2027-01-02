package com.arena.ui.effect;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// The arrow on the floor that shows where the Vampire will dash,
// or where the first slash of the Frostfire Knight will fly.
// It fills up while they charge, and gets a bright edge when the aim is locked.
// The knight's arrow turns white at the moment when the hero has to dash.
public class DashWarning {
    private final double PIXEL = 4; // the arrow is made of squares of this size
    private final double halfWidth;
    private boolean isWhite = false;
    private final double TIP = 20; // the arrow ends this far after the middle of the Vampire
    private final double STRIPE_GAP = 40; // pixels between two moving stripes
    private final double STRIPE_SIZE = 12;
    private final double STRIPE_SPEED = 120; // pixels per second

    private final Color EMPTY = Color.web("#ff2a2a", 0.14);
    private final Color FULL = Color.web("#ff2a2a", 0.32);
    private final Color STRIPE = Color.web("#ff6a5a", 0.5);
    private final Color EDGE = Color.web("#ff2a2a", 0.6);
    private final Color LOCKED_EDGE = Color.web("#ffd9a0", 0.95);
    private final Color WHITE = Color.web("#ffffff", 0.5);

    private final Canvas canvas;
    private final double middle; // the monster stands in the middle of the canvas

    public DashWarning(double maxLength, double halfWidth) {
        this.halfWidth = halfWidth;
        middle = maxLength + 2 * TIP;
        canvas = new Canvas(middle * 2, middle * 2);
        canvas.setVisible(false);
    }

    public void show() {
        canvas.setVisible(true);
    }

    public void hide() {
        canvas.setVisible(false);
    }

    public void setWhite(boolean isWhite) {
        this.isWhite = isWhite;
    }

    // x, y: the middle of the monster. time: seconds since it started. progress: from 0 to 1.
    public void draw(double x, double y, double angle, double length, double time, double progress,
            boolean isLocked) {
        canvas.setLayoutX(Math.round(x - middle));
        canvas.setLayoutY(Math.round(y - middle));
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        double end = length + TIP;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        // Look at every square near the arrow and choose its color
        double left = snap(Math.min(0, cos * end) - halfWidth);
        double right = Math.max(0, cos * end) + halfWidth;
        double top = snap(Math.min(0, sin * end) - halfWidth);
        double bottom = Math.max(0, sin * end) + halfWidth;
        for (double squareX = left; squareX <= right; squareX += PIXEL) {
            for (double squareY = top; squareY <= bottom; squareY += PIXEL) {
                double forward = squareX * cos + squareY * sin; // how far along the arrow
                double side = Math.abs(squareY * cos - squareX * sin); // how far from its middle line
                double widthHere = Math.min(halfWidth, end - forward); // gets narrow at the tip
                if (forward < 0 || side > widthHere)
                    continue;

                gc.setFill(getColor(forward, side, widthHere, end, time, progress, isLocked));
                gc.fillRect(middle + squareX, middle + squareY, PIXEL, PIXEL);
            }
        }
    }

    private Color getColor(double forward, double side, double widthHere, double end, double time,
            double progress, boolean isLocked) {
        boolean isEdge = side > widthHere - PIXEL * 1.5;
        if (isWhite)
            return isEdge ? Color.WHITE : WHITE;
        if (isEdge)
            return isLocked ? LOCKED_EDGE : EDGE;

        // Stripes shaped like > that move away from the monster
        double place = forward + side - time * STRIPE_SPEED;
        if ((place % STRIPE_GAP + STRIPE_GAP) % STRIPE_GAP < STRIPE_SIZE)
            return STRIPE;

        return forward < end * progress ? FULL : EMPTY;
    }

    // Move a number to the pixel grid
    private double snap(double value) {
        return Math.round(value / PIXEL) * PIXEL;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
