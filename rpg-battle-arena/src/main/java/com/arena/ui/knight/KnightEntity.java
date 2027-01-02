package com.arena.ui.knight;

import com.arena.model.Character;
import com.arena.model.Monster;
import com.arena.ui.BattleView;
import com.arena.ui.monster.MonsterEntity;

import javafx.geometry.Point2D;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.ColorInput;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

// The Frostfire Knight, a boss with a big sword. He walks to the hero and swings his sword from the side.
// If the hero stays close to him for too long, he slams the floor and sends three slashes through the air.
// If he misses the hero two times, or can't reach him, he dodges the hero's attacks for a while.
// He appears in a movie scene (see KnightEntrance).
// Like the Dragon, he can look in 8 directions. In the normal game he is the next boss after the Dragon.
public class KnightEntity extends MonsterEntity {
    // Directions: 0 is right, then clockwise in steps of 45 degrees.
    // There are only 5 different pictures. The left ones are the right ones, mirrored.
    private final String[] VIEWS = { "Right", "DownRight", "Down", "DownRight", "Right", "UpRight", "Up", "UpRight" };
    private int direction = 2; // he looks down at first

    // He turns in steps of 45 degrees. In the middle of a step we see him halfway between two sides.
    private final String[] HALFWAY = { "22", "67", "67", "22", "337", "292", "292", "337" }; // after each direction
    private final double TURN_TIME = 0.06; // seconds for half a step
    private double turnLeft = 0;
    private boolean isHalfway = false;
    private int nextDirection;

    private final double STEP_LENGTH = 20; // how far in front of him his foot hits the floor
    private final double FEET = 30; // how far his feet are below the middle of his hitbox
    private final long DEATH_TIME = 110; // milliseconds per picture

    // Where his sword is while he charges it: this far next to and above the middle of his hitbox
    private final double CHARGE_X = 38;
    private final double CHARGE_Y = 5;

    private final double STOP_RANGE = 94; // he stops walking this close to the hero, or a bit closer
    private final double WALK_RANGE = 104; // he starts to walk when the hero is further away than this
    private final double CLOSEST = 45; // he never walks closer than this

    private KnightEntrance entrance = new KnightEntrance(this);
    private boolean hasAppeared = false; // the movie scene was shown
    private final ColorAdjust shadow = new ColorAdjust(); // he is dark at the beginning of the scene

    private KnightSteps steps = new KnightSteps();
    private KnightSwing swing = new KnightSwing();
    private KnightSlashes slashes = new KnightSlashes();
    private KnightDodge dodge = new KnightDodge();
    private boolean isAskedForSlashes = false; // by KnightTest
    private boolean isAskedToDodge = false; // by KnightTest

    // When the new picture can't fit to the old one (he dies, or turns in an attack), the old one fades out
    private final double FADE_TIME = 0.1; // seconds
    private ImageView oldImage = new ImageView();
    private double fadeLeft = 0;
    private boolean isDying = false;

    // He turns light blue for a moment after a hit
    private final double FLASH_TIME = 0.12; // seconds
    private final Blend ICE = new Blend(BlendMode.SRC_ATOP, null,
            new ColorInput(0, 0, 256, 256, Color.web("#bfefff", 0.5)));
    private double flashLeft = 0;

    public KnightEntity(Monster data, double spawnX, double spawnY) {
        super(data, spawnX, spawnY, 1, 1);
        animator.setFrameTime(DEATH_TIME); // the other pictures count their own time
        showPicture(steps.getPictureName(), steps.getPicture());
        oldImage.setFitWidth(imageView.getFitWidth());
        oldImage.setFitHeight(imageView.getFitHeight());
        oldImage.setTranslateX(imageView.getTranslateX());
        oldImage.setTranslateY(imageView.getTranslateY());
        oldImage.setSmooth(false);
        imageView.setVisible(false); // until the movie scene shows him
    }

