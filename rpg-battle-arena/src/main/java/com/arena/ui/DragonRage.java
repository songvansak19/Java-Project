package com.arena.ui;

import java.util.List;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

// The movie scene when the Dragon gets angry. Everything else stands still (see BattleView).
// The camera flies to the Dragon -> it wraps its wings around itself -> its chest beats like a heart,
// and glowing cracks open in its skin -> it rips the wings open and roars -> it breathes fire to the sky
// -> the camera flies back.
// After the scene: a weak glow, embers in the whole arena and a burnt floor.
public class DragonRage {
    // Seconds since the scene started
    private final double WRAP = 1;
    private final double[] BEATS = { 2, 2.7, 3.25, 3.7, 4.05 }; // faster and faster
    private final double HOLD = 4.4; // dark and still
    private final double ROAR = 4.7;
    private final double SKY = 5.3; // it breathes fire to the sky
    private final double BACK = 6.2;
    private final double END = 7;

    private final double FIRST_ZOOM = 1.8;
    private final double BEAT_ZOOM = 0.12; // each beat is this much closer
    private final double ROAR_ZOOM = 1.6; // back, to show everything
    private final double DARKNESS = 0.8; // from 0 to 1
    private final double BEAT_TIME = 0.2; // how long the bright picture of a beat stays
    private final double REACH = 110; // the roar pushes a hero who is closer than this
    private final double PUSH = 100;

    private double time = 0;
    private double closeness = 0; // where the camera is: 0 at the hero, 1 at the Dragon
    private double backFrom = 1; // where it was before it flew back
    private double cameraX, cameraY; // where it looked before the scene
    private double zoom = FIRST_ZOOM; // at the Dragon
    private double wantedZoom = FIRST_ZOOM; // it gets there quickly, but not at once
    private double lookUp = 15; // pixels above the middle of the Dragon
    private double wantedLookUp = 15;
    private double light = 0; // from 0 to 1
    private double flash = 0;
    private double rays = 0; // from 0 to 1
    private boolean hasRoared = false;
    private boolean isSkipped = false;
    private boolean isActive = false;

