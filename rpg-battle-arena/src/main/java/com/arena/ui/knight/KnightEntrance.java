package com.arena.ui.knight;

import java.util.List;

import com.arena.ui.BattleView;
import com.arena.ui.effect.FloatingStones;
import com.arena.ui.effect.LightRays;
import com.arena.ui.effect.MovieScene;

import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// The movie scene when the Frostfire Knight appears (see MovieScene).
// In the dark a small star lights up just over the floor, and beats three times like a heart -> a half sphere of
// blue energy bursts out of it, and bright waves run around it -> it collapses into a small point
// -> it is dark and quiet -> the point flashes, and he kneels there -> his eyes light up, he stands up,
// and stamps his foot on the floor (with an impact frame) -> the camera flies back.
public class KnightEntrance extends MovieScene {
    // 24 pictures in 2 rows: 0 to 5 it bursts out, 6 to 17 the waves run around it, 18 to 23 it collapses
    private static final Image SPHERE_IMAGE = new Image("assets/monsters/knight/Knight_Dome.png");
    private final double SPHERE_WIDTH = 352; // pixels of one picture
    private final double SPHERE_HEIGHT = 232;
    private final double SPHERE_MIDDLE = 176; // the middle of its circle on the floor, from the left and from the top
    private final int PICTURES_IN_ROW = 12;

    // Seconds since the scene started
    private final double STAR = 1;
    private final double[] BEATS = { 1.1, 1.6, 2.05 }; // faster and faster
    private final double BURST = 2.5;
    private final double BURST_TIME = 0.24; // until the half sphere has its full size
    private final double WAVE_TIME = 0.036; // for each picture of the waves
    private final double COLLAPSE = 3.6;
    private final double QUIET = 3.85; // only a small point is left
    private final double FLASH = 4.35; // he kneels there
    private final double EYES = 4.7;
    private final double STAND_UP = 4.95;
    private final double STAMP = 6.1;
    private static final double BACK = 6.55;
    private static final double END = 7.25;

    private static final double FIRST_ZOOM = 1.8;
    private static final double FIRST_LOOK_UP = 5;
    private final double BEAT_ZOOM = 0.15; // each beat is this much closer
    private final double SPHERE_ZOOM = 1.45; // back, to show the whole half sphere
    private final double HELMET_ZOOM = 5; // very close, when his eyes light up
    private final double HELMET_LOOK_UP = 33;
    private final double LAST_ZOOM = 1.6;

    private final double FEET = 30; // the floor is so far under the middle of his hitbox
    private final double STAR_HEIGHT = 37; // the star is so far above the floor
    private final double EYES_HEIGHT = 27; // his eyes are so far above the middle of his hitbox, when he kneels
    private final double RADIUS = 125; // of the half sphere, in pixels
    private final double FLAT = 0.36; // we look from the side, so circles on the floor look flat

    private final KnightEntity knight;
    private double x, floorY; // where he will kneel

    // The star: see KnightBlink for its pictures
    private final ImageView star = new ImageView(KnightBlink.STAR_IMAGE);
    private final ImageView starLight = new ImageView(KnightBlink.STAR_IMAGE); // on the floor
    private double starY;
    private double starSize = 0; // while it twinkles. 1 is as big as in KnightBlink, 0: we don't see it.
    private double flashSize = 0; // of the last flash
    private double flashTime = 1; // seconds since the last flash

    private final ImageView sphere = new ImageView(SPHERE_IMAGE);
    private final FloatingStones stones = new FloatingStones();
    private final LightRays lightRays = new LightRays("#bfefff", "#86dcfc", "#3fa0f0", "#2468cc", "#163c8c");
    private final IceSpikes spikes = new IceSpikes(); // at the edge of the half sphere
    private double rays = 0; // from 0 to 1
    private double dark = 0.85; // from 0 to 1

    public KnightEntrance(KnightEntity knight) {
        super(knight, BACK, END, FIRST_ZOOM, FIRST_LOOK_UP);
        this.knight = knight;
        for (ImageView view : List.of(star, starLight, sphere)) {
            view.setSmooth(false);
            view.setVisible(false);
        }
        // From back to front: the darkness, the light on the floor, the knight, the half sphere, the star
        for (Node node : List.of(lightRays.getCanvas(), starLight, stones.getCanvas()))
            node.setViewOrder(BattleView.DARKNESS);
        sphere.setViewOrder(BattleView.MOVIE - 0.01);
        star.setViewOrder(BattleView.MOVIE - 0.03);
    }