    @Override
    public void update(long now, double dt, Character hero, BattleView battleView) {
        if (!hasAppeared) {
            hasAppeared = true;
            battleView.startMovie(entrance); // he appears in there
            return;
        }
        animator.update(now);
        flashLeft -= dt;
        imageView.setEffect(flashLeft > 0 ? ICE : null);

        if (!isAlive() || battleView.isDead())
            dodge.stop();
        dodge.update(dt, this, battleView); // before the sword can hit him
        if (canBeHit() && !battleView.isDead())
            checkSword(hero, battleView);
        slashes.updateFlying(dt, battleView);
        if (!isAlive()) {
            if (!isDying)
                die(battleView);
            updateDeath(now, battleView);
        } else if (dodge.isGone()) {
            steps.reset(); // he is nowhere, and does nothing
        } else if (slashes.isActive()) {
            slashes.update(dt, this, battleView);
            if (slashes.canTurn())
                faceHero(battleView);
            showPicture(slashes.getPictureName(), slashes.getPicture());
            steps.reset(); // after an attack he stands still
        } else if (swing.isActive()) {
            slashes.updateNear(dt, this, battleView);
            swing.update(dt, this, battleView);
            if (!swing.isActive())
                dodge.countSwing(swing.hasHitHero());
            showPicture(swing.getPictureName(), swing.getPicture());
            steps.reset();
        } else {
            chooseAction(dt, battleView);
        }
        updateFade(dt);
        imageView.setVisible(!isAlive() || !dodge.isInvisible());
    }

    // ---- For the movie scene in KnightEntrance ----

    public void appear() {
        imageView.setVisible(true);
        imageView.setViewOrder(BattleView.MOVIE);
    }

    // First he kneels, then he stands up, and then he just stands there.
    // seconds: since he appeared. dark: how dark he is, from 0 to 1.
    public void showRising(double seconds, double dark) {
        final int PICTURES = 30;
        final double PICTURE_TIME = 0.07;
        direction = 1; // down and right
        int picture = (int) (seconds / PICTURE_TIME);
        if (picture < PICTURES) {
            animator.showFrame("Rise", picture);
        } else {
            steps.standSince(seconds - PICTURES * PICTURE_TIME);
            showPicture(steps.getPictureName(), steps.getPicture());
        }
        shadow.setBrightness(-dark);
        imageView.setEffect(dark > 0 ? shadow : null);
    }

    // ---- In the battle ----

    // The attack is over at once, and the last picture fades into the first one of his death
    private void die(BattleView battleView) {
        isDying = true;
        startFade();
        swing.stop();
        slashes.stop();
        dodge.stop();
        slashes.removeFlying(battleView);
    }

    private void startFade() {
        Image shown = imageView.getImage(); // a copy, because the animator draws the next picture into the same image
        oldImage.setImage(new WritableImage(shown.getPixelReader(), (int) shown.getWidth(), (int) shown.getHeight()));
        oldImage.setScaleX(imageView.getScaleX());
        fadeLeft = FADE_TIME;
    }

    private void updateFade(double dt) {
        fadeLeft -= dt;
        oldImage.setVisible(fadeLeft > 0);
        oldImage.setOpacity(Math.max(fadeLeft / FADE_TIME, 0));
        oldImage.setLayoutX(getX());
        oldImage.setLayoutY(getY());
        oldImage.setViewOrder(imageView.getViewOrder() - 0.0001); // right in front of him
    }

    @Override
    public void addToPane(BattleView battleView) {
        super.addToPane(battleView);
        battleView.getChildren().addAll(1, slashes.getFloorNodes()); // on the floor, under everyone
        battleView.getChildren().addAll(1, entrance.getNodes());
        battleView.getChildren().add(oldImage);
    }

    @Override
    public void removeFromPane(long now) {
        super.removeFromPane(now);
        if (isRemoved()) {
            pane.getChildren().removeAll(slashes.getFloorNodes());
            pane.getChildren().removeAll(entrance.getNodes());
            pane.getChildren().remove(oldImage);
        }
    }

    // Called by KnightTest, so we don't have to wait for it. He starts as soon as he stands.
    public void startSlashes() {
        isAskedForSlashes = true;
    }

    // The same for the dodging. He starts as soon as he doesn't attack.
    public void startDodging() {
        isAskedToDodge = true;
    }

