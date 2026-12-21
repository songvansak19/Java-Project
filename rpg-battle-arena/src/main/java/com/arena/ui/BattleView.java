package com.arena.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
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

    private final double SCALEX = 1;
    private final double SCALEY = 1;

    private final double BASE_SPEED = 0.5;
    private double speed = BASE_SPEED;

    private final double BASE_SPRINT = 4;
    private double sprint = BASE_SPRINT;

    private ImageView imageView;

    private Rectangle hitbox;
    private final double HITBOX_W = 30;
    private final double HITBOX_H = 40;

    private Image idleImage = new Image("assets/heroes/Soldier_Idle.png", 0, 200, true, false);
    private Image walkImage = new Image("assets/heroes/Soldier_Walk.png", 0, 200, true, false);
    private Image attackImage = new Image("assets/heroes/Soldier_Attack01.png", 0, 200, true, false);
    private Image tileset = new Image("assets/backgrounds/Dungeon_Tileset.png");

    private ArrayList<Rectangle2D> currentFrames;
    private ArrayList<Rectangle2D> idleFrames;
    private ArrayList<Rectangle2D> walkFrames;
    private ArrayList<Rectangle2D> attackFrames;

    private ArrayList<Rectangle2D> floors;
    private ArrayList<Rectangle2D> Twall;
    private ArrayList<Rectangle2D> Bwall;
    private ArrayList<Rectangle2D> Lwall;
    private ArrayList<Rectangle2D> Rwall;
    private ArrayList<Rectangle2D> LBcorner;
    private ArrayList<Rectangle2D> RBcorner;

    private ArrayList<Rectangle> Walls = new ArrayList<>();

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
        
        floors = getTiles(6, 0, 4, 3);
        Twall = getTiles(1, 0, 4, 1);
        Bwall = getTiles(1, 4, 4, 1);
        Lwall = getTiles(0, 0, 1, 4);
        Rwall = getTiles(5, 0, 1, 4);
        LBcorner = getTiles(0, 4, 1, 1);
        RBcorner = getTiles(5, 4, 1, 1);

        drawMap();

        currentFrames = idleFrames;

        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

        getChildren().add(mapCanvas);
        getChildren().add(hitbox);
        getChildren().add(imageView);
    }

    public void DrawImage(ArrayList<Rectangle2D> walls, int row, int col, double TILE_SIZE) {
        Rectangle2D tile = walls.get((int) Math.floor(Math.random() * walls.size()));
        gc.drawImage(tileset, tile.getMinX(), tile.getMinY(), tile.getWidth(), tile.getHeight(),
                col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);

    }

    public void drawMap() {
        final double TILE_SIZE = 50.0;
        Map<Integer, ArrayList<Rectangle2D>> walls = Map.of(0, Twall, 1, floors, 2, Lwall, 3, Rwall,
                4, Bwall, 5, LBcorner, 6, RBcorner);

        int[][] map = {
                { 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
                { 5, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 6 }
        };

        mapCanvas.setWidth(Math.min(1280, map[0].length * TILE_SIZE));
        mapCanvas.setHeight(Math.min(720 + 20, map.length * TILE_SIZE + 20));

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length; col++) {
                DrawImage(walls.get(map[row][col]), row, col, TILE_SIZE);
                if (map[row][col] != 1) {
                    Walls.add(new Rectangle(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE));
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

    public ArrayList<Rectangle2D> getTiles(int x, int y, int width, int height) {
        ArrayList<Rectangle2D> tiles = new ArrayList<>();
        for (int i = y; i < height + y; i++) {
            for (int j = x; j < width + x; j++) {
                tiles.add(new Rectangle2D(j * 16, i * 16, 16, 16));
            }
        }
        return tiles;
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
        for (Rectangle w : Walls) {
            if (w.getBoundsInParent().intersects(hitbox.getBoundsInParent()))
                return true;
        }
        return false;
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
                if (isCollision(hitbox)) {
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
                if (isCollision(hitbox)) {
                    imageView.setLayoutX(oldX);
                    hitbox.setLayoutX(oldX);
                }

                if (isShift) {
                    speed = Math.max(sprint -= 0.1, BASE_SPEED);
                    if (sprint <= 0) {
                        sprint = BASE_SPRINT;
                        speed = 1;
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