    @Override
    public void start(BattleView battleView) {
        super.start(battleView);
        battleView.getFloorFire().getCanvas().setViewOrder(BattleView.DARKNESS);
        battleView.getDragonFire().getCanvas().setViewOrder(BattleView.MOVIE); // the sparks in the air
        x = knight.getCenterX();
        floorY = knight.getCenterY() + FEET;
        starY = floorY - STAR_HEIGHT;
        sphere.setLayoutX(x - SPHERE_MIDDLE);
        sphere.setLayoutY(floorY - SPHERE_MIDDLE);
    }

    @Override
    protected void play(double dt) {
        if (isNow(STAR)) {
            stones.start(x, floorY);
            starSize = 0.5;
            flashStar(0.35);
        }
        for (int i = 0; i < BEATS.length; i++) {
            if (isNow(BEATS[i]))
                beat(i);
        }
        if (isNow(BURST))
            burst();
        if (isNow(COLLAPSE))
            battleView.getDragonFire().addIceInto(x, starY, 70); // it pulls everything with it
        if (isNow(QUIET)) {
            starSize = 0.35;
            flashStar(0.3);
        }
        if (isNow(FLASH))
            showKnight();
        if (isNow(EYES)) {
            starY = knight.getCenterY() - EYES_HEIGHT;
            flashStar(0.16);
        }
        if (isNow(STAMP))
            stamp();

        boolean isTwinkling = time >= STAR && time < BURST - 0.2;
        if (isTwinkling && Math.random() < 25 * dt) // about 25 small pieces of ice per second fly into the star
            battleView.getDragonFire().addIceInto(x, starY, 1);
        if (time >= FLASH)
            knight.showRising(time - FLASH, getShadow());
        drawStar(dt);
        drawSphere();
        addEnergy(dt);
        stones.update(dt, getStoneLight());
        spikes.update(dt, battleView);
        updateLight(dt);
        chooseCamera();
    }

    // ---- What happens ----

    // number: 0 to 2. Each beat is stronger than the last one.
    private void beat(int number) {
        starSize = 0.7 + 0.25 * number;
        flashStar(0.55 + 0.25 * number);
        stones.lift(1 + 2 * number);
        battleView.shakeScreen(2 + 1.5 * number, 0.2);
    }

    private void burst() {
        starSize = 0;
        flashStar(1.5);
        flash = 0.8;
        stones.flyAway();
        spikes.startRing(x, floorY, RADIUS, RADIUS * FLAT, battleView);
        battleView.shakeScreen(14, 0.6);
        battleView.getFloorFire().addFloorWave(x, floorY, RADIUS * 1.7);
        battleView.getFloorFire().addCracks(x, floorY, RADIUS * 1.5, 0, 0, false);
    }

    private void showKnight() {
        knight.appear();
        starSize = 0;
        flashStar(1.7);
        flash = 1;
        battleView.shakeScreen(7, 0.3);
    }

    // He takes his fighting pose: first an impact frame, and everything stands still for a moment.
    // Then a cold wave runs over the floor, and blue fire shoots out of the cracks.
    private void stamp() {
        battleView.showImpactFrame(x, floorY);
        flash = 0.7; // its last picture is white, and fades out
        battleView.shakeScreen(13, 0.5);
        battleView.getFloorFire().addFloorWave(x, floorY, 260);
        battleView.getFloorFire().addCracks(x, floorY, 170, 0, 0, true);
    }

    // Space: he already stands there
    @Override
    protected void jumpToEnd() {
        knight.appear();
        starSize = 0;
        flashSize = 0;
        rays = 0;
        stones.hide();
    }

    @Override
    protected void stop() {
        super.stop();
        for (Node node : List.of(star, starLight, sphere))
            node.setVisible(false);
        lightRays.show(0, 0, 0, 0);
        stones.hide();
        battleView.getFloorFire().getCanvas().setViewOrder(0); // back to the floor
        battleView.getDragonFire().getCanvas().setViewOrder(0);
    }

    // ---- Drawing ----

    private void flashStar(double size) {
        flashSize = size;
        flashTime = 0;
    }

    // It flashes for a moment (first row of the picture), and then it twinkles (third row)
    private void drawStar(double dt) {
        flashTime += dt;
        int picture = (int) (flashTime / KnightBlink.PICTURE_TIME);
        boolean isFlashing = picture < KnightBlink.PICTURES && flashSize > 0;
        if (isFlashing) {
            show(star, 0, picture, flashSize, starY);
            show(starLight, 1, picture, flashSize, floorY);
        } else {
            show(star, 2, (int) (time / 0.07) % KnightBlink.PICTURES, starSize, starY);
            starLight.setVisible(false);
        }
    }

