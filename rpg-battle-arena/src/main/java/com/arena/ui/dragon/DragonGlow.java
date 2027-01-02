package com.arena.ui.dragon;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// Orange light on the floor around an angry Dragon, made of pixel rings.
// It is drawn only once. After that, only its size and its strength change.
public class DragonGlow {
    private final double PIXEL = 4;
    private final double RADIUS = 220; // pixels, at full strength
    private final double FLAT = 0.7; // we look from the side, so the light is less high than wide
    private final Color[] COLORS = { Color.web("#ffb050", 0.62), Color.web("#ff8a2e", 0.5), Color.web("#f2641f", 0.38),
            Color.web("#d8431f", 0.25), Color.web("#a82a1c", 0.13) }; // from the middle to the edge

    private final Canvas canvas = new Canvas(RADIUS * 2, RADIUS * 2);

    public DragonGlow() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        for (double x = 0; x < RADIUS * 2; x += PIXEL) {
            for (double y = 0; y < RADIUS * 2; y += PIXEL) {
                double part = Math.hypot(x - RADIUS, (y - RADIUS) / FLAT) / RADIUS; // 0 in the middle, 1 at the edge
                part += Math.random() * 0.06; // ragged borders between the rings
                if (part >= 1)
                    continue;
                gc.setFill(COLORS[(int) (part * COLORS.length)]);
                gc.fillRect(x, y, PIXEL, PIXEL);
            }
        }
        canvas.setVisible(false);
    }

    // x, y: the middle. strength: from 0 to 1.
    public void show(double x, double y, double strength) {
        canvas.setVisible(strength > 0);
        canvas.setLayoutX(x - RADIUS);
        canvas.setLayoutY(y - RADIUS);
        canvas.setOpacity(strength);
        canvas.setScaleX(0.5 + 0.5 * strength);
        canvas.setScaleY(0.5 + 0.5 * strength);
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
