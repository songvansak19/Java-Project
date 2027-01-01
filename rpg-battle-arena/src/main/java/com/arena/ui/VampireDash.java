package com.arena.ui;

import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;

// The Vampire's special skill: wait -> pause and aim -> dash
public class VampireDash {
    private final double FIRST_WAIT = 3; // seconds
    private final double WAIT = 5;
    private final double PAUSE = 1;
    private final double LOCK_TIME = 0.3; // stops aiming this long before the dash
    private final double START_RANGE = 300; // pixels
    private final double MAX_LENGTH = 350;
    private final double SPEED = 600; // pixels per second

    private double waitTime = FIRST_WAIT;
    private double pauseTime = 0;
    private double angle = 0;
    private double distanceLeft = 0; // how far it can still dash
    private boolean isPausing = false;
    private boolean isDashing = false;

    // Red line on the floor that shows where the dash will go
    private Line warningLine = new Line();

    public VampireDash() {
        warningLine.setStroke(Color.RED);
        warningLine.setStrokeWidth(40); // as wide as the Vampire
        warningLine.setStrokeLineCap(StrokeLineCap.ROUND);
        warningLine.setOpacity(0.2);
        warningLine.setVisible(false);
    }

    public void updateWait(double dt) {
        waitTime -= dt;
    }

    // Ready when the hero is near and no wall is in between
    public boolean canStart(MonsterEntity vampire, BattleView battleView) {
        double distance = getHeroDistance(vampire, battleView);
        if (waitTime > 0 || distance > START_RANGE)
            return false;
        aim(vampire, battleView);
        return distanceLeft >= distance;
    }

    public void start() {
        isPausing = true;
        pauseTime = PAUSE;
        warningLine.setVisible(true);
    }

    public void stop() {
        isPausing = false;
        isDashing = false;
        waitTime = WAIT;
        warningLine.setVisible(false);
    }

    public void update(double dt, MonsterEntity vampire, BattleView battleView) {
        if (isPausing) {
            if (pauseTime > LOCK_TIME)
                aim(vampire, battleView);
            pauseTime -= dt;
            if (pauseTime <= 0) {
                isPausing = false;
                isDashing = true;
                warningLine.setVisible(false);
            }
        } else if (isDashing) {
            double step = Math.min(SPEED * dt, distanceLeft);
            distanceLeft -= step;
            vampire.moveTo(vampire.getX() + Math.cos(angle) * step, vampire.getY() + Math.sin(angle) * step);

            if (vampire.isTouchingHero(battleView)) {
                vampire.hitHeroWithDash(battleView);
                stop();
            } else if (distanceLeft <= 0) {
                stop();
            }
        }
    }

    // Point at the hero and measure how far the dash can go before a wall
    private void aim(MonsterEntity vampire, BattleView battleView) {
        double x = vampire.getX();
        double y = vampire.getY();
        angle = Math.atan2(battleView.getImageView().getLayoutY() - y, battleView.getImageView().getLayoutX() - x);

        final double STEP = 5;
        distanceLeft = 0;
        while (distanceLeft < MAX_LENGTH && !battleView.hitsWall(x + Math.cos(angle) * (distanceLeft + STEP),
                y + Math.sin(angle) * (distanceLeft + STEP))) {
            distanceLeft += STEP;
        }

        // The middle of the Vampire is 100 pixels from its corner
        warningLine.setStartX(x + 100);
        warningLine.setStartY(y + 100);
        warningLine.setEndX(x + 100 + Math.cos(angle) * distanceLeft);
        warningLine.setEndY(y + 100 + Math.sin(angle) * distanceLeft);
    }

    private double getHeroDistance(MonsterEntity vampire, BattleView battleView) {
        return Math.hypot(battleView.getImageView().getLayoutX() - vampire.getX(),
                battleView.getImageView().getLayoutY() - vampire.getY());
    }

    // True while pausing or dashing
    public boolean isActive() {
        return isPausing || isDashing;
    }

    public boolean isPausing() {
        return isPausing;
    }

    public boolean isFacingLeft() {
        return Math.cos(angle) < 0;
    }

    public Line getWarningLine() {
        return warningLine;
    }
}
