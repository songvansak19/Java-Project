package com.arena.ui;

import java.util.HashSet;
import java.util.Set;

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

    private ImageView imageView;
    private Animator heroAnim;

    private Rectangle hitbox;
    private final double HITBOX_W = 30;
    private final double HITBOX_H = 40;

    private Image idleImage = new Image("assets/heroes/Soldier_Idle.png", 0, 200, true, false);
    private Image walkImage = new Image("assets/heroes/Soldier_Walk.png", 0, 200, true, false);
    private Image attackImage = new Image("assets/heroes/Soldier_Attack01.png", 0, 200, true, false);

    private MapView mapView;

    private Movement movement;

    private boolean isAttack = false;
    private boolean isShift = false;

    public BattleView() {
        mapView = new MapView();

        imageView = new ImageView(idleImage);
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(100);
        imageView.setLayoutY(100);
        imageView.setSmooth(false);

        heroAnim = new Animator(imageView);
        heroAnim.addAnimation("idle", idleImage);
        heroAnim.addAnimation("walk", walkImage);
        heroAnim.addAnimation("attack", attackImage);
        heroAnim.switchAnimation("idle", true);

        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

        movement = new Movement(imageView, SCALEX, hitbox, mapView.getWalls());

        getChildren().add(mapView.getCanvas());
        getChildren().add(hitbox);
        getChildren().add(imageView);
    }

    public double getMapWidth() {
        return mapView.getCanvas().getWidth();
    }

    public double getMapHeight() {
        return mapView.getCanvas().getHeight();
    }

    public boolean isCollision(Rectangle hitbox) {
        for (Rectangle w : mapView.getWalls()) {
            if (w.getBoundsInParent().intersects(hitbox.getBoundsInParent()))
                return true;
        }
        return false;
    }

    public void update(Scene scene) {
        scene.setOnKeyPressed(e -> {
            movement.getKeys().add(e.getCode());
            if (e.getCode() == KeyCode.SHIFT && !isShift)
                movement.setShift();
        });
        scene.setOnKeyReleased(e -> movement.getKeys().remove(e.getCode()));

        scene.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY && !isAttack) {
                isAttack = true;
                heroAnim.switchAnimation("attack", false);
            }
            if (e.getButton() == MouseButton.SECONDARY && !isShift)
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
                dt = (now - lastTime) / 1_000_000_000.0;
                lastTime = now;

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
                movement.update(scene, dt);
            }
        };
        loop.start();
    }
}
