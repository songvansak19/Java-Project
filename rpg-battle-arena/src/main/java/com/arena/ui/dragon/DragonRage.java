package com.arena.ui.dragon;

import java.util.List;

import com.arena.ui.BattleView;
import com.arena.ui.effect.FloatingStones;
import com.arena.ui.effect.LightRays;
import com.arena.ui.effect.MovieScene;

import javafx.scene.Node;

// The movie scene when the Dragon gets angry (see MovieScene).
// The camera flies to the Dragon -> it wraps its wings around itself -> its chest beats like a heart,
// and glowing cracks open in its skin -> it rips the wings open and roars -> it breathes fire to the sky
// -> the camera flies back.
// After the scene: a weak glow, embers in the whole arena and a burnt floor.
public class DragonRage extends MovieScene {
    // Seconds since the scene started
    private final double WRAP = 1;
    private final double[] BEATS = { 2, 2.7, 3.25, 3.7, 4.05 }; // faster and faster
    private final double HOLD = 4.4; // dark and still
    private final double ROAR = 4.7;
    private final double SKY = 5.3; // it breathes fire to the sky
    private static final double BACK = 6.2;
    private static final double END = 7;

    private static final double FIRST_ZOOM = 1.8;
    private static final double FIRST_LOOK_UP = 15; // pixels above the middle of the Dragon
    private final double BEAT_ZOOM = 0.12; // each beat is this much closer
    private final double ROAR_ZOOM = 1.6; // back, to show everything
    private final double DARKNESS = 0.8; // from 0 to 1
    private final double BEAT_TIME = 0.2; // how long the bright picture of a beat stays
    private final double REACH = 110; // the roar pushes a hero who is closer than this
    private final double PUSH = 100;

    private double light = 0; // from 0 to 1
    private double rays = 0; // from 0 to 1
    private boolean hasRoared = false;

    private DragonGlow glow = new DragonGlow();
    private BurntFloor burntFloor = new BurntFloor();
    private LightRays lightRays = new LightRays();
    private FloatingStones stones = new FloatingStones();
    private DragonEntity dragon;

    public DragonRage(DragonEntity dragon) {
        super(dragon, BACK, END, FIRST_ZOOM, FIRST_LOOK_UP);
        this.dragon = dragon;
    }

    @Override
    public void start(BattleView battleView) {
        super.start(battleView);
        // From back to front: everyone else, the darkness, the light and the fire on the floor, the Dragon
        for (Node node : List.of(glow.getCanvas(), lightRays.getCanvas(), stones.getCanvas(),
                battleView.getFloorFire().getCanvas())) {
            node.setViewOrder(BattleView.DARKNESS);
        }
        stones.start(dragon.getCenterX(), dragon.getCenterY() + 25);
        dragon.startMovie();
    }

    @Override
    protected void jumpToEnd() {
        if (!hasRoared)
            roar();
        stones.hide();
    }

    @Override
    protected void play(double dt) {
        for (int i = 0; i < BEATS.length; i++) {
            if (isNow(BEATS[i]))
                beat(i);
        }
        if (isNow(HOLD))
            stones.fall();
        if (time >= ROAR && !hasRoared)
            roar();
        if (isNow(SKY))
            breatheToTheSky();

        showDragon(dt);
        addFireAndSmoke(dt);
        updateLight(dt);
        stones.update(dt, closeness * (0.5 + 0.5 * light));
        burntFloor.update(dt);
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
        setDarkness(time >= ROAR ? DARKNESS * 0.55 : DARKNESS);
    }

    @Override
    protected void stop() {
        super.stop();
        lightRays.show(0, 0, 0, 0);
        stones.hide();
        glow.getCanvas().setViewOrder(0); // back to the floor
        battleView.getFloorFire().getCanvas().setViewOrder(0);
        dragon.pushCloseHero(battleView, REACH, PUSH);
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
        return List.of(burntFloor.getGroup(), getDarkness(), glow.getCanvas(), lightRays.getCanvas(),
                stones.getCanvas());
    }
}
