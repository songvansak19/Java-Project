package com.arena.ui.effect;

import com.arena.ui.BattleView;
import com.arena.ui.monster.MonsterEntity;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

// A movie scene: everything else stands still (see BattleView). It gets dark, black bars appear,
// the camera flies to a boss, and at the end it flies back to the hero. The Space key skips the scene.
// DragonRage and KnightEntrance extend this class, and say what happens in their scene.
public abstract class MovieScene {
    private final double FLY_TIME = 1; // seconds until the camera is at the boss

    private final MonsterEntity boss;
    private final double back; // at this time the camera flies back
    private final double end; // now it is at the hero again, and the scene is over

    protected BattleView battleView;
    protected double time = 0; // seconds since the scene started
    private double lastTime = 0; // one picture earlier
    protected boolean isSkipped = false;
    private boolean isActive = false;

    // The camera
    protected double closeness = 0; // where it is: 0 at the hero, 1 at the boss
    private double backFrom = 1; // where it was before it flew back
    private double cameraX, cameraY; // where it looked before the scene
    private double zoom; // at the boss
    protected double wantedZoom; // it gets there quickly, but not at once
    private double lookUp; // pixels above the middle of the boss
    protected double wantedLookUp;

    protected double flash = 0; // light on the whole screen, from 0 to 1
    private final Rectangle darkness = new Rectangle(-1000, -1000, 3000, 3000); // bigger than the screen

    // zoom, lookUp: how the camera sees the boss at first
    protected MovieScene(MonsterEntity boss, double back, double end, double zoom, double lookUp) {
        this.boss = boss;
        this.back = back;
        this.end = end;
        this.zoom = zoom;
        this.lookUp = lookUp;
        wantedZoom = zoom;
        wantedLookUp = lookUp;
        darkness.setFill(Color.web("#08040a"));
        darkness.setVisible(false);
        darkness.setViewOrder(BattleView.DARKNESS);
    }

    public void start(BattleView battleView) {
        this.battleView = battleView;
        isActive = true;
        cameraX = battleView.getCameraX();
        cameraY = battleView.getCameraY();
        darkness.setOpacity(0);
        darkness.setVisible(true);
    }

    public void update(double dt) {
        lastTime = time;
        time += dt;
        play(dt);
        moveCamera(dt);
        if (time >= end)
            stop();
    }

    // What happens in the scene, called for every picture
    protected abstract void play(double dt);

    // The Space key: fly back at once
    public void skip() {
        if (time >= back)
            return;
        jumpToEnd();
        flash = 0;
        isSkipped = true;
        backFrom = closeness;
        time = back;
    }

    // Everything must look as if the scene was over
    protected abstract void jumpToEnd();

    protected void stop() {
        isActive = false;
        darkness.setVisible(false);
    }

    // True in the one picture when this moment comes
    protected boolean isNow(double moment) {
        return lastTime < moment && time >= moment;
    }

    private void moveCamera(double dt) {
        zoom += (wantedZoom - zoom) * Math.min(12 * dt, 1);
        lookUp += (wantedLookUp - lookUp) * Math.min(12 * dt, 1);
        if (time < FLY_TIME)
            closeness = smooth(time / FLY_TIME);
        else if (time < back)
            closeness = 1;
        else
            closeness = backFrom * (1 - smooth(Math.min((time - back) / (end - back), 1)));

        battleView.lookAt(cameraX + (boss.getCenterX() - cameraX) * closeness,
                cameraY + (boss.getCenterY() - lookUp - cameraY) * closeness, 1 + (zoom - 1) * closeness);
        battleView.showMovieBars(closeness, flash);
    }

    // From 0 to 1: slow at the start and at the end
    protected double smooth(double part) {
        return part * part * (3 - 2 * part);
    }

    // amount: from 0 to 1. At the hero it is always bright.
    protected void setDarkness(double amount) {
        darkness.setOpacity(closeness * amount);
    }

    public boolean isActive() {
        return isActive;
    }

    protected Rectangle getDarkness() {
        return darkness;
    }

    // The color of the flash on the whole screen
    public String getFlashColor() {
        return "#fff6dc"; // warm white
    }
}