    // Stand, walk, or start an attack. When the hero is dead, he only stands.
    private void chooseAction(double dt, BattleView battleView) {
        double heroDistance = getHeroDistance(battleView);
        swing.updateWait(dt);
        slashes.updateNear(dt, this, battleView);
        dodge.updateFar(dt, heroDistance);
        if (!battleView.isDead() && (isAskedToDodge || dodge.canStart(heroDistance))) {
            isAskedToDodge = false;
            dodge.start();
        }
        if (dodge.isReadyToSlam()) {
            startAttack(true);
            return;
        }

        // While he dodges, he doesn't attack
        boolean isDodging = dodge.isActive();
        boolean wantsSlashes = isAskedForSlashes || !isDodging && slashes.canStart(this, battleView);
        // When he walks, he starts to stop early enough, so he doesn't run into the hero
        double wayToStop = speed * steps.getTimeToStop();
        double range = wayToStop > 0 ? STOP_RANGE + wayToStop : WALK_RANGE;
        boolean isClose = swing.isHeroClose(range, this, battleView);
        boolean looksAtHero = !isHalfway && Math.abs(getHeroTurn(battleView)) <= 30;
        boolean wantsToSwing = !isDodging && isClose && swing.isReady();
        boolean wantsToAttack = looksAtHero && !battleView.isDead() && (wantsSlashes || wantsToSwing);

        boolean wantsToStand = battleView.isDead() || wantsSlashes;

        if (steps.canTurn())
            turnToHero(dt, battleView);
        steps.update(dt, wantsToStand ? 0 : chooseWay(isClose, wayToStop, battleView), wantsToAttack);
        if (!steps.canTurn())
            finishTurn();
        if (steps.isReady()) {
            startAttack(wantsSlashes);
            return;
        }

        walk(dt, battleView);
        showPicture(steps.getPictureName(), steps.getPicture());
    }

    // Where does he want to walk? 1: to the hero, -1: backward, away from the hero, 0: he stands
    private int chooseWay(boolean isClose, double wayToStop, BattleView battleView) {
        if (!dodge.isActive())
            return isClose ? 0 : 1;
        int way = dodge.getWay(steps.getWay(), wayToStop, getHeroDistance(battleView));
        return way < 0 && !hasSpaceBehind(battleView) ? 0 : way;
    }

    private void walk(double dt, BattleView battleView) {
        double step = speed * steps.getSpeed() * dt;
        if (steps.getWay() > 0 && getHeroDistance(battleView) > CLOSEST)
            walkToHero(step, battleView);
        else if (steps.getWay() < 0)
            move(Math.toRadians(getHeroAngle(battleView) + 180), step, battleView);
        moveTo(getX(), getY()); // the hitbox too
        if (steps.hasStepped())
            stamp(steps.getWay() * STEP_LENGTH, 1, battleView);
    }

    private void startAttack(boolean wantsSlashes) {
        finishTurn();
        isAskedForSlashes = false;
        dodge.stop();
        if (wantsSlashes) {
            dodge.forget();
            slashes.start();
        } else {
            swing.start();
        }
        showPicture(wantsSlashes ? slashes.getPictureName() : swing.getPictureName(), 0);
    }

    // Called by KnightDodge: in one moment he stands at another place and looks at the hero.
    // calmTime: he stands there for so many seconds before he attacks. 0: he doesn't attack.
    public void stepTo(Point2D place, double calmTime, BattleView battleView) {
        moveTo(place.getX() - 100, place.getY() - 100);
        updateDepth(); // the flash uses it
        direction = getHeroDirection(battleView);
        isHalfway = false;
        if (calmTime > 0)
            steps.standFor(calmTime);
        else
            steps.reset();
        showPicture(steps.getPictureName(), steps.getPicture());
        fadeLeft = 0; // his old picture doesn't fade out here
    }

    // x, y: the middle of his body
    public boolean canStandAt(double x, double y, BattleView battleView) {
        return !hitsWall(battleView, x - 100, y - 100);
    }