    // y: where its middle is
    private void show(ImageView view, int row, int picture, double size, double y) {
        final double SIZE = KnightBlink.SIZE;
        view.setViewport(new Rectangle2D(picture * SIZE, row * SIZE, SIZE, SIZE));
        view.setLayoutX(x - SIZE / 2);
        view.setLayoutY(y - SIZE / 2);
        view.setScaleX(size);
        view.setScaleY(size);
        view.setVisible(size > 0);
    }

    private void drawSphere() {
        // While only the star shines, it is already there but almost invisible. So its big picture is loaded
        // before it bursts out, and the scene doesn't stop for a moment.
        sphere.setVisible(time >= STAR && time < QUIET);
        sphere.setOpacity(time < BURST ? 0.01 : 1);
        int picture;
        if (time < BURST)
            picture = 0;
        else if (time < BURST + BURST_TIME)
            picture = (int) ((time - BURST) / BURST_TIME * 6);
        else if (time < COLLAPSE)
            picture = 6 + (int) ((time - BURST - BURST_TIME) / WAVE_TIME) % 12;
        else
            picture = 18 + Math.min((int) ((time - COLLAPSE) / (QUIET - COLLAPSE) * 6), 5);
        sphere.setViewport(new Rectangle2D(picture % PICTURES_IN_ROW * SPHERE_WIDTH,
                picture / PICTURES_IN_ROW * SPHERE_HEIGHT, SPHERE_WIDTH, SPHERE_HEIGHT));
    }

    // While the half sphere stands there, blue fire burns at its edge, and the screen trembles
    private void addEnergy(double dt) {
        if (time < BURST || time >= COLLAPSE)
            return;
        if (time >= BURST + 0.4)
            battleView.shakeScreen(3, 0.1); // again and again
        if (Math.random() < 120 * dt) { // about 120 flames per second
            double angle = Math.random() * 2 * Math.PI;
            battleView.getFloorFire().addBlueFlame(x + Math.cos(angle) * RADIUS * 1.05,
                    floorY + Math.sin(angle) * RADIUS * FLAT * 1.1, true);
        }
    }

    // We see the stones best when the star flashes. The half sphere throws them away, and then they disappear.
    private double getStoneLight() {
        if (time >= BURST)
            return Math.max(0, 1 - (time - BURST) / 0.8);
        return closeness * (0.35 + 0.65 * Math.max(0, 1 - flashTime / 0.35));
    }

    // He is only a dark shape until his eyes light up. From 0 to 1.
    private double getShadow() {
        if (time < EYES)
            return 0.55 * Math.min((time - FLASH) / 0.15, 1);
        return 0.55 * (1 - Math.min((time - EYES) / 0.9, 1));
    }

    private void updateLight(double dt) {
        flash = Math.max(flash - dt / 0.25, 0);
        boolean isShining = time >= BURST && time < COLLAPSE;
        rays = isShining ? Math.min(rays + dt / 0.2, 1) : Math.max(rays - dt / 0.15, 0);
        lightRays.show(x, starY, rays, dt);

        double wantedDark = 0.85;
        if (time >= QUIET && time < FLASH)
            wantedDark = 0.97; // we only see the small point
        else if (time >= STAMP)
            wantedDark = 0.6;
        dark += (wantedDark - dark) * Math.min(12 * dt, 1);
        setDarkness(dark);
    }

    private void chooseCamera() {
        if (time < BURST) {
            int beats = 0;
            while (beats < BEATS.length && time >= BEATS[beats])
                beats++;
            wantedZoom = FIRST_ZOOM + BEAT_ZOOM * beats;
        } else if (time < COLLAPSE) {
            wantedZoom = SPHERE_ZOOM;
            wantedLookUp = 45;
        } else if (time < FLASH) { // slowly closer to the small point
            wantedZoom = SPHERE_ZOOM + (time - COLLAPSE) / (FLASH - COLLAPSE);
            wantedLookUp = FIRST_LOOK_UP;
        } else {
            double part = time < STAND_UP ? 0 : smooth(Math.min((time - STAND_UP) / (STAMP - STAND_UP), 1));
            wantedZoom = HELMET_ZOOM + (LAST_ZOOM - HELMET_ZOOM) * part; // back, while he stands up
            wantedLookUp = HELMET_LOOK_UP;
        }
    }

    // Cold white
    @Override
    public String getFlashColor() {
        return "#e6f6ff";
    }

    // Everything that it draws, from back to front
    public List<Node> getNodes() {
        return List.of(getDarkness(), lightRays.getCanvas(), starLight, stones.getCanvas(), sphere, star);
    }
}
