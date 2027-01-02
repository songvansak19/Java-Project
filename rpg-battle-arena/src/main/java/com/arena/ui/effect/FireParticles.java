package com.arena.ui.effect;

import java.util.ArrayList;

import com.arena.ui.hero.FireBall;
import com.arena.ui.hero.FireBallType;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// Small squares of fire: trails behind fireballs, explosions, the Fire Ring blast,
// the breath, burst, embers and smoke of the Dragon, the hit of its tail, and the steps of the Frostfire Knight.
// They are all drawn on one canvas that covers the map.
public class FireParticles {
    private final double PIXEL = 4; // all squares stay on a grid of this size
    private final double TRAIL_PER_SECOND = 55;

    // For the Dragon's breath: the stream, then the middle and the edge of the circle
    private final Color YELLOW = Color.web("#fee761");
    private final Color ORANGE = Color.web("#feae34");
    private final Color RED = Color.web("#b5311c");
    private final Color[] STREAM_COLORS = { Color.WHITE, YELLOW, YELLOW, ORANGE };
    private final Color DEEP_ORANGE = Color.web("#f77622");
    private final Color DARK_RED = Color.web("#6a2028");
    private final Color[] CORE_COLORS = { Color.WHITE, Color.WHITE, Color.web("#fff1b8"), YELLOW };
    private final Color[] OUTER_COLORS = { YELLOW, ORANGE, DEEP_ORANGE, DEEP_ORANGE, RED };
    private final Color[] FLASH_COLORS = { Color.WHITE, Color.web("#fff1b8") };
    private final Color[] HOT_COLORS = { Color.WHITE, YELLOW, YELLOW, ORANGE, DEEP_ORANGE };
    private final Color[] WARM_COLORS = { YELLOW, ORANGE, DEEP_ORANGE, RED };
    private final Color[] COLD_COLORS = { ORANGE, DEEP_ORANGE, RED, DARK_RED };
    private final Color[] COLUMN_COLORS = { Color.WHITE, YELLOW, YELLOW, ORANGE, DEEP_ORANGE, RED };
    private final Color[] EMBER_COLORS = { YELLOW, ORANGE, RED };
    private final Color[] HIT_COLORS = { Color.WHITE, Color.web("#fff1c0"), Color.web("#cfc0a8") };
    private final Color[] ICE_COLORS = { Color.web("#e6fbff"), Color.web("#86dcfc"), Color.web("#3fa0f0"),
            Color.web("#2468cc"), Color.web("#163c8c") };
    private final Color[] RING_COLORS = { Color.WHITE, Color.web("#e6fbff"), Color.web("#86dcfc"),
            Color.web("#3fa0f0") };
    private final Color[] FLASH_ICE_COLORS = { Color.WHITE, Color.web("#e6fbff"), Color.web("#86dcfc") };
    private final Color[] WAVE_COLORS = { Color.web("#86dcfc"), Color.web("#3fa0f0"), Color.web("#2468cc") };
    private final Color[] DUST_COLORS = { Color.web("#7d8aa0"), Color.web("#5a6178"), Color.web("#463f58") };
    private final Color[] HOLE_COLORS = { Color.web("#170d1c") };
    private final Color[] STONE_COLORS = { Color.web("#a9b7c9"), Color.web("#7d8aa0"), Color.web("#5a6178") };
    private final Color[] FOOTPRINT_COLORS = { Color.web("#3fa0f0"), Color.web("#3fa0f0"), Color.web("#2468cc"),
            Color.web("#2468cc"), Color.web("#163c8c") };
    private final Color[] SMOKE_COLORS = { Color.web("#8b7b88"), Color.web("#6b5a6b"), Color.web("#4a3d4d") };

    private final Canvas canvas;
    private final ArrayList<Particle> particles = new ArrayList<>();
    private double streamLeft = 0; // parts of the breath that still have to appear
    private double streamTime = 0;
    private double flamesLeft = 0;
    private double columnLeft = 0;

    private class Particle {
        double x, y;
        double speedX, speedY; // pixels per second
        double age = 0;
        double lifeTime; // seconds
        int size; // in squares
        Color[] colors; // from hot to cold
        boolean isGrowing = false; // the others get smaller
        boolean isOnTop = false; // hot ones are drawn over the others
        double gravity = 0; // pulls it down, in pixels per second per second
    }

