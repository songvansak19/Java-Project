package com.arena.ui;

import java.util.ArrayList;
import java.util.Map;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;

public class MapView {
    private Image tileset = new Image("assets/backgrounds/Dungeon_Tileset.png");
    private Canvas canvas = new Canvas();
    private GraphicsContext gc = canvas.getGraphicsContext2D();

    private ArrayList<Rectangle> wallHitbox = new ArrayList<>();
    private ArrayList<Rectangle2D> floors, Twall, Bwall, Lwall, Rwall, LBcorner, RBcorner;
    private ArrayList<Rectangle2D> innerLeft, innerMiddle, innerRight;

    private final double TILE_SIZE = 50;

    // 1 = floor, 7 8 9 = left end, middle and right end of an inner wall,
    // 10 11 12 = the same inner wall upside down, others = outer walls
    // Closed block: 7 8 9 above 10 11 12
    // Column: 7 9 on top, 3 2 for each row between, 10 12 at the bottom
    private int[][] map = {
            { 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 7, 9, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 3, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 3, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 10, 12, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 7, 8, 8, 9, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 10, 11, 11, 12, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3 },
            { 5, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 6 }
    };

    public MapView() {
        gc.setImageSmoothing(false);
        floors = getTiles(6, 0, 4, 3);
        Twall = getTiles(1, 0, 4, 1);
        Bwall = getTiles(1, 4, 4, 1);
        Lwall = getTiles(0, 0, 1, 4);
        Rwall = getTiles(5, 0, 1, 4);
        LBcorner = getTiles(0, 4, 1, 1);
        RBcorner = getTiles(5, 4, 1, 1);
        innerLeft = getTiles(0, 5, 1, 1);
        innerMiddle = getTiles(1, 5, 2, 1);
        innerRight = getTiles(3, 5, 1, 1);

        Map<Integer, ArrayList<Rectangle2D>> walls = Map.of(0, Twall, 1, floors, 2, Lwall, 3, Rwall,
                4, Bwall, 5, LBcorner, 6, RBcorner,
                7, innerLeft, 8, innerMiddle, 9, innerRight);

        canvas.setWidth(map[0].length * TILE_SIZE);
        canvas.setHeight(map.length * TILE_SIZE);
        gc.setImageSmoothing(false);

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length; col++) {
                if (map[row][col] >= 10) {
                    drawFlipped(walls.get(map[row][col] - 3), row, col); // 10 11 12 use the tiles of 7 8 9
                } else {
                    DrawImage(walls.get(map[row][col]), row, col, TILE_SIZE);
                }
                if (map[row][col] != 1) {
                    wallHitbox.add(new Rectangle(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE));
                }
            }
        }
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

    public void DrawImage(ArrayList<Rectangle2D> walls, int row, int col, double TILE_SIZE) {
        Rectangle2D tile = walls.get((int) Math.floor(Math.random() * walls.size()));
        gc.drawImage(tileset, tile.getMinX(), tile.getMinY(), tile.getWidth(), tile.getHeight(),
                col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);

    }

    // Same as DrawImage, but upside down (a negative height flips the picture)
    private void drawFlipped(ArrayList<Rectangle2D> walls, int row, int col) {
        Rectangle2D tile = walls.get((int) (Math.random() * walls.size()));
        gc.drawImage(tileset, tile.getMinX(), tile.getMinY(), tile.getWidth(), tile.getHeight(),
                col * TILE_SIZE, (row + 1) * TILE_SIZE, TILE_SIZE, -TILE_SIZE);
    }

    public ArrayList<Rectangle> getWalls() {
        return wallHitbox;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
