package com.arena.ui.dragon;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// What the Dragon's tail does to the air, drawn on the floor inside the red circle.
// Every square remembers how hot it is, from 0 to 1. The tail makes the squares hot that it passes,
// and they all cool down by themselves. So a fast tail has a long trail, and the trail fades out.
// Normal: sharp white streaks, one for each ring around the Dragon. Angry: flickering fire.
// Before the spin, three thin lines of wind turn faster and faster, and meet at the tail.
public class TailTrail {
    private final double PIXEL = 4; // made of squares of this size
    private final double INNER_RADIUS = 50; // the trail starts here and ends at the red circle
    private final double COOL_TIME = 0.28; // seconds from hot to cold
    private final double POINT = 40; // degrees: the inside follows this far behind, so the trail is pointed
    private final double FLICKER_TIME = 0.06; // seconds

    private final double[] WIND_RADIUS = { 68, 88, 106 }; // one line for each
    private final double WIND_LENGTH = 75; // degrees
    private final double WIND_TURNS = 1.25;

    // From hot to cold
    private final Color[] COLORS = { Color.web("#ffffff", 0.95), Color.web("#fff6dc", 0.9), Color.web("#e6d6b8", 0.7),
            Color.web("#a99a9e", 0.5), Color.web("#7a6a78", 0.35) };
    private final Color[] FIRE_COLORS = { Color.web("#ffffff", 0.95), Color.web("#fee761", 0.95),
            Color.web("#feae34", 0.9), Color.web("#f77622", 0.85), Color.web("#b5311c", 0.75),
            Color.web("#5a1c24", 0.55) };

    private final double radius;
    private final double middle; // the middle of the circle on the canvas
    private final Canvas canvas;

    private final int count; // squares in a row
    private final double[][] heat;
    private final double[][] coolTime; // seconds
    private final double[][] noise; // from -1 to 1: makes the borders between the colors ragged
    private final double[] streaks; // for each ring, how long its streak is: from 0 (a gap) to 1
    private final double[] late; // for each ring, how far its streak starts behind the tail, in degrees
    private boolean isFire = false;
    private int way = 1; // 1 if the tail turns clockwise, -1 if not
    private double flickerLeft = 0;

    public TailTrail(double radius) {
        this.radius = radius;
        middle = Math.round(radius / PIXEL) * PIXEL + 2 * PIXEL;
        canvas = new Canvas(middle * 2, middle * 2);
        canvas.setVisible(false);

        count = (int) (middle * 2 / PIXEL);
        heat = new double[count][count];
        coolTime = new double[count][count];
        noise = new double[count][count];
        streaks = new double[(int) ((radius - INNER_RADIUS) / PIXEL) + 1];
        late = new double[streaks.length];
    }

    // x, y: the middle of the Dragon. way: see above.
    public void start(double x, double y, int way, boolean isFire) {
        this.way = way;
        this.isFire = isFire;
        canvas.setLayoutX(Math.round(x - middle));
        canvas.setLayoutY(Math.round(y - middle));
        canvas.setVisible(true);
        coolAll();
        makeNoise();
        makeStreaks();
    }

    // The two rings at the red circle are always strong and right at the tail.
    // The others are random, and shorter to the inside. Most third rings are a gap.
    private void makeStreaks() {
        int last = streaks.length - 1;
        for (int ring = 0; ring <= last; ring++) {
            double part = (double) ring / last; // from 0 inside to 1 outside
            boolean isGap = ring % 3 == 0 && Math.random() < 0.8;
            streaks[ring] = isGap ? 0 : part * (0.4 + 0.6 * Math.random());
            late[ring] = POINT * (1 - part) + 25 * Math.random();
            if (ring >= last - 1) {
                streaks[ring] = 1;
                late[ring] = 0;
            }
        }
    }

    public void hide() {
        canvas.setVisible(false);
    }

