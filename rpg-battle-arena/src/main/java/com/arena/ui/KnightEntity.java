package com.arena.ui;

import com.arena.model.Character;
import com.arena.model.Monster;

import javafx.geometry.Point2D;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.paint.Color;

// The Frostfire Knight, a boss with a big sword. He walks to the hero and swings his sword from the side.
// If the hero stays close to him for too long, he slams the floor and sends three slashes through the air.
// Like the Dragon, he can look in 8 directions. For now he is only in KnightTest, not in the normal game.
public class KnightEntity extends MonsterEntity {
    // Directions: 0 is right, then clockwise in steps of 45 degrees.
    // There are only 5 different pictures. The left ones are the right ones, mirrored.
    private final String[] VIEWS = { "Right", "DownRight", "Down", "DownRight", "Right", "UpRight", "Up", "UpRight" };
    private int direction = 2; // he looks down at first

    private final int IDLE_PICTURES = 12;
    private final double IDLE_TIME = 0.13; // seconds per picture
    private final int WALK_PICTURES = 12; // two steps: his feet hit the floor in the pictures 0 and 6
    private final double WALK_TIME = 0.085; // fits his speed, so his feet don't slide
    private final double STEP_LENGTH = 20; // how far in front of him his foot hits the floor
    private final double FEET = 30; // how far his feet are below the middle of his hitbox
    private final long DEATH_TIME = 110; // milliseconds per picture
    private double time = 0; // seconds, for standing and walking

    private final double SWORD_TOP = 120; // his raised sword is this far above the middle of his hitbox

    private KnightSwing swing = new KnightSwing();
    private KnightSlashes slashes = new KnightSlashes();

    // He turns light blue for a moment after a hit
    private final double FLASH_TIME = 0.12; // seconds
    private final Blend ICE = new Blend(BlendMode.SRC_ATOP, null,
            new ColorInput(0, 0, 256, 256, Color.web("#bfefff", 0.5)));
    private double flashLeft = 0;

    public KnightEntity(Monster data, double spawnX, double spawnY) {
        super(data, spawnX, spawnY, 1, 1);
        animator.setFrameTime(DEATH_TIME); // the other pictures count their own time
        show("Idle", IDLE_PICTURES, IDLE_TIME);
    }

    @Override
    public void update(long now, double dt, Character hero, BattleView battleView) {
        animator.update(now);
        time += dt;
        flashLeft -= dt;
        imageView.setEffect(flashLeft > 0 ? ICE : null);

        if (isAlive() && !battleView.isDead())
            checkSword(hero, battleView);
        slashes.updateFlying(now, dt, battleView);
        if (!isAlive()) {
            stopAttacks(battleView);
            updateDeath(now, battleView);
        } else if (battleView.isDead()) {
            stopAttacks(battleView);
            show("Idle", IDLE_PICTURES, IDLE_TIME);
        } else if (slashes.isActive()) {
            slashes.update(dt, this, battleView);
            if (slashes.canTurn())
                turnToHero(battleView);
            showPicture(slashes.getPictureName(), slashes.getPicture());
            time = 0;
        } else if (swing.isActive()) {
            slashes.updateNear(dt, this, battleView);
            swing.update(dt, this, battleView);
            showPicture(swing.getPictureName(), swing.getPicture());
            time = 0; // after the swing he stands still, from the first picture on
        } else {
            chooseAction(dt, battleView);
        }
    }

    @Override
    public void addToPane(BattleView battleView) {
        super.addToPane(battleView);
        battleView.getChildren().addAll(1, slashes.getWarnings()); // on the floor, under everyone
    }

    @Override
    public void removeFromPane(long now) {
        super.removeFromPane(now);
        if (isRemoved())
            pane.getChildren().removeAll(slashes.getWarnings());
    }

    private void stopAttacks(BattleView battleView) {
        swing.stop();
        slashes.stop();
        slashes.removeFlying(battleView);
    }

    // Called by KnightTest, so we don't have to wait for it
    public void startSlashes() {
        swing.stop();
        slashes.start();
    }

    private void chooseAction(double dt, BattleView battleView) {
        swing.updateWait(dt);
        slashes.updateNear(dt, this, battleView);
        turnToHero(battleView);
        if (slashes.canStart(this, battleView)) {
            slashes.start();
        } else if (!swing.isHeroClose(this, battleView)) {
            walkToHero(speed * dt, battleView);
            moveTo(getX(), getY()); // the hitbox too
            show("Walk", WALK_PICTURES, WALK_TIME);
            checkStep(dt, battleView);
        } else if (swing.isReady()) {
            swing.start();
        } else {
            show("Idle", IDLE_PICTURES, IDLE_TIME);
        }
    }

