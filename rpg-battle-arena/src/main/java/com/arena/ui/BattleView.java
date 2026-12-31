package com.arena.ui;

import java.util.ArrayList;

import com.arena.model.Warrior;
import com.arena.service.BattleService;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BattleView extends Pane {
    private final double SCALEX = 1;
    private final double SCALEY = 1;
    private Warrior warrior = new Warrior("Warrior", "Sak");

    private ProgressBar heroHpBar = new ProgressBar(1.0);

    // Player
    private ImageView imageView;
    private Animator heroAnim;
    private Image idleImage = new Image("assets/heroes/Soldier_Idle.png", 0, 200, true, false);
    private Image walkImage = new Image("assets/heroes/Soldier_Walk.png", 0, 200, true, false);
    private Image attackImage = new Image("assets/heroes/Soldier_Attack01.png", 0, 200, true, false);
    private Image hurtImage = new Image("assets/heroes/Soldier_Hurt.png", 0, 200, true, false);
    private Image deathImage = new Image("assets/heroes/Soldier_Death.png", 0, 200, true, false);

    private Rectangle hitbox;
    private Rectangle attackHitbox;
    private final double HITBOX_W = 30;
    private final double HITBOX_H = 40;

    // Mosnters array list
    private ArrayList<MonsterEntity> monsters = new ArrayList<>();

    private MapView mapView = new MapView();

    private Movement movement;

    private boolean isAttack = false;
    private boolean isDeath = false;

    public BattleView() {
        // Player sprite
        imageView = new ImageView(idleImage);
        characterConfig(imageView, 100, 100);

        // Hp bar
        heroHpBar.setPrefWidth(70);
        heroHpBar.setPrefSize(70, 10);
        heroHpBar.setStyle("-fx-border-width: 1px; -fx-accent: #2ec42e;");
        heroHpBar.setProgress((double) warrior.getHp() / warrior.getMaxHp());

        // Player animations
        heroAnim = new Animator(imageView);
        heroAnim.addAnimation("idle", idleImage);
        heroAnim.addAnimation("walk", walkImage);
        heroAnim.addAnimation("attack", attackImage);
        heroAnim.addAnimation("hurt", hurtImage);
        heroAnim.addAnimation("death", deathImage);
        heroAnim.switchAnimation("idle", true);

        // Player hitbox
        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

        // Player attack hitbox
        attackHitbox = new Rectangle(HITBOX_W, HITBOX_H);
        attackHitbox.setFill(Color.TRANSPARENT);
        attackHitbox.setVisible(isAttack);

        // Player movement controller
        movement = new Movement(imageView, SCALEX, hitbox, attackHitbox, mapView.getWalls(), heroHpBar);

        // Add map and floor to the bottom on the screen
        getChildren().addAll(mapView.getCanvas(), attackHitbox, hitbox);

        // Add monsters to the screeen after map
        for (MonsterEntity monsterEntity : monsters) {
            monsterEntity.addToPane(this);
        }

        // Add player sprite to the screen at last
        getChildren().addAll(imageView, heroHpBar);
    }

    public void characterConfig(ImageView imageView, int posX, int posY) {
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(posX);
        imageView.setLayoutY(posY);
        imageView.setSmooth(false);
    }                   

    public void update(Scene scene) {
        if (warrior.getHp() > 0 && !isDeath) {
            scene.setOnKeyPressed(e -> {
                movement.getKeys().add(e.getCode());
                // Player dash while moveing
                if (e.getCode() == KeyCode.SHIFT && !movement.getShift()
                        && (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)))
                    movement.isShift();
            });
            scene.setOnKeyReleased(e -> movement.getKeys().remove(e.getCode())); // Remove key when keyboard release
            // get all keyborad input event
            scene.setOnMousePressed(e -> {
                // Attack on the left mouse click
                if (e.getButton() == MouseButton.PRIMARY && !isAttack && !isDeath) {
                    isAttack = true;
                    heroAnim.switchAnimation("attack", false);
                    javafx.geometry.Point2D pos = sceneToLocal(e.getSceneX(), e.getSceneY());
                    movement.setMousePos(pos.getX(), pos.getY());
                }
                // Also dash on right mouse click
                if (e.getButton() == MouseButton.SECONDARY && !movement.getShift()
                        && (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)))
                    movement.isShift();
            });
        }
        // Start the animation loop and timer from the below AnimationTimer class
        loop.start();
    }

    AnimationTimer loop = new AnimationTimer() { // Alternative method beside While loop.
        private long lastTime = 0;
        private double dt;
        private long spawnTime = 0;

        @Override
        public void handle(long now) {
            // Monster spawn timer
            if (now - spawnTime >= 3_000_000_000L && !isDeath) {
                spawnTime = now;
                double spawnX = Math.random() * (getMapWidth() - 200);
                double spawnY = Math.random() * (getMapHeight() - 200);
                MonsterEntity newMonsterEntity = new MonsterEntity(new BattleService().createMonster(2), spawnX, spawnY,
                        SCALEX, SCALEY);
                monsters.add(newMonsterEntity);
                newMonsterEntity.addToPane(BattleView.this);
            }

            // Camera
            double playerCenterX = imageView.getLayoutX() + 100;
            double playerCenterY = imageView.getLayoutY() + 100;

            double targetX = -(playerCenterX - getMapWidth() / 2.0) * getScaleX();
            double targetY = -(playerCenterY - getMapHeight() / 2.0) * getScaleY();

            // time between frames (use to set system FPS)
            dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
            lastTime = now;

            setTranslateX(getTranslateX() + (targetX - getTranslateX()) * 2 * dt);
            setTranslateY(getTranslateY() + (targetY - getTranslateY()) * 2 * dt);

            // update monster movement & state
            for (MonsterEntity monsterEntity : monsters) {
                monsterEntity.update(now, dt, warrior, BattleView.this);
            }
            monsters.removeIf(monster -> monster.isDead());

            // Update player hp bar
            heroHpBar.setProgress((double) warrior.getHp() / warrior.getMaxHp());

            // Update character state (animations, death, states)
            if (warrior.getHp() <= 0) {
                if (!isDeath) {
                    isDeath = true;
                    heroAnim.switchAnimation("death", false);
                }
            } else if (isAttack) {
                if (heroAnim.isFinished()) {
                    isAttack = false;
                }
            } else if (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                    || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)) {
                heroAnim.switchAnimation("walk", true);
            } else {
                heroAnim.switchAnimation("idle", true);
            }
            heroAnim.update(now);

            if (!isDeath && warrior.getAttack() > 0)
                movement.update(dt, isAttack);
        }
    };

    // Getter methods
    public double getMapWidth() {
        return mapView.getCanvas().getWidth();
    }

    public double getMapHeight() {
        return mapView.getCanvas().getHeight();
    }

    public Warrior getHero() {
        return warrior;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public Animator getHeroAnim() {
        return heroAnim;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public Rectangle getAttackHitbox() {
        return attackHitbox;
    }

    public boolean isAttack() {
        return isAttack;
    }

    public boolean isDeath() {
        return isDeath;
    }
}
