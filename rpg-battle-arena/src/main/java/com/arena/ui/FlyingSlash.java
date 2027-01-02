package com.arena.ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// One slash of fire and ice that the Frostfire Knight sends through the air (see KnightSlashes).
// It flies straight on, leaves a burning line on the floor, hits the hero once, and breaks on a wall.
public class FlyingSlash {
    // The first two slashes are normal, the last one is big. Each picture shows a slash that flies to the right.
    private static final Image NORMAL_IMAGE = new Image("assets/monsters/knight/Knight_Slash.png");
    private static final Image BIG_IMAGE = new Image("assets/monsters/knight/Knight_SlashBig.png");
    private static final double NORMAL_SPEED = 420; // pixels per second
    private static final double BIG_SPEED = 500;
    private static final double START_DISTANCE = 40; // it starts this far in front of him
    private final double SHOW_DISTANCE = 32; // we see it after it flew this far, so it comes out of his sword
    private static final double FRONT = 28; // how far the hit reaches in front of the middle of the slash
    private final double BACK = 25; // and behind it
    private final double FEET = 30; // the floor is this far under its middle
    private final long PICTURE_TIME = 50; // milliseconds
    private final double FLAMES_PER_SECOND = 220;

    private final double PUSH = 40;
    private final int damage;
    private final double speed;
    private final double halfWidth; // to both sides, a bit less than we see
    private final double angle; // in radians
    private final boolean isBig;

    private double x, y; // the middle
    private double flown = 0; // pixels
    private boolean hasHitHero = false;
    private boolean isGone = false;
    private double flamesLeft = 0; // small flames that still have to appear

    private final ImageView imageView = new ImageView();
    private final Animator animator = new Animator(imageView);

    // x, y: the middle of the knight. tilt: degrees, only for the looks.
    public FlyingSlash(double x, double y, double angle, double tilt, boolean isBig) {
        this.angle = angle;
        this.isBig = isBig;
        this.x = x + Math.cos(angle) * START_DISTANCE;
        this.y = y + Math.sin(angle) * START_DISTANCE;
        damage = isBig ? 20 : 15;
        speed = isBig ? BIG_SPEED : NORMAL_SPEED;
        halfWidth = isBig ? 60 : 40;

        animator.addAnimation("fly", isBig ? BIG_IMAGE : NORMAL_IMAGE);
        animator.setFrameTime(PICTURE_TIME);
        animator.switchAnimation("fly", true);
        imageView.setSmooth(false);
        imageView.setVisible(false);
        imageView.setRotate(Math.toDegrees(angle) + tilt);
        placeImage();
    }

    // How many seconds a normal slash needs to reach a hero who is this far away from the knight
    public static double getFlyTime(double distance) {
        return Math.max(distance - START_DISTANCE - FRONT, 0) / NORMAL_SPEED;
    }

    // True if a slash breaks at this place. Only its middle touches the walls.
    public static boolean isWall(double x, double y, BattleView battleView) {
        final double SIZE = 20;
        return battleView.hitsWall(x - 100, y - 100, SIZE, SIZE); // hitsWall() needs the corner, not the middle
    }

    public void update(long now, double dt, BattleView battleView) {
        animator.update(now);
        x += Math.cos(angle) * speed * dt;
        y += Math.sin(angle) * speed * dt;
        flown += speed * dt;
        imageView.setVisible(flown >= SHOW_DISTANCE);
        placeImage();
        burnFloor(dt, battleView);

        if (!hasHitHero && isTouchingHero(battleView))
            hitHero(battleView);
        if (isWall(x, y, battleView)) {
            battleView.getFireParticles().addIceHit(x, y);
            isGone = true;
        }
    }

    // A burning line on the floor, most of the flames are in the middle
    private void burnFloor(double dt, BattleView battleView) {
        flamesLeft += FLAMES_PER_SECOND * dt;
        while (flamesLeft >= 1) {
            flamesLeft--;
            double side = (Math.random() - Math.random()) * halfWidth / 2;
            battleView.getFloorFire().addBlueFlame(x - Math.sin(angle) * side, y + FEET / 2 + Math.cos(angle) * side,
                    Math.random() < 0.5);
        }
    }

    private boolean isTouchingHero(BattleView battleView) {
        double dx = battleView.getHeroEntity().getCenterX() - x;
        double dy = battleView.getHeroEntity().getCenterY() - y;
        double forward = dx * Math.cos(angle) + dy * Math.sin(angle); // in the direction of the slash
        double side = Math.abs(dy * Math.cos(angle) - dx * Math.sin(angle)); // to its left or right
        return forward <= FRONT && forward >= -BACK && side <= halfWidth;
    }

    private void hitHero(BattleView battleView) {
        hasHitHero = true;
        battleView.getHero().takeDamage(damage);
        battleView.shakeScreen(isBig ? 10 : 7, 0.25);
        battleView.getFireParticles().addIceHit(battleView.getHeroEntity().getCenterX(),
                battleView.getHeroEntity().getCenterY());
        battleView.getHeroEntity().push(angle, PUSH);
    }

    private void placeImage() {
        double size = imageView.getImage().getHeight();
        imageView.setLayoutX(x - size / 2);
        imageView.setLayoutY(y - size / 2);
        imageView.setViewOrder(BattleView.getDepth(y + FEET)); // behind the knight when it flies up
    }

    // True after it broke on a wall
    public boolean isGone() {
        return isGone;
    }

    public ImageView getImageView() {
        return imageView;
    }
}
