package com.arena.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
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

    // Player
    private ImageView imageView;
    private Animator heroAnim;
    private Image idleImage = new Image("assets/heroes/Soldier_Idle.png", 0, 200, true, false);
    private Image walkImage = new Image("assets/heroes/Soldier_Walk.png", 0, 200, true, false);
    private Image attackImage = new Image("assets/heroes/Soldier_Attack01.png", 0, 200, true, false);

    private Rectangle hitbox;
    private final double HITBOX_W = 30;
    private final double HITBOX_H = 40;

    // Mosnter
    private ImageView monsImageView;
    private Animator monsAnim;
    private Image monsIdleImage = new Image("assets/monsters/Orc_Idle.png", 0, 200, true, false);
    private Image monsWalkImage = new Image("assets/monsters/Orc_Walk.png", 0, 200, true, false);
    private Image monsAttackImage = new Image("assets/monsters/Orc_Attack01.png", 0, 200, true, false);

    private MapView mapView;

    private Movement movement;

    private boolean isAttack = false;
    private boolean isMonsAttack = false;

    public BattleView() {
        mapView = new MapView();

        // Player
        imageView = new ImageView(idleImage);
        characterConfig(imageView, 100, 100);

        heroAnim = new Animator(imageView);
        heroAnim.addAnimation("idle", idleImage);
        heroAnim.addAnimation("walk", walkImage);
        heroAnim.addAnimation("attack", attackImage);
        heroAnim.switchAnimation("idle", true);

        // Monster
        monsImageView = new ImageView(monsIdleImage);
        characterConfig(monsImageView, 500, 100);

        monsAnim = new Animator(monsImageView);
        monsAnim.addAnimation("idle", monsIdleImage);
        monsAnim.addAnimation("walk", monsWalkImage);
        monsAnim.addAnimation("attack", monsAttackImage);
        monsAnim.switchAnimation("idle", false);

        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

        movement = new Movement(imageView, SCALEX, hitbox, mapView.getWalls());

        getChildren().add(mapView.getCanvas());
        getChildren().add(hitbox);
        getChildren().add(monsImageView);
        getChildren().add(imageView);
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
        scene.setOnKeyPressed(e -> {
            movement.getKeys().add(e.getCode());
            if (e.getCode() == KeyCode.SHIFT && !movement.getShift())
                movement.setShift();
        });
        scene.setOnKeyReleased(e -> movement.getKeys().remove(e.getCode()));

        scene.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY && !isAttack) {
                isAttack = true;
                heroAnim.switchAnimation("attack", false);
            }
            if (e.getButton() == MouseButton.SECONDARY && !movement.getShift())
                movement.setShift();
        });

        AnimationTimer loop = new AnimationTimer() { // Alternative method beside While loop.
            private long lastTime = 0;
            private double dt;

            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }

                dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
                lastTime = now;

                double dx = imageView.getLayoutX() - monsImageView.getLayoutX();
                double dy = imageView.getLayoutY() - monsImageView.getLayoutY();
                double dist = Math.hypot(dx, dy);

                // Monster movement & state
                if (isMonsAttack) {
                    if (monsAnim.isFinished()) {
                        isMonsAttack = false;
                    }
                } else if (dist <= 50) {
                    isMonsAttack = true;
                    monsAnim.switchAnimation("attack", false);
                } else {
                    monsAnim.switchAnimation("walk", true);
                    monsImageView.setLayoutX(monsImageView.getLayoutX() + (dx / dist) * 150 * dt);
                    monsImageView.setLayoutY(monsImageView.getLayoutY() + (dy / dist) * 150 * dt);
                    monsImageView.setScaleX(dx < 0 ? -SCALEX : SCALEX);
                }

                // Character state
                if (isAttack) {
                    if (heroAnim.isFinished()) {
                        isAttack = false;
                    }
                } else if (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                        || movement.getKeys().contains(KeyCode.A)
                        || movement.getKeys().contains(KeyCode.D)) {
                    heroAnim.switchAnimation("walk", true);
                } else {
                    heroAnim.switchAnimation("idle", true);
                }
                heroAnim.update(now);
                monsAnim.update(now);
                movement.update(dt);
            }
        };
        loop.start();
    }
}
