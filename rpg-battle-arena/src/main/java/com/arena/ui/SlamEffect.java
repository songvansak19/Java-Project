package com.arena.ui;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;

// Everything on the floor for the Warrior's ground slam:
// first a circle that shows the reach, then a shockwave, cracks and flying stones
public class SlamEffect {
    private final double WAVE_TIME = 0.35; // seconds
    private final double CRACK_TIME = 1;
    private final double STONE_TIME = 0.5;
    private final int CRACK_COUNT = 9;
    private final int STONE_COUNT = 24;

    private final double radius;
    private boolean isShowingReach = false;
    private double time = CRACK_TIME; // seconds since the Warrior landed

    private Circle circle = new Circle();
    private Group cracks = new Group();
    private Group stones = new Group();
    private Group group = new Group(cracks, circle, stones); // its 0, 0 is the middle of the slam

    public SlamEffect(double radius) {
        this.radius = radius;
        circle.setStroke(Color.web("#ffd15c"));
        group.setVisible(false);
    }

    // A faint circle while the Warrior is in the air
    public void showReach(double x, double y) {
        isShowingReach = true;
        cracks.getChildren().clear();
        stones.getChildren().clear();
        group.setLayoutX(x);
        group.setLayoutY(y);
        group.setVisible(true);

        circle.setRadius(radius);
        circle.setFill(Color.web("#ffd15c", 0.25));
        circle.setStrokeWidth(2);
        circle.setOpacity(0.5);
        circle.setVisible(true);
    }

    // The slam was stopped in the air. Does nothing after the landing.
    public void cancel() {
        if (isShowingReach) {
            isShowingReach = false;
            group.setVisible(false);
        }
    }

    // The Warrior hits the ground
    public void start() {
        isShowingReach = false;
        time = 0;
        circle.setStrokeWidth(8);
        for (int i = 0; i < CRACK_COUNT; i++) {
            addCrack(2 * Math.PI * i / CRACK_COUNT);
        }
        for (int i = 0; i < STONE_COUNT; i++) {
            addStone(2 * Math.PI * i / STONE_COUNT);
        }
    }

    // A zigzag line from the middle to the outside
    private void addCrack(double angle) {
        Polyline crack = new Polyline();
        double length = radius * random(0.6, 0.95);
        for (double distance = 15; distance < length; distance += 14) {
            double pointAngle = angle + random(-0.18, 0.18);
            crack.getPoints().addAll(Math.cos(pointAngle) * distance, Math.sin(pointAngle) * distance);
        }
        crack.setStroke(Color.web("#140b16"));
        crack.setStrokeWidth(random(3, 5));
        cracks.getChildren().add(crack);
    }

    // A small square that flies to the outside (see update)
    private void addStone(double angle) {
        double size = random(3, 8);
        Rectangle stone = new Rectangle(size, size, Color.web(Math.random() < 0.5 ? "#8a6355" : "#b9a08f"));
        double distance = radius * random(0.5, 1.1);
        stone.setUserData(new double[] { Math.cos(angle) * distance, Math.sin(angle) * distance }); // where it lands
        stones.getChildren().add(stone);
    }

    public void update(double dt) {
        if (isShowingReach || time >= CRACK_TIME)
            return;

        time += dt;
        if (time >= CRACK_TIME) {
            group.setVisible(false);
            return;
        }

        // The wave grows to the full size and fades away
        double wave = Math.min(time / WAVE_TIME, 1); // from 0 to 1
        circle.setRadius(radius * wave);
        circle.setOpacity(1 - wave * 0.8);
        circle.setVisible(wave < 1);

        // The stones start fast and slow down
        double fly = Math.min(time / STONE_TIME, 1);
        double way = 1 - (1 - fly) * (1 - fly);
        for (var stone : stones.getChildren()) {
            double[] end = (double[]) stone.getUserData();
            stone.setTranslateX(end[0] * way);
            stone.setTranslateY(end[1] * way - Math.sin(fly * Math.PI) * 25); // up and down again
        }

        double fade = 1 - time / CRACK_TIME;
        cracks.setOpacity(fade);
        stones.setOpacity(fade);
    }

    private double random(double min, double max) {
        return min + Math.random() * (max - min);
    }

    public Group getGroup() {
        return group;
    }
}
