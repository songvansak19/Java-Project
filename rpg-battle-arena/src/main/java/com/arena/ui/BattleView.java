package com.arena.ui;

import java.util.ArrayList;
import java.util.List;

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

    // Mosnter
    private ArrayList<MonsterEntity> monsters = new ArrayList<>(List.of(
            new MonsterEntity(new BattleService().createMonster(2), 500, 500, SCALEX, SCALEY),
            new MonsterEntity(new BattleService().createMonster(2), 500, 100, SCALEX, SCALEY)));

    private MapView mapView;

    private Movement movement;

    private boolean isAttack = false;
    private boolean isDeath = false;

    public BattleView() {
        mapView = new MapView();

        // Player
        imageView = new ImageView(idleImage);
        characterConfig(imageView, 100, 100);

        heroHpBar.setPrefWidth(70);
        heroHpBar.setPrefSize(70, 10);
        heroHpBar.setStyle("-fx-border-width: 1px; -fx-accent: #2ec42e;");

        // Whenever HP changes:
        heroHpBar.setProgress((double) warrior.getHp() / warrior.getMaxHp());

        heroAnim = new Animator(imageView);
        heroAnim.addAnimation("idle", idleImage);
        heroAnim.addAnimation("walk", walkImage);
        heroAnim.addAnimation("attack", attackImage);
        heroAnim.addAnimation("hurt", hurtImage);
        heroAnim.addAnimation("death", deathImage);
        heroAnim.switchAnimation("idle", true);

        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

        attackHitbox = new Rectangle(HITBOX_W, HITBOX_H);
        attackHitbox.setFill(Color.TRANSPARENT);
        attackHitbox.setVisible(isAttack);

        movement = new Movement(imageView, SCALEX, hitbox, attackHitbox, mapView.getWalls(), heroHpBar);

        getChildren().add(mapView.getCanvas());
        getChildren().add(attackHitbox);
        getChildren().add(hitbox);

        for (MonsterEntity monsterEntity : monsters) {
            monsterEntity.addToPane(this);
        }

        getChildren().add(imageView);
        getChildren().add(heroHpBar);
    }

    public void characterConfig(ImageView imageView, int posX, int posY) {
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(posX);
        imageView.setLayoutY(posY);
        imageView.setSmooth(false);
    }

    public double getMapWidth() {
        return mapView.getCanvas().getWidth();
    }

    public double getMapHeight() {
        return mapView.getCanvas().getHeight();
    }

    public void update(Scene scene) {
        if (warrior.getHp() > 0 && !isDeath) {
            scene.setOnKeyPressed(e -> {
                movement.getKeys().add(e.getCode());
                if (e.getCode() == KeyCode.SHIFT && !movement.getShift()
                        && (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)))
                    movement.isShift();
            });
            scene.setOnKeyReleased(e -> movement.getKeys().remove(e.getCode()));

            scene.setOnMousePressed(e -> {
                if (e.getButton() == MouseButton.PRIMARY && !isAttack && !isDeath) {
                    isAttack = true;
                    heroAnim.switchAnimation("attack", false);
                    javafx.geometry.Point2D pos = sceneToLocal(e.getSceneX(), e.getSceneY());
                    movement.setMousePos(pos.getX(), pos.getY());
                }
                if (e.getButton() == MouseButton.SECONDARY && !movement.getShift()
                        && (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)))
                    movement.isShift();
            });
        }
        loop.start();
    }

    AnimationTimer loop = new AnimationTimer() { // Alternative method beside While loop.
        private long lastTime = 0;
        private double dt;
        private long spawnTime = 0;

        @Override
        public void handle(long now) {
            if (lastTime == 0) {
                lastTime = now;
                return;
            }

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

            dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
            lastTime = now;

            setTranslateX(getTranslateX() + (targetX - getTranslateX()) * 2 * dt);
            setTranslateY(getTranslateY() + (targetY - getTranslateY()) * 2 * dt);

            // monster movement & state
            for (MonsterEntity monsterEntity : monsters) {
                monsterEntity.update(now, dt, warrior, BattleView.this);
            }
            heroHpBar.setProgress((double) warrior.getHp() / warrior.getMaxHp());

            // Character state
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
