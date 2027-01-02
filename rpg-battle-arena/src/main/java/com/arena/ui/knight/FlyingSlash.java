package com.arena.ui.knight;

import com.arena.ui.BattleView;
import com.arena.ui.effect.Animator;
import com.arena.ui.effect.FireParticles;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// One slash of fire and ice that the Frostfire Knight sends through the air (see KnightSlashes).
// It starts slowly and gets faster and faster, so running far away doesn't help much.
// It flies straight on, breaks the floor open under it, hits the hero once, and breaks on a wall.
public class FlyingSlash {
    private static final double START_SPEED = 220; // pixels per second
    private static final double ACCELERATION = 1000; // so much faster every second
    private final double TOP_SPEED = 1300; // it must never jump over a wall between two pictures
    private final double FULL_POWER_SPEED = 1000; // here it looks the strongest
    private final double BIG_FASTER = 1.2; // the big one is 20% faster
    private static final double START_DISTANCE = 40; // it starts this far in front of him
    private final double SHOW_DISTANCE = 32; // we see it after it flew this far, so it comes out of his sword
    private static final double FRONT = 28; // how far the hit reaches in front of the middle of the slash
    private final double BACK = 25; // and behind it
    private final double FEET = 30; // the floor is this far under its middle

    // In the first pictures its flames get longer and longer. Then the last ones repeat.
    private final double PICTURE_TIME = 0.045; // seconds
    private final int PICTURES = 20;
    private final int REPEATED = 8;

    private final double PUSH = 40;
    private final int damage;
    private final double halfWidth; // to both sides, a bit less than we see
    private final double angle; // in radians
    private final boolean isBig;

    private double x, y; // the middle
    private double speed;
    private final double acceleration;
    private double time = 0; // seconds since the start
    private double flown = 0; // pixels
    private boolean hasHitHero = false;
    private boolean isGone = false;
    private double cracked = 0; // the floor is broken up to here, in pixels
    private double crackSide = 0; // the crack isn't straight: it is this far to the left or right

    private final ImageView imageView = new ImageView();
    private final Animator animator = new Animator(imageView);

    // image: a row of pictures of a slash that flies to the right. x, y: the middle of the knight.
    // number: 0, 1 or 2. The first two slashes lean to different sides, like / and \ . The last one is a big X.
    public FlyingSlash(Image image, double x, double y, double angle, int number) {
        this.angle = angle;
        isBig = number == 2;
        this.x = x + Math.cos(angle) * START_DISTANCE;
        this.y = y + Math.sin(angle) * START_DISTANCE;
        damage = isBig ? 20 : 15;
        speed = isBig ? START_SPEED * BIG_FASTER : START_SPEED;
        acceleration = isBig ? ACCELERATION * BIG_FASTER : ACCELERATION;
        halfWidth = isBig ? 60 : 40;

        animator.addAnimation("fly", image);
        animator.showFrame("fly", 0);
        imageView.setSmooth(false);
        imageView.setVisible(false);
        imageView.setRotate(Math.toDegrees(angle));
        if (number == 1)
            imageView.setScaleY(-1); // the same picture upside down, so it leans to the other side
        placeImage();
    }

    // How many seconds a normal slash needs to reach a hero who is this far away from the knight.
    // way = START_SPEED * time + ACCELERATION / 2 * time * time. Here we know the way and solve it for the time.
    public static double getFlyTime(double distance) {
        double way = Math.max(distance - START_DISTANCE - FRONT, 0);
        return (Math.sqrt(START_SPEED * START_SPEED + 2 * ACCELERATION * way) - START_SPEED) / ACCELERATION;
    }

    // True if a slash breaks at this place. Only its middle touches the walls.
    public static boolean isWall(double x, double y, BattleView battleView) {
        final double SIZE = 20;
        return battleView.hitsWall(x - 100, y - 100, SIZE, SIZE); // hitsWall() needs the corner, not the middle
    }

    public void update(double dt, BattleView battleView) {
        time += dt;
        speed = Math.min(speed + acceleration * dt, TOP_SPEED);
        x += Math.cos(angle) * speed * dt;
        y += Math.sin(angle) * speed * dt;
        flown += speed * dt;
        animator.showFrame("fly", getPicture());
        imageView.setVisible(flown >= SHOW_DISTANCE);
        placeImage();
        crackFloor(battleView.getFloorFire());

        if (!hasHitHero && !battleView.isDead() && isTouchingHero(battleView))
            hitHero(battleView);
        if (isWall(x, y, battleView)) {
            battleView.getFireParticles().addIceBurst(x, y, getPower());
            battleView.shakeScreen(6 * getPower(), 0.2);
            isGone = true;
        }
    }

    private int getPicture() {
        int picture = (int) (time / PICTURE_TIME);
        if (picture < PICTURES)
            return picture;
        return PICTURES - REPEATED + (picture - PICTURES) % REPEATED;
    }

    // From 0 at the start to 1 when it is very fast. The cracks, the flames and the burst on a wall grow with it.
    private double getPower() {
        return Math.min((speed - START_SPEED) / (FULL_POWER_SPEED - START_SPEED), 1);
    }

    // The floor breaks open where it flew: a crack with blue light in it, small cracks at the sides, and a few flames.
    // The faster it flies, the wider the crack. It grows with the distance, so it looks the same on a fast
    // and on a slow computer.
    private void crackFloor(FireParticles floor) {
        final double STEP = 4; // pixels
        double power = getPower();
        int size = (int) Math.round((isBig ? 2 : 1) + 2 * power); // in squares
        final double WIDEST = isBig ? 16 : 10;
        while (cracked < flown) {
            cracked += STEP;
            crackSide += Math.random() < 0.5 ? STEP : -STEP;
            crackSide = Math.max(-WIDEST, Math.min(WIDEST, crackSide));

            double behind = flown - cracked; // this part of the crack is a bit behind the slash
            double crackX = x - Math.cos(angle) * behind - Math.sin(angle) * crackSide;
            double crackY = y - Math.sin(angle) * behind + Math.cos(angle) * crackSide + FEET / 2;
            floor.addCrackPart(crackX, crackY, size);
            if (Math.random() < 0.04 + 0.12 * power)
                floor.addCrack(crackX, crackY, angle + (Math.random() - 0.5) * 2.5, (isBig ? 36 : 22) * (1 + power),
                        false);
            if (Math.random() < 0.15 + 0.35 * power)
                floor.addBlueFlame(crackX, crackY, Math.random() < 0.5);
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