    // While he walks: does a foot hit the floor in this picture?
    private void checkStep(double dt, BattleView battleView) {
        int lastPicture = (int) ((time - dt) / WALK_TIME);
        int picture = (int) (time / WALK_TIME);
        if (picture != lastPicture && picture % (WALK_PICTURES / 2) == 0)
            stamp(STEP_LENGTH, 1, battleView);
    }

    // His foot hits the floor in front of him: the floor burns there, and the screen shakes
    public void stamp(double distance, double shake, BattleView battleView) {
        Point2D place = getFloorPlace(0, distance);
        battleView.getFloorFire().addFootprint(place.getX(), place.getY());
        battleView.shakeScreen(shake, 0.12);
    }

    // He pushes his back foot into the floor, and blue flames fly away behind him
    public void blowFlames(double distance, double dt, BattleView battleView) {
        Point2D place = getFloorPlace(180, distance);
        double backward = Math.toRadians(direction * 45 + 180);
        battleView.getFloorFire().addBlueWind(place.getX(), place.getY(), backward, dt);
    }

    // A place on the floor around him. turn: 0 is in front of him, 90 is where his sword comes from.
    // His left pictures are mirrored, so there it comes from the other side.
    // We look at him from the side, so up and down are drawn shorter.
    public Point2D getFloorPlace(double turn, double distance) {
        double angle = Math.toRadians(direction * 45 + (isLookingLeft() ? -turn : turn));
        return new Point2D(getCenterX() + Math.cos(angle) * distance,
                getCenterY() + FEET + Math.sin(angle) * distance / 3);
    }

    // Called by KnightSlashes: he slides away from the hero until they are this far apart. A wall stops him.
    public void slideBack(double step, double distance, BattleView battleView) {
        double angle = Math.toRadians(getHeroAngle(battleView));
        double x = getX() - Math.cos(angle) * step;
        double y = getY() - Math.sin(angle) * step;
        if (getHeroDistance(battleView) >= distance || hitsWall(battleView, x, y))
            return;
        moveTo(x, y);
        if (Math.random() < step / 5) // about one flame for every 5 pixels
            battleView.getFloorFire().addBlueFlame(getCenterX(), getCenterY() + FEET, true);
    }

    // Called by KnightSwing: a step in the direction he looks. He stops at a wall, and right in front of the hero.
    public void stepForward(double step, BattleView battleView) {
        double angle = Math.toRadians(direction * 45);
        double x = getX() + Math.cos(angle) * step;
        double y = getY() + Math.sin(angle) * step;
        if (getHeroDistance(battleView) > 40 && !hitsWall(battleView, x, y))
            moveTo(x, y);
    }

    // He only turns when the hero is more than 30 degrees away from his direction, so he doesn't turn back and forth
    private void turnToHero(BattleView battleView) {
        if (Math.abs(getHeroTurn(battleView)) > 30)
            direction = (int) Math.round(getHeroAngle(battleView) / 45 + 8) % 8;
    }

    // Pixels from his middle to the hero's middle
    public double getHeroDistance(BattleView battleView) {
        return Math.hypot(battleView.getHeroEntity().getCenterX() - getCenterX(),
                battleView.getHeroEntity().getCenterY() - getCenterY());
    }

    public boolean canSeeHero(BattleView battleView) {
        return battleView.canSee(getCenterX(), getCenterY(), battleView.getHeroEntity().getCenterX(),
                battleView.getHeroEntity().getCenterY());
    }

    public double getSwordTopY() {
        return getCenterY() - SWORD_TOP;
    }

    // Degrees from him to the hero: 0 is right, 90 is down, -90 is up
    public double getHeroAngle(BattleView battleView) {
        return Math.toDegrees(Math.atan2(battleView.getHeroEntity().getCenterY() - getCenterY(),
                battleView.getHeroEntity().getCenterX() - getCenterX()));
    }

    // Degrees from where he looks to the hero, from -180 to 180. 0 is right in front of him.
    public double getHeroTurn(BattleView battleView) {
        double turn = getHeroAngle(battleView) - direction * 45;
        while (turn < -180)
            turn += 360;
        return turn;
    }

    // Show the picture for this moment of an animation that repeats. When he turns, it goes on in the same rhythm.
    private void show(String name, int pictures, double pictureTime) {
        showPicture(name, (int) (time / pictureTime) % pictures);
    }

    // Show one picture in the direction he looks
    private void showPicture(String name, int index) {
        animator.showFrame(name + "_" + VIEWS[direction], index);
        imageView.setScaleX(isLookingLeft() ? -1 : 1);
    }

    private boolean isLookingLeft() {
        return direction >= 3 && direction <= 5;
    }

    // A hit never stops him
    @Override
    protected void showHurt() {
        flashLeft = FLASH_TIME;
    }
}