    private void coolAll() {
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < count; j++) {
                heat[i][j] = 0;
            }
        }
    }

    private void makeNoise() {
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < count; j++) {
                noise[i][j] = Math.random() * 2 - 1;
            }
        }
    }

    // The distance from the middle of the circle to the square i, j
    private double getDistance(int i, int j) {
        return Math.hypot(getPlace(i), getPlace(j));
    }

    private double getPlace(int i) {
        return i * PIXEL - middle;
    }

    // How many degrees something at this angle is already past the square i, j
    private double getBehind(double angle, int i, int j) {
        double squareAngle = Math.toDegrees(Math.atan2(getPlace(j), getPlace(i)));
        return (way * (angle - squareAngle) % 360 + 360) % 360;
    }

    // The wind before the spin. angle: where the tail is, in degrees. progress: from 0 to 1.
    public void addWind(double angle, double progress) {
        coolAll(); // only the new lines
        double left = 1 - progress * progress; // from 1 to 0, slow at first
        double length = WIND_LENGTH * (0.3 + 0.7 * progress);
        for (int line = 0; line < WIND_RADIUS.length; line++) {
            double lineAngle = angle - way * (360 * WIND_TURNS + 120 * line) * left;
            for (int i = 0; i < count; i++) {
                for (int j = 0; j < count; j++) {
                    double behind = getBehind(lineAngle, i, j);
                    if (Math.abs(getDistance(i, j) - WIND_RADIUS[line]) <= PIXEL * 0.6 && behind < length)
                        makeHot(i, j, 1 - behind / length, COOL_TIME);
                }
            }
        }
    }

    // The tail moved to this angle. turned: how many degrees since the last time. speed: from 0 to 1.
    public void addTail(double angle, double turned, double speed) {
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < count; j++) {
                double distance = getDistance(i, j);
                if (distance < INNER_RADIUS || distance > radius)
                    continue;

                double part = (distance - INNER_RADIUS) / (radius - INNER_RADIUS); // from 0 inside to 1 outside
                int ring = (int) (part * (streaks.length - 1));
                double behind = getBehind(angle - way * (isFire ? POINT * (1 - part) : late[ring]), i, j);
                // A slow tail has a thin trail
                if (behind > turned || part + noise[i][j] * 0.1 < 0.65 * (1 - speed))
                    continue;

                double hot = 1 - 0.3 * behind / turned; // the tail was here a moment ago
                // The inside is never as hot
                if (isFire)
                    makeHot(i, j, hot * (0.55 + 0.45 * part), getFlameTime(part));
                else
                    makeHot(i, j, hot * (0.8 + 0.2 * part), COOL_TIME * streaks[ring]);
            }
        }
    }

    // Seconds. All flames are different, and a few of them stay on the floor for longer.
    private double getFlameTime(double part) {
        if (Math.random() < 0.06)
            return 0.45;
        return COOL_TIME * (0.3 + 0.7 * part) * (0.6 + 0.6 * Math.random());
    }

    private void makeHot(int i, int j, double newHeat, double seconds) {
        if (seconds <= 0)
            return; // a gap
        heat[i][j] = newHeat;
        coolTime[i][j] = seconds;
    }

    // Called every frame: cool down and draw
    public void update(double dt) {
        flickerLeft -= dt;
        if (isFire && flickerLeft <= 0) {
            flickerLeft = FLICKER_TIME;
            makeNoise();
        }

        Color[] colors = isFire ? FIRE_COLORS : COLORS;
        double ragged = isFire ? 0.18 : 0.08;
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < count; j++) {
                if (heat[i][j] <= 0)
                    continue;
                double shown = Math.min(heat[i][j] + noise[i][j] * ragged, 1);
                if (shown > 0) {
                    gc.setFill(colors[(int) Math.min((1 - shown) * colors.length, colors.length - 1)]);
                    gc.fillRect(i * PIXEL, j * PIXEL, PIXEL, PIXEL);
                }
                heat[i][j] -= dt / coolTime[i][j];
            }
        }
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