    private Rectangle darkness;
    private DragonGlow glow = new DragonGlow();
    private BurntFloor burntFloor = new BurntFloor();
    private LightRays lightRays = new LightRays();
    private FloatingStones stones = new FloatingStones();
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
        for (Node node : List.of(darkness, glow.getCanvas(), lightRays.getCanvas(), stones.getCanvas(),
                battleView.getFloorFire().getCanvas())) {
            node.setViewOrder(BattleView.DARKNESS);
        }
        stones.start(dragon.getCenterX(), dragon.getCenterY() + 25);
        dragon.startMovie();
    }

    // The Space key: fly back at once
    public void skip() {
        if (time >= BACK)
            return;
        if (!hasRoared)
            roar();
        flash = 0;
        isSkipped = true;
        stones.hide();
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
        if (lastTime < HOLD && time >= HOLD)
            stones.fall();
        if (time >= ROAR && !hasRoared)
            roar();
        if (lastTime < SKY && time >= SKY)
            breatheToTheSky();

        showDragon(dt);
        addFireAndSmoke(dt);
        updateLight(dt);
        stones.update(dt, closeness * (0.5 + 0.5 * light));
        burntFloor.update(dt);
        moveCamera(dt);
        if (time >= END)
            stop();
    }

    // number: 0 to 4. Each beat is stronger than the last one.
    private void beat(int number) {
        light = 0.4 + 0.15 * number;
        wantedZoom = FIRST_ZOOM + BEAT_ZOOM * (number + 1);
        stones.lift(number);
        battleView.shakeScreen(2 + number, 0.2);
        battleView.getDragonFire().addEmbersInto(dragon.getCenterX(), dragon.getCenterY(), 10 + 7 * number);
    }

    private void roar() {
        hasRoared = true;
        dragon.becomeAngry();
        light = 1;
        flash = 1;
        wantedZoom = ROAR_ZOOM;
        wantedLookUp = 40;
        stones.flyAway();
        double x = dragon.getCenterX();
        double y = dragon.getCenterY() + 20; // at its feet
        burntFloor.start(x, y);
        battleView.shakeScreen(12, 0.7);
        battleView.getFloorFire().addFireRing(x, y);
        battleView.getDragonFire().addEmbers(x, y - 30, 180, 90, 70);
    }

    private void breatheToTheSky() {
        flash = 0.5;
        battleView.shakeScreen(8, 0.5);
        battleView.getFloorFire().addFireRing(dragon.getCenterX(), dragon.getCenterY() + 20);
    }

    private void addFireAndSmoke(double dt) {
        if (time >= WRAP && time < HOLD && Math.random() < 16 * dt) // about 16 clouds per second
            battleView.getDragonFire().addSmoke(dragon.getCenterX() + Math.random() * 90 - 45,
                    dragon.getCenterY() - Math.random() * 40);
        if (time >= ROAR && time < BACK)
            battleView.shakeScreen(4, 0.1); // again and again
        if (time >= SKY + 0.1 && time < BACK)
            battleView.getDragonFire().addFireColumn(dragon.getCenterX(), dragon.getCenterY() - 70, dt);
    }

    private void showDragon(double dt) {
        int next = (int) (time / 0.08) % 3; // 0, 1, 2, 0, 1, 2, ...
        if (time < WRAP)
            dragon.turnToPlayer(dt);
        else if (time < ROAR)
            dragon.showMoviePicture(getPicture());
        else if (time < ROAR + 0.16)
            dragon.showMoviePicture(time < ROAR + 0.06 ? 15 : 16); // the wings open
        else if (time < SKY)
            dragon.showMoviePicture(17 + next); // it roars at us
        else if (time < BACK)
            dragon.showMoviePicture(time < SKY + 0.1 ? 20 : 21 + next); // it throws its head up and breathes fire
        else if (time < BACK + 0.1 && !isSkipped)
            dragon.showMoviePicture(20); // the head comes down
        else
            dragon.showRoarPicture(time < BACK + 0.5 ? 1 + next : 0);
    }

    // Which of the first 15 "Rage" pictures to show before the roar
    private int getPicture() {
        if (time < BEATS[0])
            return (int) ((time - WRAP) / (BEATS[0] - WRAP) * 4); // 0 to 3: it wraps its wings around itself
        if (time >= HOLD)
            return 14;
        int number = 0; // of the last beat
        while (number < BEATS.length - 1 && time >= BEATS[number + 1]) {
            number++;
        }
        boolean isBright = time < BEATS[number] + BEAT_TIME;
        return 4 + 2 * number + (isBright ? 0 : 1);
    }

    private void updateLight(double dt) {
        flash = Math.max(flash - dt / 0.25, 0);
        if (time >= ROAR && time < BACK)
            light = 0.9 + 0.1 * Math.sin(time * 60); // flickers about 10 times per second
        else
            light = Math.max(light - light * 4 * dt, 0.1); // fades out after each beat
        glow.show(dragon.getCenterX(), dragon.getCenterY() + 20, light);

        if (time >= ROAR && time < BACK)
            rays = Math.min(rays + dt / 0.2, 1);
        else
            rays = Math.max(rays - dt / 0.5, 0);
        lightRays.show(dragon.getCenterX(), dragon.getCenterY() - 20, rays, dt);
        darkness.setOpacity(closeness * (time >= ROAR ? DARKNESS * 0.55 : DARKNESS));
    }

    private void moveCamera(double dt) {
        zoom += (wantedZoom - zoom) * Math.min(12 * dt, 1);
        lookUp += (wantedLookUp - lookUp) * Math.min(12 * dt, 1);
        if (time < WRAP)
            closeness = smooth(time / WRAP);
        else if (time < BACK)
            closeness = 1;
        else
            closeness = backFrom * (1 - smooth(Math.min((time - BACK) / (END - BACK), 1)));

        battleView.lookAt(cameraX + (dragon.getCenterX() - cameraX) * closeness,
                cameraY + (dragon.getCenterY() - lookUp - cameraY) * closeness, 1 + (zoom - 1) * closeness);
        battleView.showMovieBars(closeness, flash);
    }

    // From 0 to 1: slow at the start and at the end
    private double smooth(double part) {
        return part * part * (3 - 2 * part);
    }

    private void stop() {
        isActive = false;
        darkness.setVisible(false);
        lightRays.show(0, 0, 0, 0);
        stones.hide();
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
        return List.of(burntFloor.getGroup(), darkness, glow.getCanvas(), lightRays.getCanvas(), stones.getCanvas());
    }
}