    public FireParticles(double width, double height) {
        canvas = new Canvas(width, height);
        canvas.setMouseTransparent(true);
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

    // The Dragon's breath: a stream from its mouth to the circle. It has a white-hot core, wider flames around it,
    // and sparks that fly off. strength: 1 is normal, more is thicker.
    public void addStream(double mouthX, double mouthY, double targetX, double targetY, double strength, double dt) {
        final double PER_SECOND = 220;
        final double FLY_TIME = 0.25; // seconds from the mouth to the circle
        double speed = Math.hypot(targetX - mouthX, targetY - mouthY) / FLY_TIME;
        streamTime += dt;
        double angle = Math.atan2(targetY - mouthY, targetX - mouthX) + Math.sin(streamTime * 30) * 0.04; // it waves

        streamLeft += PER_SECOND * strength * dt;
        while (streamLeft >= 1) {
            streamLeft--;
            double width = 0.15 * strength;
            add(mouthX, mouthY, angle + random(-width, width), speed * random(0.7, 0.95), FLY_TIME, 4, OUTER_COLORS);
            particles.getLast().isGrowing = true;
            add(mouthX, mouthY, angle + random(-width, width) / 3, speed * random(0.85, 1), FLY_TIME, 3, CORE_COLORS);
            particles.getLast().isGrowing = true;
            particles.getLast().isOnTop = true;
            if (Math.random() < 0.25)
                add(mouthX, mouthY, angle + random(-0.45, 0.45), speed * random(0.4, 0.9), random(0.2, 0.45), 1,
                        EMBER_COLORS);
        }
    }

    // Flames that fill a circle on the floor: white-hot in the middle, and red at the edge.
    // A bigger circle needs more of them.
    public void addFlames(double x, double y, double radius, double dt) {
        flamesLeft += radius * radius / 6 * dt; // about 900 per second in the normal circle of the breath
        while (flamesLeft >= 1) {
            flamesLeft--;
            addFlame(x, y, radius, random(0.25, 0.5));
            if (Math.random() < 0.06)
                addEmbers(x, y, radius * 1.5, radius, 1);
            if (Math.random() < 0.03)
                addSmoke(x + random(-radius, radius) * 0.6, y - radius * 0.5);
        }
    }

    // One flame somewhere in the circle. It rises and gets smaller.
    private void addFlame(double x, double y, double radius, double lifeTime) {
        double angle = random(0, 2 * Math.PI);
        double way = Math.sqrt(Math.random()); // from 0 to 1, the same number of flames everywhere
        Color[] colors = way < 0.45 ? HOT_COLORS : way < 0.8 ? WARM_COLORS : COLD_COLORS;
        add(x + Math.cos(angle) * way * radius * 0.92, y + Math.sin(angle) * way * radius * 0.92,
                -Math.PI / 2 + random(-0.3, 0.3), random(20, 60), lifeTime, way < 0.8 ? 4 : 3, colors);
        particles.getLast().isOnTop = way < 0.45;
    }

    // The Dragon's burst hits the floor: a white flash, a ring of fire that grows to the edge of the circle,
    // sparks that fly out of it, flames that burn for a moment, and smoke
    public void addFireBlast(double x, double y, double radius) {
        final int COUNT = 60;
        final double GROW_TIME = 0.3; // seconds
        for (int i = 0; i < COUNT; i++) {
            double angle = 2 * Math.PI * i / COUNT;
            add(x, y, angle, radius / GROW_TIME * random(0.9, 1), GROW_TIME, 3, CORE_COLORS);
            particles.getLast().isGrowing = true;
            particles.getLast().isOnTop = true;
            add(x, y, angle, radius / GROW_TIME * random(0.5, 0.85), GROW_TIME * 1.1, 4, OUTER_COLORS);
            particles.getLast().isGrowing = true;

            addFlame(x, y, radius, random(0.4, 0.9));
            add(x, y, random(0, 2 * Math.PI), random(150, 420), random(0.25, 0.55), 1 + i % 2, EMBER_COLORS);
            if (i % 4 == 0) {
                add(x + random(-radius, radius) / 2, y + random(-radius, radius) / 2, 0, 0, 0.12, 8, FLASH_COLORS);
                particles.getLast().isOnTop = true;
                addSmoke(x + random(-radius, radius) * 0.7, y + random(-radius, radius) * 0.5);
            }
        }
        addEmbers(x, y, radius * 2, radius, 30);
    }

    // Glowing sparks that rise from a place this wide and high
    public void addEmbers(double x, double y, double width, double height, int count) {
        for (int i = 0; i < count; i++) {
            add(x + random(-width, width) / 2, y + random(-height, height) / 2, random(-2, -1.1), random(20, 80),
                    random(0.5, 1.1), 1 + i % 2, EMBER_COLORS);
        }
    }

    // Embers that fly to this place from all around
    public void addEmbersInto(double x, double y, int count) {
        for (int i = 0; i < count; i++) {
            double angle = random(0, 2 * Math.PI);
            double distance = random(80, 160);
            double flyTime = random(0.25, 0.45);
            add(x + Math.cos(angle) * distance, y + Math.sin(angle) * distance, angle + Math.PI, distance / flyTime,
                    flyTime, 2 + i % 2, EMBER_COLORS);
        }
    }

    // Small pieces of ice that fly into the sword of the Frostfire Knight from all around
    public void addIceInto(double x, double y, int count) {
        for (int i = 0; i < count; i++) {
            double angle = random(0, 2 * Math.PI);
            double distance = random(60, 130);
            double flyTime = random(0.25, 0.5);
            add(x + Math.cos(angle) * distance, y + Math.sin(angle) * distance, angle + Math.PI, distance / flyTime,
                    flyTime, 1 + i % 2, ICE_COLORS);
        }
    }

    // The Frostfire Knight slams the floor: a bright flash, a wave that runs out to this size, and dust behind it
    public void addShockWave(double x, double y, double radius) {
        final double TIME = 0.24; // seconds
        for (int i = 0; i < 50; i++) { // the flash: a round one
            double angle = random(0, 2 * Math.PI);
            double distance = Math.sqrt(Math.random()) * 36;
            add(x + Math.cos(angle) * distance, y + Math.sin(angle) * distance, 0, 0, random(0.06, 0.14), 4,
                    FLASH_ICE_COLORS);
            particles.getLast().isOnTop = true;
        }
        final int COUNT = 130;
        for (int i = 0; i < COUNT; i++) {
            double angle = 2 * Math.PI * i / COUNT;
            add(x, y, angle, radius / TIME, TIME, 2, RING_COLORS); // the white edge
            particles.getLast().isGrowing = true;
            particles.getLast().isOnTop = true;
            for (int k = 0; k < 2; k++) // the wave behind it gets thinner to the inside
                add(x, y, angle + random(-0.03, 0.03), radius / TIME * (1 - 0.4 * Math.random() * Math.random()),
                        TIME * random(0.9, 1.25), 3, WAVE_COLORS);
            add(x, y, angle, random(200, 520), random(0.25, 0.5), 1 + i % 2, ICE_COLORS); // sparks
            if (i % 2 == 0)
                addDust(x, y, angle, radius * random(0.5, 1), TIME / radius);
        }
    }

    // The same wave, but flat on the floor, for the movie scene of the knight: there we see it from very close
    public void addFloorWave(double x, double y, double radius) {
        final double FLAT = 0.36;
        int first = particles.size();
        addShockWave(x, y, radius);
        for (int i = first; i < particles.size(); i++) {
            Particle particle = particles.get(i);
            particle.y = y + (particle.y - y) * FLAT;
            particle.speedY *= FLAT;
        }
    }

    // One cloud of dust. It appears when the wave gets there. secondsPerPixel: how fast the wave is
    private void addDust(double x, double y, double angle, double distance, double secondsPerPixel) {
        add(x + Math.cos(angle) * distance, y + Math.sin(angle) * distance, angle, random(20, 90), random(0.4, 0.9),
                2 + (int) (Math.random() * 2), DUST_COLORS);
        particles.getLast().age = -distance * secondsPerPixel; // below 0: it still waits
    }

    // The floor breaks: cracks with blue light in them run to all sides. With a stretch above 0,
    // the cracks in the direction of this angle are longer, and the ones behind are shorter.
    // hasFire: blue fire shoots up out of them.
    public void addCracks(double x, double y, double length, double angle, double stretch, boolean hasFire) {
        final int COUNT = 11;
        for (int i = 0; i < COUNT; i++) {
            double direction = angle + 2 * Math.PI * (i + random(-0.3, 0.3)) / COUNT;
            double crackLength = length * random(0.6, 1) * (1 + stretch * Math.cos(direction - angle));
            addCrack(x, y, direction, crackLength, hasFire);
        }
    }

    // One crack. It runs in this direction, but it isn't straight, and a long one has small cracks at its sides.
    public void addCrack(double x, double y, double angle, double length, boolean hasFire) {
        double turn = 0;
        for (double way = 0; way < length; way += PIXEL) {
            if (Math.random() < 0.25)
                turn = random(-0.8, 0.8);
            x += Math.cos(angle + turn) * PIXEL;
            y += Math.sin(angle + turn) * PIXEL;
            addCrackPart(x, y, way < length * 0.6 ? 2 : 1);
            if (length > 60 && way > length / 4 && Math.random() < 0.04)
                addCrack(x, y, angle + random(-1.2, 1.2), length / 3, hasFire);
            if (hasFire && Math.random() < 0.07)
                addFountain(x, y);
        }
    }

    // One square of a crack: a dark hole of this size, and a thin blue light in it. Wide cracks have a wider light.
    // The light cools down first, then the hole closes.
    public void addCrackPart(double x, double y, int size) {
        add(x, y, 0, 0, random(2, 2.6), size, HOLE_COLORS);
        add(x, y, 0, 0, random(1.3, 1.8), (size + 1) / 2, ICE_COLORS);
        particles.getLast().isOnTop = true;
    }

    // Blue fire that shoots up out of a crack, when the spikes of ice break: one thin, tall jet.
    // The flames come one after the other. They get colder and smaller on their way up.
    private void addFountain(double x, double y) {
        final int COUNT = 18;
        double start = random(0.35, 0.6); // seconds
        double speed = random(150, 260); // pixels per second
        for (int i = 0; i < COUNT; i++) {
            double angle = -Math.PI / 2 + random(-0.06, 0.06); // up
            add(x + random(-3, 3), y, angle, speed * random(0.8, 1), random(0.25, 0.36), 3, ICE_COLORS);
            particles.getLast().age = -start - i * 0.022; // below 0: it still waits
            particles.getLast().isOnTop = true;
        }
    }

    // Small stones jump out of the broken floor and fall down again
    public void addStones(double x, double y, int count) {
        final double GRAVITY = 650;
        for (int i = 0; i < count; i++) {
            double speed = random(120, 270);
            double flyTime = 2 * speed / GRAVITY; // then it is back on the floor
            add(x + random(-80, 80), y + random(-28, 28), -Math.PI / 2 + random(-0.35, 0.35), speed, flyTime, 1 + i % 2,
                    STONE_COLORS);
            particles.getLast().gravity = GRAVITY;
        }
    }

    // The Dragon breathes fire to the sky: a wide column, and sparks that rain down around it
    public void addFireColumn(double x, double y, double dt) {
        columnLeft += 260 * dt;
        while (columnLeft >= 1) {
            columnLeft--;
            add(x + random(-5, 5), y, -Math.PI / 2 + random(-0.17, 0.17), random(380, 680), random(0.35, 0.6), 5,
                    COLUMN_COLORS);
            particles.getLast().isGrowing = true;
            if (Math.random() < 0.2)
                add(x + random(-170, 170), y - random(40, 130), Math.PI / 2, random(70, 170), random(0.5, 1), 2,
                        EMBER_COLORS);
        }
    }

    // A ring of fire that races over the floor. It is only for the looks.
    public void addFireRing(double x, double y) {
        final int COUNT = 120;
        for (int i = 0; i < COUNT; i++) {
            double angle = 2 * Math.PI * i / COUNT;
            add(x, y, angle, random(430, 470), 0.8, 4, STREAM_COLORS);
            add(x, y, angle, random(300, 430), random(0.5, 0.9), 4, COLD_COLORS);
        }
    }

    // Sparks that fly off in this direction
    public void addSparks(double x, double y, double angle, int count) {
        for (int i = 0; i < count; i++) {
            add(x + random(-16, 16), y + random(-16, 16), angle + random(-0.5, 0.5), random(80, 320), random(0.25, 0.6),
                    1 + i % 2, EMBER_COLORS);
        }
    }

    // The Dragon's tail hits the hero: squares fly away in all directions
    public void addHit(double x, double y, boolean isFire) {
        final int COUNT = 24;
        for (int i = 0; i < COUNT; i++) {
            add(x, y, 2 * Math.PI * i / COUNT, random(90, 250), random(0.2, 0.4), 1 + i % 3,
                    isFire ? EMBER_COLORS : HIT_COLORS);
        }
    }

    // The Frostfire Knight's sword hits the hero: small blue sparks fly away from a ring around the hero
    public void addIceHit(double x, double y) {
        addIceBurst(x, y, 0);
    }

    // The same for a slash that breaks on a wall. power: from 0 to 1, for a fast slash more ice flies further away.
    public void addIceBurst(double x, double y, double power) {
        final double RING = 18; // pixels from the middle
        int count = (int) (22 + 50 * power);
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            add(x + Math.cos(angle) * RING, y + Math.sin(angle) * RING, angle, random(90, 260 + 300 * power),
                    random(0.2, 0.45 + 0.25 * power), 1 + i % 2, ICE_COLORS);
        }
    }

