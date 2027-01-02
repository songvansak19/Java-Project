package com.arena.ui.monster;

import java.util.HashMap;
import java.util.Map;

import com.arena.model.Character;
import com.arena.model.Monster;
import com.arena.ui.BattleView;
import com.arena.ui.effect.Animator;

import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class MonsterEntity {
    // Every picture is loaded only once and shared by all monsters
    private static final Map<String, Image> IMAGES = new HashMap<>();

    // DragonEntity also uses the protected ones
    protected Pane pane;

    protected Monster data;
    protected ImageView imageView;
    protected Animator animator;
    private Rectangle hitbox, attackHitbox;
    private ProgressBar hpBar = new ProgressBar(1.0);
    private boolean isAttack, isSpecAttack, isDead, wasHit, hasHitHero;

    // These are different for each monster (see loadOrc, loadSkeleton, loadVampire, loadDragon and loadKnight)
    protected double speed; // pixels per second, the player walks at 100
    private int hitFrame; // the attack frame where the weapon hits
    private long attackFrameTime; // milliseconds per attack frame

    private double hitboxWidth = 30;
    private double hitboxHeight = 40;

    private VampireDash dash; // only the Vampire has it, null for the others

    private final double ATTACK_RADIUS = 30; // how far in front the attack hits
    protected static final double DRAGON_Y = -74; // puts the body of the Dragon image into the hitbox
    private static final double KNIGHT_Y = -60; // the same for the Knight image
    private double SCALEX;

    private long lastTime = 0;
    private boolean isRemoved = false; // true after the body is gone from the map

    // Direction used to walk around a wall: -1, 1, or 0 when no wall is in the way
    private int sideX = 0;
    private int sideY = 0;

    public MonsterEntity(Monster data, double spawnX, double spawnY, double SCALEX, double SCALEY) {
        this.data = data;
        this.SCALEX = SCALEX;

        imageView = new ImageView();
        animator = new Animator(imageView);
        animator.makeSharp();
        if (data.getName().equals("Skeleton")) {
            loadSkeleton();
        } else if (data.getName().equals("Vampire")) {
            loadVampire();
        } else if (data.getName().equals("Dragon")) {
            loadDragon();
        } else if (data.getName().equals("Frostfire Knight")) {
            loadKnight();
        } else {
            loadOrc();
        }

        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(spawnX);
        imageView.setLayoutY(spawnY);
        imageView.setSmooth(false);

        hitbox = new Rectangle((200 - hitboxWidth) / 2.0, (200 - hitboxHeight) / 2.0, hitboxWidth, hitboxHeight);
        hitbox.setFill(Color.TRANSPARENT);

        attackHitbox = new Rectangle(hitboxWidth, hitboxHeight);
        attackHitbox.setFill(Color.TRANSPARENT);
        attackHitbox.setVisible(isAttack);

        hitbox.setLayoutX(imageView.getLayoutX());
        hitbox.setLayoutY(imageView.getLayoutY());

        hpBar.setLayoutX(imageView.getLayoutX() + 60);
        hpBar.setLayoutY(imageView.getLayoutY() + 50);
        hpBar.setPrefWidth(70);
        hpBar.setPrefSize(70, 10);
        hpBar.setStyle("-fx-border-width: 1px; -fx-accent: #c42e2e;");

        hpBar.setProgress((double) data.getHp() / data.getMaxHp());
        hpBar.setViewOrder(BattleView.BARS);

        animator.switchAnimation("idle", false);
    }

    // Slow but strong
    private void loadOrc() {
        speed = 75;
        hitFrame = 3;
        attackFrameTime = 100;

        addAnimation("idle", "Orc_Idle.png", 200);
        addAnimation("walk", "Orc_Walk.png", 200);
        addAnimation("attack", "Orc_Attack01.png", 200);
        addAnimation("spec_attack", "Orc_Attack02.png", 200);
        addAnimation("hurt", "Orc_Hurt.png", 200);
        addAnimation("death", "Orc_Death.png", 200);
    }

    // Weak but faster than the player
    private void loadSkeleton() {
        final double SIZE = 64;
        speed = 200;
        hitFrame = 6;
        attackFrameTime = 60;
        hitboxHeight = 32; // it is shorter than the others

        addAnimation("idle", "enemies-skeleton1_idle.png", SIZE);
        addAnimation("walk", "enemies-skeleton1_movement.png", SIZE);
        addAnimation("attack", "enemies-skeleton1_attack.png", SIZE);
        addAnimation("spec_attack", "enemies-skeleton1_attack.png", SIZE); // it has only one attack image
        addAnimation("hurt", "Skeleton_Hurt.png", SIZE);
        addAnimation("death", "enemies-skeleton1_death.png", SIZE);

        // The Skeleton image is smaller than 200x200, so move it to the center.
        // Its body is drawn 10 pixels too low in the image, so move it up into the hitbox.
        imageView.setTranslateX((200 - SIZE) / 2);
        imageView.setTranslateY((200 - SIZE) / 2 - 10);
    }

    // Mini boss: bigger than the hero, and it can dash
    private void loadVampire() {
        final double SIZE = 96;
        speed = 90;
        hitFrame = 9;
        attackFrameTime = 60;
        hitboxWidth = 40;
        hitboxHeight = 52;
        hpBar.setVisible(false); // bosses have a BossBar at the top of the screen
        dash = new VampireDash();

        addAnimation("idle", "enemies-vampire_idle.png", SIZE);
        addAnimation("walk", "enemies-vampire_movement.png", SIZE);
        addAnimation("attack", "enemies-vampire_attack.png", SIZE);
        addAnimation("hurt", "Vampire_Hurt.png", SIZE);
        addAnimation("death", "enemies-vampire_death.png", SIZE);

        // Same as the Skeleton, but its body is drawn 8 pixels too low
        imageView.setTranslateX((200 - SIZE) / 2);
        imageView.setTranslateY((200 - SIZE) / 2 - 8);
    }

    // Big boss. What it does is in DragonEntity.
    private void loadDragon() {
        final double SIZE = 256; // on the screen
        final double FILE_SIZE = 128; // small pictures load faster
        speed = 50;
        hitboxWidth = 90; // the body, without wings, neck and tail
        hitboxHeight = 60;
        hpBar.setVisible(false);

        for (String view : new String[] { "Right", "DownRight", "Down", "UpRight", "Up" }) {
            for (String name : new String[] { "Idle", "Walk", "Bite", "Aim", "Fire", "BreatheEnd", "Roar",
                    "TailAim", "TailSpin", "TailEnd", "Leap" }) {
                String fileName = "Dragon_" + name + "_" + view + ".png";
                addAnimation(name + "_" + view, "dragon/" + fileName, FILE_SIZE);
                addAnimation("Rage_" + name + "_" + view, "dragon/rage/" + fileName, FILE_SIZE); // glowing eyes
            }
        }
        addAnimation("Fly_Down", "dragon/Dragon_Fly_Down.png", FILE_SIZE);
        addAnimation("Rage", "dragon/Dragon_Rage.png", FILE_SIZE); // for the movie scene
        addAnimation("death", "dragon/Dragon_Death.png", FILE_SIZE);

        imageView.setFitWidth(SIZE);
        imageView.setFitHeight(SIZE);
        imageView.setTranslateX((200 - SIZE) / 2);
        imageView.setTranslateY(DRAGON_Y);
    }

    // Boss with a big sword. What he does is in KnightEntity.
    private void loadKnight() {
        final double SIZE = 256; // on the screen
        final double FILE_SIZE = 256;
        speed = 85;
        hitboxWidth = 44;
        hitboxHeight = 56;
        hpBar.setVisible(false);

        for (String view : new String[] { "Right", "DownRight", "Down", "UpRight", "Up" }) {
            for (String name : new String[] { "Idle", "Walk", "SwingAim", "SwingCut", "SwingEnd",
                    "Slam", "Back", "Charge", "Slashes", "Rest", "Start", "Stop", "StartBack", "WalkBack", "StopBack" })
                addAnimation(name + "_" + view, "knight/Knight_" + name + "_" + view + ".png", FILE_SIZE);
        }
        // Halfway between two sides, in degrees: for a short moment while he turns
        for (String view : new String[] { "22", "67", "292", "337" }) {
            for (String name : new String[] { "Idle", "Walk", "WalkBack" })
                addAnimation(name + "_" + view, "knight/Knight_" + name + "_" + view + ".png", FILE_SIZE);
        }
        addAnimation("death", "knight/Knight_Death.png", FILE_SIZE);
        addAnimation("Rise", "knight/Knight_Rise.png", FILE_SIZE); // for the movie scene

        imageView.setFitWidth(SIZE);
        imageView.setFitHeight(SIZE);
        imageView.setTranslateX((200 - SIZE) / 2);
        imageView.setTranslateY(KNIGHT_Y);
    }

    private void addAnimation(String name, String fileName, double size) {
        if (!IMAGES.containsKey(fileName))
            IMAGES.put(fileName, new Image("assets/monsters/" + fileName, 0, size, true, false));
        animator.addAnimation(name, IMAGES.get(fileName));
    }

    public void addToPane(BattleView battleView) {
        pane = battleView;
        pane.getChildren().addAll(imageView, hitbox, attackHitbox, hpBar);
        if (dash != null)
            pane.getChildren().add(1, dash.getWarning().getCanvas()); // on the floor, under everyone
    }

    public void removeFromPane(long now) {
        // Keep the body on the floor for 3 seconds, then remove it
        if (isDead && animator.isFinished() && now - lastTime >= 3_000_000_000L) {
            pane.getChildren().removeAll(imageView, hitbox, attackHitbox, hpBar);
            if (dash != null)
                pane.getChildren().remove(dash.getWarning().getCanvas());
            isRemoved = true;
        }
    }

    public void update(long now, double dt, Character hero, BattleView battleView) {
        animator.setFrameTime(getFrameTime());
        animator.update(now);

        double dx = battleView.getHeroEntity().getX() - imageView.getLayoutX();
        double dy = battleView.getHeroEntity().getY() - imageView.getLayoutY();
        double dist = Math.hypot(dx, dy);

        double centerX = imageView.getLayoutX() + 100;
        double centerY = imageView.getLayoutY() + 100;
        double attackAngle = Math.atan2(dy, dx);
        double hitX = centerX + Math.cos(attackAngle) * ATTACK_RADIUS - (attackHitbox.getWidth() / 2.0);
        double hitY = centerY + Math.sin(attackAngle) * ATTACK_RADIUS - (attackHitbox.getHeight() / 2.0);

        attackHitbox.setRotate(Math.toDegrees(attackAngle));

        // Monster attacking hero
        int frame = animator.getFrameIndex();
        boolean activeHitFrame = isAttack && (frame == hitFrame || frame == hitFrame + 1);
        if (activeHitFrame && isAttack && !hasHitHero
                && attackHitbox.getBoundsInParent()
                        .intersects(battleView.getHeroEntity().getHitbox().getBoundsInParent())) {
            if (isSpecAttack) {
                data.specialAttack(hero);
            } else {
                data.attack(hero);
            }
            hasHitHero = true;
        }
        if (!activeHitFrame)
            hasHitHero = false;

        // Monster taking damage & other states
        if (data.getHp() <= 0) {
            updateDeath(now, battleView);
        } else if (battleView.isDead()) {
            isAttack = false;
            if (dash != null)
                dash.stop();
            // Walk loops forever, so stop it now. Other animations finish first.
            if ("walk".equals(animator.getCurrentName()) || animator.isFinished())
                animator.switchAnimation("idle", true);
        } else if (checkSword(hero, battleView)) {
            // Just got hit by the sword
        } else if (isDashActive()) {
            // Pausing or dashing: see updateDash
        } else if ("idle".equals(animator.getCurrentName()) && !animator.isFinished()) {
            // Just spawned: wait for the idle animation to finish
        } else if ("hurt".equals(animator.getCurrentName()) && !animator.isFinished()) {
            // Just got hit: wait for the hurt animation to finish
        } else if (isAttack) {
            if (animator.isFinished()) {
                isAttack = false;
            }
        } else if (dist <= 50) {
            isAttack = true;
            // 30% chance of a special attack (the Vampire has its dash instead)
            isSpecAttack = dash == null && Math.random() < 0.3;
            imageView.setScaleX(dx < 0 ? -SCALEX : SCALEX);
            attackHitbox.setLayoutX(hitX);
            attackHitbox.setLayoutY(hitY);
            attackHitbox.setRotate(Math.toDegrees(attackAngle));
            if (isSpecAttack) {
                animator.switchAnimation("spec_attack", false);
            } else {
                animator.switchAnimation("attack", false);
            }
        } else {
            if (animator.isFinished()) {
                animator.switchAnimation("walk", true);
            }
            if ("walk".equals(animator.getCurrentName()) || !isDead) {
                walkToHero(speed * dt, battleView);
                moveTo(imageView.getLayoutX(), imageView.getLayoutY());
                imageView.setScaleX(dx < 0 ? -SCALEX : SCALEX);

                attackHitbox.setLayoutX(hitX);
                attackHitbox.setLayoutY(hitY);
                attackHitbox.setRotate(Math.toDegrees(attackAngle));
            } else animator.switchAnimation("idle", true);
        }
        if (dash != null && data.isAlive() && !battleView.isDead())
            updateDash(dt, battleView);
    }

    // Called every frame by BattleView. A dead monster lies on the floor, under everyone.
    public void updateDepth() {
        imageView.setViewOrder(data.isAlive() ? BattleView.getDepth(getY() + 100 + hitboxHeight / 2) : 0);
    }

    // Fall down once, then wait until the body disappears
    protected void updateDeath(long now, BattleView battleView) {
        removeFromPane(now);
        if (!isDead) {
            lastTime = now;
            isDead = true;
            isAttack = false;
            if (dash != null)
                dash.stop();
            animator.switchAnimation("death", false);
            battleView.addKill(this);
        }
    }

    // True while the sword touches this monster. Each swing damages it only once.
    protected boolean checkSword(Character hero, BattleView battleView) {
        if (!battleView.getHeroEntity().isSwinging()) { // only the Warrior has a sword
            wasHit = false;
            return false;
        }
        if (!battleView.getHeroEntity().getAttackHitbox().getBoundsInParent().intersects(hitbox.getBoundsInParent()))
            return false;

        showHurt();
        if (!wasHit) {
            wasHit = true;
            hero.attack(data);
            hpBar.setProgress((double) data.getHp() / data.getMaxHp());
        }
        return true;
    }

    private void updateDash(double dt, BattleView battleView) {
        if (dash.isActive()) {
            dash.update(dt, this, battleView);
            imageView.setScaleX(dash.isFacingLeft() ? -SCALEX : SCALEX);
            if (!dash.isActive()) { // the dash just ended
                animator.switchAnimation("walk", true);
                if (isTouchingHero(battleView))
                    startDashBite(battleView);
            }
            return;
        }

        dash.updateWait(dt);
        if (!isAttack && dash.canStart(this, battleView)) {
            dash.start();
            animator.switchAnimation("attack", false);
        }
    }

    // After a dash hit, bite right away. Only this bite deals the special damage.
    private void startDashBite(BattleView battleView) {
        isAttack = true;
        isSpecAttack = true;
        animator.switchAnimation("attack", false);

        // Put the attack hitbox between the Vampire and the hero
        double angle = Math.atan2(battleView.getHeroEntity().getY() - getY(),
                battleView.getHeroEntity().getX() - getX());
        attackHitbox.setLayoutX(getX() + 100 + Math.cos(angle) * ATTACK_RADIUS - attackHitbox.getWidth() / 2);
        attackHitbox.setLayoutY(getY() + 100 + Math.sin(angle) * ATTACK_RADIUS - attackHitbox.getHeight() / 2);
    }

    private boolean isDashActive() {
        return dash != null && dash.isActive();
    }

    // Move the picture, the hitbox and the HP bar together
    public void moveTo(double x, double y) {
        imageView.setLayoutX(x);
        imageView.setLayoutY(y);
        hitbox.setLayoutX(x);
        hitbox.setLayoutY(y);
        hpBar.setLayoutX(x + 60);
        hpBar.setLayoutY(y + 50);
    }

    public boolean isTouchingHero(BattleView battleView) {
        return hitbox.getBoundsInParent().intersects(battleView.getHeroEntity().getHitbox().getBoundsInParent());
    }

    // The Vampire's dash only stuns. The damage comes from the bite after it.
    public void hitHeroWithDash(BattleView battleView) {
        battleView.getHeroEntity().stun();
    }

    // A hit stops the attack, but nothing stops the Vampire's dash
    protected void showHurt() {
        if (isDashActive())
            return;
        isAttack = false;
        animator.switchAnimation("hurt", false);
    }

    // Milliseconds per picture
    private long getFrameTime() {
        if (isDashActive()) // slow while pausing, then a fast bite
            return dash.isPausing() ? 125 : 70;
        if (isAttack)
            return attackFrameTime;
        if ("hurt".equals(animator.getCurrentName()))
            return 60;
        return 100;
    }

    // True if this monster would touch a wall at x, y. Uses its own hitbox size.
    public boolean hitsWall(BattleView battleView, double x, double y) {
        return battleView.hitsWall(x, y, hitboxWidth, hitboxHeight);
    }

    // Walk straight to the hero. If a wall is in the way, walk along it and around its end.
    protected void walkToHero(double step, BattleView battleView) {
        double x = imageView.getLayoutX();
        double y = imageView.getLayoutY();
        double dx = battleView.getHeroEntity().getX() - x;
        double dy = battleView.getHeroEntity().getY() - y;
        double dist = Math.hypot(dx, dy);
        int dirX = dx < 0 ? -1 : 1;
        int dirY = dy < 0 ? -1 : 1;

        // Look a few pixels ahead (always more than one step)
        final double LOOK_AHEAD = 12;
        double aheadX = x + dirX * LOOK_AHEAD;
        double aheadY = y + dirY * LOOK_AHEAD;

        double moveX = 0;
        double moveY = 0;
        if (hitsWall(battleView, x, aheadY)) { // wall above or below: walk left or right
            if (sideX == 0)
                sideX = dirX; // keep this side until the end of the wall
            sideY = 0;
            moveX = sideX * step;
        } else if (hitsWall(battleView, aheadX, y)) { // wall on the left or right: walk up or down
            if (sideY == 0)
                sideY = dirY;
            sideX = 0;
            moveY = sideY * step;
        } else if (hitsWall(battleView, aheadX, aheadY)) { // at a corner: turn around it
            if (sideY != 0)
                moveX = dirX * step;
            else
                moveY = dirY * step;
        } else { // the way is free
            sideX = 0;
            sideY = 0;
            moveX = (dx / dist) * step;
            moveY = (dy / dist) * step;
        }

        if (!hitsWall(battleView, x + moveX, y + moveY)) {
            imageView.setLayoutX(x + moveX);
            imageView.setLayoutY(y + moveY);
        }
    }

    // Called after a fireball or the ground slam damaged this monster
    public void showHit() {
        hpBar.setProgress((double) data.getHp() / data.getMaxHp());
        showHurt();
    }

    // Getter methods
    public Monster getData() {
        return data;
    }

    public double getX() {
        return imageView.getLayoutX();
    }

    public double getY() {
        return imageView.getLayoutY();
    }

    // The middle of the body
    public double getCenterX() {
        return getX() + 100;
    }

    public double getCenterY() {
        return getY() + 100;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public boolean isAlive() {
        return data.isAlive();
    }

    // Fireballs and the slam check this. The Dragon can't be hit while it flies.
    public boolean canBeHit() {
        return isAlive();
    }

    // Only the Dragon gets angry, at half health
    public boolean isAngry() {
        return false;
    }

    public boolean isRemoved() {
        return isRemoved;
    }

    public boolean hasHitHero() {
        return hasHitHero;
    }
}
