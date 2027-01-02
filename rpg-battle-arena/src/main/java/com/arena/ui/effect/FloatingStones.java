package com.arena.ui.effect;

import java.util.ArrayList;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// Small stones around the Dragon while it gets angry: they shake and lift off with every heartbeat,
// fall down when it gets still, and fly away when it roars. The Frostfire Knight uses them when he charges his sword.
public class FloatingStones {
    private final double PIXEL = 4;
    private final int COUNT = 18;
    private final double WIDTH = 640; // of the canvas, in pixels
    private final double HEIGHT = 520;
    private final double GRAVITY = 2000; // pixels per second, every second

    private final Color LIGHT = Color.web("#b9a08f");
    private final Color DARK = Color.web("#6d4a4f");
    private final Color SHADOW = Color.web("#000000", 0.4);

    private class Stone {
        double x, y; // where it is above the floor, from the middle of the canvas
        double speedX = 0, speedY = 0; // pixels per second
        double height = 0;
        double speedUp = 0;
        int size; // in squares
    }

    private Canvas canvas = new Canvas(WIDTH, HEIGHT);
    private ArrayList<Stone> stones = new ArrayList<>();
    private boolean isFloating = true; // false: they fall

    public FloatingStones() {
        canvas.setVisible(false);
    }

    // x, y: the middle. The stones lie in a ring around it.
    public void start(double x, double y) {
        canvas.setLayoutX(x - WIDTH / 2);
        canvas.setLayoutY(y - HEIGHT / 2);
        canvas.setVisible(true);
        stones.clear(); // from the last time
        isFloating = true;
        for (int i = 0; i < COUNT; i++) {
            double angle = 2 * Math.PI * (i + Math.random() * 0.7) / COUNT;
            double distance = 75 + Math.random() * 75;
            Stone stone = new Stone();
            stone.x = Math.cos(angle) * distance;
            stone.y = Math.sin(angle) * distance * 0.65; // we look from the side
            stone.size = 1 + i % 3;
            stones.add(stone);
        }
    }

    // Once for every heartbeat. strength: 0 for the first one, then 1, 2, ...
    public void lift(int strength) {
        for (Stone stone : stones) {
            stone.speedUp += (15 + 9 * strength) * (0.6 + 0.8 * Math.random());
        }
    }

    public void fall() {
        isFloating = false;
    }

    public void flyAway() {
        isFloating = false;
        for (Stone stone : stones) {
            double angle = Math.atan2(stone.y, stone.x);
            double speed = 260 + Math.random() * 260;
            stone.speedX = Math.cos(angle) * speed;
            stone.speedY = Math.sin(angle) * speed * 0.65;
            stone.speedUp = 200 + Math.random() * 250;
        }
    }

    public void hide() {
        stones.clear();
        canvas.setVisible(false);
    }

    // light: how well we can see them, from 0 to 1
    public void update(double dt, double light) {
        if (stones.isEmpty())
            return;
        canvas.setOpacity(light);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, WIDTH, HEIGHT);
        for (Stone stone : stones) {
            move(stone, dt);
            draw(gc, stone);
        }
    }

    private void move(Stone stone, double dt) {
        stone.x += stone.speedX * dt;
        stone.y += stone.speedY * dt;
        stone.height += stone.speedUp * dt;
        if (isFloating)
            stone.speedUp -= stone.speedUp * 3 * dt; // slower and slower, until it floats
        else
            stone.speedUp -= GRAVITY * dt;

        if (stone.height < 0) { // it lies on the floor again
            stone.height = 0;
            stone.speedX = 0;
            stone.speedY = 0;
            stone.speedUp = 0;
        }
    }

    private void draw(GraphicsContext gc, Stone stone) {
        double size = stone.size * PIXEL;
        double shake = isFloating && stone.height > 0 ? Math.random() * 3 - 1.5 : 0;
        double x = snap(WIDTH / 2 + stone.x + shake);
        double y = snap(HEIGHT / 2 + stone.y);
        gc.setFill(SHADOW);
        gc.fillRect(x, y + size, size, PIXEL);
        gc.setFill(DARK);
        gc.fillRect(x, snap(y - stone.height), size, size);
        gc.setFill(LIGHT);
        gc.fillRect(x, snap(y - stone.height), size, size / 2); // the upper half is brighter
    }

    // Move a number to half of the pixel grid, so the slow stones don't jump
    private double snap(double value) {
        return Math.round(value / 2) * 2;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
