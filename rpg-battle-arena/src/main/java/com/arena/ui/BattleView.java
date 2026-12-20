package com.arena.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BattleView extends Pane {
    private Set<KeyCode> keys = new HashSet<>(); // Store all the keys pressed with no indexs + no duplicates.
    private Canvas mapCanvas = new Canvas();
    private GraphicsContext gc = mapCanvas.getGraphicsContext2D();

    private final double SCALEX = 1.5;
    private final double SCALEY = 1.5;
    private double speed = 0.25;
    private double sprint = 1;
    private ImageView imageView;
    private Rectangle hitbox;
    private Rectangle wall;

    private Image idleImage = new Image("assets/heroes/Soldier_Idle.png");
    private Image walkImage = new Image("assets/heroes/Soldier_Walk.png");
    private Image attackImage = new Image("assets/heroes/Soldier_Attack01.png");
    private Image tileset = new Image("assets/backgrounds/Dungeon_Tileset.png");

    private ArrayList<Rectangle2D> currentFrames;
    private ArrayList<Rectangle2D> idleFrames;
    private ArrayList<Rectangle2D> walkFrames;
    private ArrayList<Rectangle2D> attackFrames;
    private ArrayList<Rectangle2D> floorFrames;
    private int frameIndex = 0;
    private long lastTimer = 0;

    private boolean isAttack = false;
    private boolean isShift = false;

    public BattleView() {
        gc.setImageSmoothing(false);

        imageView = new ImageView(idleImage);
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(100);
        imageView.setLayoutY(100);
        imageView.setSmooth(false);

        idleFrames = getFrames(idleImage);
        walkFrames = getFrames(walkImage);
        attackFrames = getFrames(attackImage);
        floorFrames = getTiles(3, 10);

        map();

        currentFrames = idleFrames;

        hitbox = new Rectangle(35, 32.5, 30, 35);
        hitbox.setFill(Color.TRANSPARENT);

        wall = new Rectangle(400, 100, 30, 200);

        getChildren().add(mapCanvas);
        getChildren().add(hitbox);
        getChildren().add(wall);
        getChildren().add(imageView);
    }

    public void map() {
        final double TILE_SIZE = 50.0;
        int[][] map = {
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }
        };

        mapCanvas.setWidth(Math.min(1280, map[0].length * TILE_SIZE));
        mapCanvas.setHeight(Math.min(720, map.length * TILE_SIZE));

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length; col++) {
                if (map[row][col] == 1) {
                    Rectangle2D tile = floorFrames.get((int) Math.floor(Math.random() * floorFrames.size()));
                    gc.drawImage(tileset, tile.getMinX(), tile.getMinY(), tile.getWidth(), tile.getHeight(),
                            col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
            }
        }
    }

    public double getMapWidth() {
        return mapCanvas.getWidth();
    }

    public double getMapHeight() {
        return mapCanvas.getHeight();
    }

    public ArrayList<Rectangle2D> getTiles(int row, int col) {
        ArrayList<Rectangle2D> tiles = new ArrayList<>();
        for (int i = 0; i < row; i++) {
            for (int j = 6; j < col; j++) {
                tiles.add(new Rectangle2D(j * 16, i * 16, 16, 16));
            }
        }
        return tiles;
    }

    public ArrayList<Rectangle2D> getFrames(Image image) {
        int x = 100;
        ArrayList<Rectangle2D> frames = new ArrayList<>();
        for (int i = 0; i < (int) image.getWidth() / 100; i++) {
            Rectangle2D frame = new Rectangle2D(x * i, 0, 100, 100);
            frames.add(frame);
        }
        return frames;
    }

    public boolean isCollision(Rectangle hitwall, Rectangle wall) {
        return hitwall.getBoundsInParent().intersects(wall.getBoundsInParent());
    }

    public void update(Scene scene) {
        scene.setOnKeyPressed(e -> {
            keys.add(e.getCode());
            if (e.getCode() == KeyCode.J && !isAttack)
                isAttack = true;
            if (e.getCode() == KeyCode.SHIFT && !isShift)
                isShift = true;
        });
        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));

        AnimationTimer loop = new AnimationTimer() { // Alternative method beside While loop.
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
                    imageView.setLayoutY(imageView.getLayoutY() - speed);
                if (keys.contains(KeyCode.S))
                    imageView.setLayoutY(imageView.getLayoutY() + speed);
                hitbox.setLayoutY(imageView.getLayoutY());
                if (isCollision(hitbox, wall)) {
                    imageView.setLayoutY(oldY);
                    hitbox.setLayoutY(oldY);
                }

                // Y direction
                if (keys.contains(KeyCode.A)) {
                    imageView.setLayoutX(imageView.getLayoutX() - speed);
                    imageView.setScaleX(-SCALEX);
                }
                if (keys.contains(KeyCode.D)) {
                    imageView.setLayoutX(imageView.getLayoutX() + speed);
                    imageView.setScaleX(SCALEX);
                }
                hitbox.setLayoutX(imageView.getLayoutX());
                if (isCollision(hitbox, wall)) {
                    imageView.setLayoutX(oldX);
                    hitbox.setLayoutX(oldX);
                }

                if (isShift) {
                    speed = Math.max(sprint -= 0.0075, 0.25);
                    if (sprint <= 0) {
                        sprint = 1;
                        speed = 0.25;
                        isShift = false;
                    }
                }
            }

            @Override
            public void handle(long now) {
                if (lastTimer == 0) {
                    lastTimer = now;
                    return;
                }
                if (now - lastTimer >= 100_000_000L) {
                    frameIndex++;
                    if (frameIndex >= currentFrames.size()) {
                        frameIndex = 0;
                        isAttack = false;
                    }
                    lastTimer = now;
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