    // The crystal copy of the Frostfire Knight bursts (see IceCopy): tiny pieces of ice fly in this direction
    public void addIceSparks(double x, double y, double angle) {
        for (int i = 0; i < 34; i++)
            add(x + random(-22, 22), y + random(-45, 40), angle + random(-1.2, 1.2), random(90, 430),
                    random(0.2, 0.55), 1, ICE_COLORS);
    }

    // The Frostfire Knight's foot hits the floor: blue sparks fly away, and his footprint burns for a moment
    public void addFootprint(double x, double y) {
        for (int i = 0; i < 16; i++)
            addBlueFlame(x + random(-9, 9), y, false);
        for (int i = 0; i < 6; i++)
            add(x, y, random(-Math.PI, 0), random(40, 110), random(0.15, 0.3), 1, ICE_COLORS);
    }

    // One small blue flame on the floor, for the steps and the sword of the Frostfire Knight. A hot one starts white.
    public void addBlueFlame(double x, double y, boolean isHot) {
        add(x + random(-3, 3), y + random(-4, 4), -Math.PI / 2, random(1, 10), random(0.8, 1.7),
                Math.random() < 0.5 ? 1 : 2, isHot ? ICE_COLORS : FOOTPRINT_COLORS);
    }

    // Blue flames that blow over the floor in this direction, about 100 per second
    public void addBlueWind(double x, double y, double angle, double dt) {
        if (Math.random() < 50 * dt) {
            for (int size = 1; size <= 2; size++)
                add(x + random(-6, 6), y + random(-4, 4), angle + random(-0.3, 0.3), random(70, 230), random(0.25, 0.6),
                        size, ICE_COLORS);
        }
    }

    // One small cloud that rises
    public void addSmoke(double x, double y) {
        add(x, y, random(-1.9, -1.2), random(25, 55), random(0.4, 0.8), 3, SMOKE_COLORS);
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
            if (particle.age < 0)
                continue; // it still waits
            particle.speedY += particle.gravity * dt;
            particle.x += particle.speedX * dt;
            particle.y += particle.speedY * dt;
        }
        particles.removeIf(particle -> particle.age >= particle.lifeTime);

        draw(gc, false);
        draw(gc, true);
    }

    private void draw(GraphicsContext gc, boolean isOnTop) {
        for (Particle particle : particles) {
            if (particle.isOnTop != isOnTop || particle.age < 0)
                continue;
            // The fire gets colder and smaller: white, yellow, orange, red
            double progress = particle.age / particle.lifeTime; // from 0 to 1
            gc.setFill(particle.colors[(int) (progress * particle.colors.length)]);
            double scale = particle.isGrowing ? 0.5 + progress : 1 - progress;
            double size = PIXEL * Math.ceil(particle.size * scale);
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
