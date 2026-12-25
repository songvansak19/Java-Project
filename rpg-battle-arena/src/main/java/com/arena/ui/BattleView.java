package com.arena.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BattleView extends Pane {
    private Set<KeyCode> keys = new HashSet<>(); // Store all the keys pressed with no indexs + no duplicates.

    private final double SCALEX = 1;
    private final double SCALEY = 1;

    private final double BASE_SPEED = 300;
    private double speed = BASE_SPEED;

    private final double BASE_SPRINT = 1500;
    private double sprint = BASE_SPRINT;

    private ImageView imageView;

    private Rectangle hitbox;
    private final double HITBOX_W = 30;
    private final double HITBOX_H = 40;

    private Image idleImage = new Image("assets/heroes/Soldier_Idle.png", 0, 200, true, false);
    private Image walkImage = new Image("assets/heroes/Soldier_Walk.png", 0, 200, true, false);
    private Image attackImage = new Image("assets/heroes/Soldier_Attack01.png", 0, 200, true, false);

    private ArrayList<Rectangle2D> currentFrames;
    private ArrayList<Rectangle2D> idleFrames;
    private ArrayList<Rectangle2D> walkFrames;
    private ArrayList<Rectangle2D> attackFrames;

    private MapView mapView;

    private boolean isAttack = false;
    private boolean isShift = false;

    public BattleView() {
        mapView = new MapView();

        // gc.setImageSmoothing(false);
        imageView = new ImageView(idleImage);
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(100);
        imageView.setLayoutY(100);
        imageView.setSmooth(false);

        idleFrames = getFrames(idleImage);
        walkFrames = getFrames(walkImage);
        attackFrames = getFrames(attackImage);

        currentFrames = idleFrames;

        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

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

    public ArrayList<Rectangle2D> getFrames(Image image) {
        int size = (int) image.getHeight();
        ArrayList<Rectangle2D> frames = new ArrayList<>();
        for (int i = 0; i < (int) image.getWidth() / size; i++) {
            Rectangle2D frame = new Rectangle2D(size * i, 0, size, size);
            frames.add(frame);
        }
        return frames;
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
            keys.add(e.getCode());
            if (e.getCode() == KeyCode.SHIFT && !isShift)
                isShift = true;
        });
        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));

        scene.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY && !isAttack)
                isAttack = true;
            if (e.getButton() == MouseButton.SECONDARY && !isShift) 
                isShift = true;
        });

        AnimationTimer loop = new AnimationTimer() { // Alternative method beside While loop.
            private int frameIndex = 0;
            private long lastAnimaitonFrame = 0;
            private double lastTime = 0;
            private double dt;

            private void switchAnimation(Image image, ArrayList<Rectangle2D> frames) {
                if (imageView.getImage() != image)
                    frameIndex = 0;
                imageView.setImage(image);
                currentFrames = frames;
            }

            private void updateMovement() {
                double oldX = imageView.getLayoutX();
                double oldY = imageView.getLayoutY();

                // X direction
                if (keys.contains(KeyCode.W))
                    imageView.setLayoutY(imageView.getLayoutY() - speed * dt);
                if (keys.contains(KeyCode.S))
                    imageView.setLayoutY(imageView.getLayoutY() + speed * dt);
                hitbox.setLayoutY(imageView.getLayoutY());
                if (isCollision(hitbox)) {
                    imageView.setLayoutY(oldY);
                    hitbox.setLayoutY(oldY);
                }

                // Y direction
                if (keys.contains(KeyCode.A)) {
                    imageView.setLayoutX(imageView.getLayoutX() - speed * dt);
                    imageView.setScaleX(-SCALEX);
                }
                if (keys.contains(KeyCode.D)) {
                    imageView.setLayoutX(imageView.getLayoutX() + speed * dt);
                    imageView.setScaleX(SCALEX);
                }
                hitbox.setLayoutX(imageView.getLayoutX());
                if (isCollision(hitbox)) {
                    imageView.setLayoutX(oldX);
                    hitbox.setLayoutX(oldX);
                }

                if (isShift) {
                    speed = Math.max(sprint -= 10000 * dt, BASE_SPEED);
                    if (sprint <= 0) {
                        sprint = BASE_SPRINT;
                        speed = BASE_SPEED;
                        isShift = false;
                    }
                }
            }

            @Override
            public void handle(long now) {
                dt = (now - lastTime) / 1_000_000_000;
                lastTime = now;
                if (now - lastAnimaitonFrame >= 100_000_000L) {
                    frameIndex++;
                    if (frameIndex >= currentFrames.size()) {
                        frameIndex = 0;
                        isAttack = false;
                    }
                    lastAnimaitonFrame = now;
                }

                // Character state
                if (isAttack) {
                    switchAnimation(attackImage, attackFrames);
                } else if (keys.contains(KeyCode.W) || keys.contains(KeyCode.S) || keys.contains(KeyCode.A)
                        || keys.contains(KeyCode.D)) {
                    switchAnimation(walkImage, walkFrames);
                } else {
                    switchAnimation(idleImage, idleFrames);
                }
                imageView.setViewport(currentFrames.get(frameIndex));

                updateMovement();
            }
        };
        loop.start();
    }
}