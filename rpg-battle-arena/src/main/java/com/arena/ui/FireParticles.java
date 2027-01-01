package com.arena.ui;

import java.util.ArrayList;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// Small squares of fire: trails behind fireballs, explosions and the Fire Ring blast.
// They are all drawn on one canvas that covers the map.
public class FireParticles {
    private final double PIXEL = 4; // all squares stay on a grid of this size
    private final double TRAIL_PER_SECOND = 55;

    private final Canvas canvas;
    private final ArrayList<Particle> particles = new ArrayList<>();

    private class Particle {
        double x, y;
        double speedX, speedY; // pixels per second
        double age = 0;
        double lifeTime; // seconds
        int size; // in squares
        Color[] colors; // from hot to cold
    }

    public FireParticles(double width, double height) {
        canvas = new Canvas(width, height);
        canvas.setMouseTransparent(true);
        canvas.setViewOrder(-1); // in front of the monsters and the fireballs
    }

    // Flames that stay behind a flying fireball
    public void addTrail(FireBall fireBall, double dt) {
        double size = fireBall.getType().getSize();
        if (Math.random() > TRAIL_PER_SECOND * dt)
            return;
        double x = fireBall.getTailX() + random(-size, size) / 8;
        double y = fireBall.getTailY() + random(-size, size) / 8;
        add(x, y, random(0, 2 * Math.PI), random(5, 30), random(0.25, 0.45), size > 50 ? 2 : 1,
                fireBall.getType().getColors());
    }

    // A fireball hits something: bigger fireballs make bigger explosions
    public void addExplosion(FireBall fireBall) {
        double size = fireBall.getType().getSize();
        Color[] colors = fireBall.getType().getColors();
        for (int i = 0; i < size / 2.5; i++) {
            add(fireBall.getX(), fireBall.getY(), random(0, 2 * Math.PI), random(20, size * 3), random(0.2, 0.5),
                    1 + i % 3, colors);
        }
    }

    // The Fire Ring: a closed ring of fire that grows, and slower flames inside it
    public void addBlast(double x, double y) {
        final int RING = 60;
        final double START = 28; // leave the Mage visible in the middle
        for (int i = 0; i < RING; i++) {
            double angle = 2 * Math.PI * i / RING;
            double startX = x + Math.cos(angle) * START;
            double startY = y + Math.sin(angle) * START;
            add(startX, startY, angle, 280, 0.45, 3, FireBallType.BIG.getColors());
            add(startX, startY, angle, 190, 0.4, 2, FireBallType.BLUE.getColors());
            if (i % 2 == 0)
                add(startX, startY, angle, random(30, 160), random(0.4, 0.8), 2, FireBallType.BIG.getColors());
        }
    }

    private void add(double x, double y, double angle, double speed, double lifeTime, int size, Color[] colors) {
        Particle particle = new Particle();
        particle.x = x;
        particle.y = y;
        particle.speedX = Math.cos(angle) * speed;
        particle.speedY = Math.sin(angle) * speed;
        particle.lifeTime = lifeTime;
        particle.size = size;
        particle.colors = colors;
        particles.add(particle);
    }

    public void update(double dt) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (Particle particle : particles) {
            particle.age += dt;
            particle.x += particle.speedX * dt;
            particle.y += particle.speedY * dt;
        }
        particles.removeIf(particle -> particle.age >= particle.lifeTime);

        for (Particle particle : particles) {
            // The fire gets colder and smaller: white, yellow, orange, red
            double progress = particle.age / particle.lifeTime; // from 0 to 1
            gc.setFill(particle.colors[(int) (progress * particle.colors.length)]);
            double size = PIXEL * Math.ceil(particle.size * (1 - progress));
            gc.fillRect(snap(particle.x - size / 2), snap(particle.y - size / 2), size, size);
        }
    }

    // Move a number to the pixel grid
    private double snap(double value) {
        return Math.round(value / PIXEL) * PIXEL;
    }

    private double random(double min, double max) {
        return min + Math.random() * (max - min);
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
