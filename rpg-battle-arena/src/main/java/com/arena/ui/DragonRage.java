package com.arena.ui;

import java.util.List;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

// The movie scene when the Dragon gets angry. Everything else stands still (see BattleView).
// The camera flies to the Dragon -> it wraps its wings around itself -> its chest beats like a heart
// -> it rips the wings open and roars -> the camera flies back.
// After the scene: a weak glow, embers in the whole arena and a burnt floor.
public class DragonRage {
    // Seconds since the scene started
    private final double WRAP = 0.7;
    private final double[] BEATS = { 1.3, 1.72, 2.05, 2.3 }; // faster and faster
    private final double HOLD = 2.5;
    private final double ROAR = 2.7;
    private final double BACK = 3.5;
    private final double END = 4;

    private final double ZOOM = 1.8;
    private final double DARKNESS = 0.8; // from 0 to 1
    private final double BEAT_TIME = 0.14; // how long the bright picture of a beat stays
    private final double REACH = 110; // the roar pushes a hero who is closer than this
    private final double PUSH = 100;

    private double time = 0;
    private double closeness = 0; // where the camera is: 0 at the hero, 1 at the Dragon
    private double backFrom = 1; // where it was before it flew back
    private double cameraX, cameraY; // where it looked before the scene
    private double light = 0; // from 0 to 1
    private double flash = 0;
    private boolean hasRoared = false;
    private boolean isActive = false;

    private Rectangle darkness;
    private DragonGlow glow = new DragonGlow();
    private BurntFloor burntFloor = new BurntFloor();
    private DragonEntity dragon;
    private BattleView battleView;

    public DragonRage(DragonEntity dragon) {
        this.dragon = dragon;
        darkness = new Rectangle(-1000, -1000, 3000, 3000); // bigger than the screen
        darkness.setFill(Color.web("#08040a"));
        darkness.setVisible(false);
    }

    public void start(BattleView battleView) {
        this.battleView = battleView;
        isActive = true;
        cameraX = battleView.getCameraX();
        cameraY = battleView.getCameraY();
        darkness.setOpacity(0);
        darkness.setVisible(true);
        // From back to front: everyone else, the darkness, the light and the fire on the floor, the Dragon
        for (Node node : List.of(darkness, glow.getCanvas(), battleView.getFloorFire().getCanvas())) {
            node.setViewOrder(BattleView.DARKNESS);
        }
        dragon.startMovie();
    }

    // The Space key: fly back at once
    public void skip() {
        if (time >= BACK)
            return;
        if (!hasRoared)
            roar();
        flash = 0;
        backFrom = closeness;
        time = BACK;
    }

    public void update(double dt) {
        double lastTime = time;
        time += dt;
        for (int i = 0; i < BEATS.length; i++) {
            if (lastTime < BEATS[i] && time >= BEATS[i])
                beat(i);
        }
        if (time >= ROAR && !hasRoared)
            roar();
        if (time >= ROAR && time < BACK)
            battleView.shakeScreen(4, 0.1); // again and again

        showDragon(dt);
        updateLight(dt);
        burntFloor.update(dt);
        moveCamera();
        if (time >= END)
            stop();
    }

    // number: 0 to 3. Each beat is stronger than the last one.
    private void beat(int number) {
        light = 0.4 + 0.2 * number;
        battleView.shakeScreen(2 + number, 0.2);
        battleView.getDragonFire().addEmbersInto(dragon.getCenterX(), dragon.getCenterY(), 10 + 8 * number);
    }

    private void roar() {
        hasRoared = true;
        dragon.becomeAngry();
        light = 1;
        flash = 1;
        double x = dragon.getCenterX();
        double y = dragon.getCenterY() + 20; // at its feet
        burntFloor.start(x, y);
        battleView.shakeScreen(12, 0.7);
        battleView.getFloorFire().addFireRing(x, y);
        battleView.getDragonFire().addEmbers(x, y - 30, 180, 90, 70);
    }

    private void showDragon(double dt) {
        if (time < WRAP && !hasRoared)
            dragon.turnToPlayer(dt);
        else if (time < ROAR)
            dragon.showMoviePicture(getPicture());
        else if (time < ROAR + 0.16)
            dragon.showMoviePicture(time < ROAR + 0.06 ? 12 : 13); // the wings open
        else if (time < BACK)
            dragon.showMoviePicture(14 + (int) (time / 0.08) % 3); // it roars, its chest is bright
        else
            dragon.showRoarPicture(1 + (int) (time / 0.08) % 3);
    }

    // Which of the first 12 "Rage" pictures to show before the roar
    private int getPicture() {
        if (time < BEATS[0])
            return (int) ((time - WRAP) / (BEATS[0] - WRAP) * 4); // 0 to 3: it wraps its wings around itself
        if (time >= HOLD)
            return 11;
        int number = 0; // of the last beat
        while (number < BEATS.length - 1 && time >= BEATS[number + 1]) {
            number++;
        }
        boolean isBright = time < BEATS[number] + BEAT_TIME;
        return isBright ? 4 + 2 * number : Math.min(5 + 2 * number, 9);
    }

    private void updateLight(double dt) {
        flash = Math.max(flash - dt / 0.25, 0);
        if (time >= ROAR && time < BACK)
            light = 0.9 + 0.1 * Math.sin(time * 60); // flickers about 10 times per second
        else
            light = Math.max(light - light * 4 * dt, 0.1); // fades out after each beat
        glow.show(dragon.getCenterX(), dragon.getCenterY() + 20, light);
        darkness.setOpacity(closeness * (time >= ROAR ? DARKNESS * 0.55 : DARKNESS));
    }

    private void moveCamera() {
        if (time < WRAP)
            closeness = smooth(time / WRAP);
        else if (time < BACK)
            closeness = 1;
        else
            closeness = backFrom * (1 - smooth(Math.min((time - BACK) / (END - BACK), 1)));

        battleView.lookAt(cameraX + (dragon.getCenterX() - cameraX) * closeness,
                cameraY + (dragon.getCenterY() - 15 - cameraY) * closeness, 1 + (ZOOM - 1) * closeness);
        battleView.showMovieBars(closeness, flash);
    }

    // From 0 to 1: slow at the start and at the end
    private double smooth(double part) {
        return part * part * (3 - 2 * part);
    }

    private void stop() {
        isActive = false;
        darkness.setVisible(false);
        glow.getCanvas().setViewOrder(0); // back to the floor
        battleView.getFloorFire().getCanvas().setViewOrder(0);
        dragon.pushCloseHero(battleView, REACH, PUSH);
    }

    public boolean isActive() {
        return isActive;
    }

    // Called every frame after the scene, while the Dragon is alive
    public void updateAfter(double dt) {
        time += dt;
        burntFloor.update(dt);
        glow.show(dragon.getCenterX(), dragon.getCenterY() + 20, 0.3 + 0.08 * Math.sin(time * 4)); // beats slowly
        if (Math.random() < 12 * dt) // about 12 embers per second, anywhere on the map
            battleView.getFireParticles().addEmbers(battleView.getMapWidth() / 2, battleView.getMapHeight() / 2,
                    battleView.getMapWidth(), battleView.getMapHeight(), 1);
    }

    public void hideGlow() {
        glow.show(0, 0, 0);
    }

    // Everything that it draws on the floor, from back to front
    public List<Node> getNodes() {
        return List.of(burntFloor.getGroup(), darkness, glow.getCanvas());
    }
}
