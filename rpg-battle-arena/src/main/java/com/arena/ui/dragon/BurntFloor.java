package com.arena.ui.dragon;

import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// The place where the Dragon got angry: a dark, burnt floor with cracks.
// The cracks glow at first and cool down. The burnt floor stays until the Dragon is gone.
public class BurntFloor {
    private final double PIXEL = 4;
    private final double RADIUS = 150; // pixels
    private final double FLAT = 0.7; // less high than wide, like everything on the floor
    private final int CRACKS = 15;
    private final double GLOW_TIME = 4; // seconds

    private final Color BURNT = Color.web("#120a14", 0.5);
    private final Color CRACK = Color.web("#0c060e", 0.9);
    private final Color HOT = Color.web("#ff8a2e");

    private Canvas floor = new Canvas(RADIUS * 2, RADIUS * 2);
    private Canvas glow = new Canvas(RADIUS * 2, RADIUS * 2);
    private Group group = new Group(floor, glow);

    public BurntFloor() {
        group.setVisible(false);
    }

    // x, y: the middle
    public void start(double x, double y) {
        group.setVisible(true);
        group.setLayoutX(Math.round(x - RADIUS));
        group.setLayoutY(Math.round(y - RADIUS));
        glow.setOpacity(1);
        drawBurntPlace(floor.getGraphicsContext2D());
        for (int i = 0; i < CRACKS; i++) {
            drawCrack(2 * Math.PI * (i + Math.random() * 0.8) / CRACKS);
        }
    }

    // Black in the middle, and fewer and fewer squares to the edge
    private void drawBurntPlace(GraphicsContext gc) {
        gc.setFill(BURNT);
        for (double x = 0; x < RADIUS * 2; x += PIXEL) {
            for (double y = 0; y < RADIUS * 2; y += PIXEL) {
                double part = Math.hypot(x - RADIUS, (y - RADIUS) / FLAT) / RADIUS; // 0 in the middle, 1 at the edge
                if (part < 0.35 + 0.6 * Math.random() * Math.random())
                    gc.fillRect(x, y, PIXEL, PIXEL);
            }
        }
    }

    // A crooked line from the middle to the outside. Only its inner half glows.
    private void drawCrack(double angle) {
        double length = RADIUS * (0.55 + 0.4 * Math.random());
        for (double way = 20; way < length; way += PIXEL) {
            angle += (Math.random() - 0.5) * 0.16;
            double x = snap(RADIUS + Math.cos(angle) * way);
            double y = snap(RADIUS + Math.sin(angle) * way * FLAT);
            double size = way < length * 0.4 ? 2 * PIXEL : PIXEL;
            floor.getGraphicsContext2D().setFill(CRACK);
            floor.getGraphicsContext2D().fillRect(x, y, size, size);
            if (way < length * 0.6) {
                glow.getGraphicsContext2D().setFill(HOT);
                glow.getGraphicsContext2D().fillRect(x, y, PIXEL, PIXEL);
            }
        }
    }

    public void update(double dt) {
        glow.setOpacity(Math.max(glow.getOpacity() - dt / GLOW_TIME, 0));
    }

    // Move a number to the pixel grid
    private double snap(double value) {
        return Math.round(value / PIXEL) * PIXEL;
    }

    public Group getGroup() {
        return group;
    }
}