    private boolean hasSpaceBehind(BattleView battleView) {
        final double SPACE = 15; // pixels
        double angle = Math.toRadians(getHeroAngle(battleView) + 180);
        return canStandAt(getCenterX() + Math.cos(angle) * SPACE, getCenterY() + Math.sin(angle) * SPACE, battleView);
    }

    // While he dodges, nothing can hit him for a moment
    @Override
    public boolean canBeHit() {
        return super.canBeHit() && dodge.canBeHit();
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

    // Called by KnightSlashes: he moves in this direction (in radians). He can't go through walls, but along them.
    public void move(double angle, double step, BattleView battleView) {
        double x = getX() + Math.cos(angle) * step;
        if (!hitsWall(battleView, x, getY()))
            moveTo(x, getY());
        double y = getY() + Math.sin(angle) * step;
        if (!hitsWall(battleView, getX(), y))
            moveTo(getX(), y);
    }

    // While he brakes, both boots scratch a burning line into the floor: about 2 flames per boot for every pixel
    public void burnUnderBoots(double frontFoot, double backFoot, double step, BattleView battleView) {
        for (double flames = step * 2; flames > Math.random(); flames--) {
            Point2D front = getFloorPlace(0, frontFoot);
            Point2D back = getFloorPlace(180, backFoot);
            battleView.getFloorFire().addBlueFlame(front.getX(), front.getY(), true);
            battleView.getFloorFire().addBlueFlame(back.getX(), back.getY(), true);
        }
    }

    // He only turns when the hero is more than 30 degrees away from his direction, so he doesn't turn back and forth.
    // Each step of 45 degrees has two halves: first we see him halfway, then from the new side.
    private void turnToHero(double dt, BattleView battleView) {
        turnLeft -= dt;
        if (turnLeft > 0)
            return;
        if (isHalfway) {
            direction = nextDirection;
            isHalfway = false;
            turnLeft = TURN_TIME;
        } else if (Math.abs(getHeroTurn(battleView)) > 30 && !battleView.isDead()) {
            nextDirection = (direction + (getHeroTurn(battleView) > 0 ? 1 : 7)) % 8;
            isHalfway = true;
            turnLeft = TURN_TIME;
        }
    }

    // He starts something new in the middle of a turn
    private void finishTurn() {
        if (!isHalfway)
            return;
        direction = nextDirection;
        isHalfway = false;
        startFade();
    }

    // In an attack he looks at the hero at once, because there are no pictures between two sides
    private void faceHero(BattleView battleView) {
        if (Math.abs(getHeroTurn(battleView)) <= 30)
            return;
        direction = getHeroDirection(battleView);
        startFade();
    }

    private int getHeroDirection(BattleView battleView) {
        return (int) Math.round(getHeroAngle(battleView) / 45 + 8) % 8;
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

    // The middle of his sword while he charges it low behind him. Seen from behind, it is on the right side
    // of the picture, and from all other sides on the left. In mirrored pictures it is the other way around.
    public Point2D getChargePlace() {
        double x = VIEWS[direction].startsWith("Up") ? CHARGE_X : -CHARGE_X;
        return new Point2D(getCenterX() + (isLookingLeft() ? -x : x), getCenterY() - CHARGE_Y);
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

    // Show one picture in the direction he looks
    private void showPicture(String name, int index) {
        String view = VIEWS[direction];
        boolean isLeft = isLookingLeft();
        if (isHalfway) {
            boolean isClockwise = (nextDirection + 8 - direction) % 8 == 1;
            int first = isClockwise ? direction : nextDirection;
            view = HALFWAY[first];
            isLeft = first >= 2 && first <= 5;
        }
        int side = isLeft ? -1 : 1;
        if (imageView.getScaleX() != side)
            startFade(); // mirrored pictures don't fit, because his sword is on the other side
        animator.showFrame(name + "_" + view, index);
        imageView.setScaleX(side);
    }

    // For IceCopy and KnightBlink
    public ImageView getImageView() {
        return imageView;
    }

    // For IceCopy and KnightBlink: what we see of him now
    public int[] getPixels() {
        return animator.getPixels();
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
