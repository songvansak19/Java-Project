package com.arena.ui.knight;

import java.util.Arrays;

import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

// Turns a picture of the Frostfire Knight into a crystal, like a cut gem (see IceCopy).
// We choose about 30 random points on him, and every pixel belongs to the nearest point. So we get about 30 facets.
public class IceCrystal {
    // From dark to bright ice. ff at the beginning: not transparent.
    private final int[] COLORS = { 0xff123a8c, 0xff1c58bc, 0xff2f80de, 0xff58acf4, 0xff8ed6fc, 0xffc8f1ff, 0xffffffff };
    private final int WHITE = 0xffffffff;
    private final int EDGE = 0xffd9f6ff; // between two facets
    private final int OUTLINE = 0xff8fd6ff; // at the lower and right side of him. The other sides are white.
    public static final int SOLID = 200; // from 0 to 255: his shadow is less solid than this, and doesn't freeze

    public static final int SIZE = 256; // pixels of his picture
    private final int TIMES = 3; // every pixel is drawn as a square of 3 x 3, so it looks sharp (like in Animator)
    private final int FACETS = 30;
    private final int FACET_SPACE = 13; // pixels: two points are at least so far apart
    private final double SHINE_WIDTH = 9; // pixels to both sides of the band of light

    // A part of the picture, in pixels
    public static class Box {
        private int left = SIZE, top = SIZE, right = -1, bottom = -1;

        private void add(int x, int y) {
            left = Math.min(left, x);
            right = Math.max(right, x);
            top = Math.min(top, y);
            bottom = Math.max(bottom, y);
        }

        // In a mirrored picture it is at the other side
        public int getLeft(boolean isMirrored) {
            return isMirrored ? SIZE - 1 - right : left;
        }

        public int getTop() {
            return top;
        }

        public int getWidth() {
            return right - left + 1;
        }

        public int getHeight() {
            return bottom - top + 1;
        }
    }

    private final int[] facets = new int[SIZE * SIZE]; // the facet of each pixel, or -1 where there is no ice
    private final double[] brightness = new double[SIZE * SIZE]; // of each pixel, from 0 to 1
    private int count = 0; // how many facets we have
    private final int[] pointX = new int[FACETS];
    private final int[] pointY = new int[FACETS];
    private final double[] light = new double[FACETS]; // some facets are brighter than others
    private final Box[] boxes = new Box[FACETS]; // the part of the picture where each facet is
    private final Box wholeBox = new Box(); // and where all of them are

    // pixels: the picture of the knight, row by row
    public IceCrystal(int[] pixels) {
        for (int i = 0; i < pixels.length; i++) {
            boolean isSolid = pixels[i] >>> 24 >= SOLID;
            facets[i] = isSolid ? 0 : -1;
            if (isSolid) {
                int red = pixels[i] >> 16 & 255;
                int green = pixels[i] >> 8 & 255;
                int blue = pixels[i] & 255;
                brightness[i] = Math.sqrt((red + green + blue) / 765.0);
            }
        }
        choosePoints();
        makeFacets();
    }

    private void choosePoints() {
        for (int tries = 0; tries < 3000 && count < FACETS; tries++) {
            int x = (int) (Math.random() * SIZE);
            int y = (int) (Math.random() * SIZE);
            if (!isIce(x, y))
                continue;
            if (count > 0 && getDistance(x, y, findNearest(x, y)) < FACET_SPACE * FACET_SPACE)
                continue;
            pointX[count] = x;
            pointY[count] = y;
            light[count] = ((int) (Math.random() * 3) - 1) * 0.6; // -0.6, 0 or 0.6
            boxes[count] = new Box();
            count++;
        }
    }

    private void makeFacets() {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (isIce(x, y)) {
                    int facet = findNearest(x, y);
                    facets[y * SIZE + x] = facet;
                    boxes[facet].add(x, y);
                    wholeBox.add(x, y);
                }
            }
        }
    }

    private int findNearest(int x, int y) {
        int nearest = 0;
        for (int i = 1; i < count; i++) {
            if (getDistance(x, y, i) < getDistance(x, y, nearest))
                nearest = i;
        }
        return nearest;
    }

    // The distance multiplied by itself. To find the nearest point, we don't need the slow square root.
    private int getDistance(int x, int y, int point) {
        int dx = x - pointX[point];
        int dy = y - pointY[point];
        return dx * dx + dy * dy;
    }

    private int getFacet(int x, int y) {
        boolean isInside = x >= 0 && y >= 0 && x < SIZE && y < SIZE;
        return isInside ? facets[y * SIZE + x] : -1;
    }

    private boolean isIce(int x, int y) {
        return getFacet(x, y) >= 0;
    }

    // ---- Drawing ----

    // shine: where the band of light is, in pixels. isCracking: all edges are white and thick.
    public Image drawAll(double shine, boolean isCracking) {
        return draw(wholeBox, -1, shine, isCracking);
    }

    public Image drawFacet(int facet) {
        return draw(boxes[facet], facet, -SIZE, false);
    }

    // onlyFacet: -1 draws all of them
    private Image draw(Box box, int onlyFacet, double shine, boolean isCracking) {
        int width = box.getWidth() * TIMES;
        int height = box.getHeight() * TIMES;
        int[] pixels = new int[width * height];
        for (int y = 0; y < box.getHeight(); y++) {
            int row = y * TIMES * width; // where the first big row of this small row starts
            for (int x = 0; x < box.getWidth(); x++) {
                int facet = getFacet(box.left + x, box.top + y);
                if (facet >= 0 && (onlyFacet < 0 || facet == onlyFacet))
                    Arrays.fill(pixels, row + x * TIMES, row + (x + 1) * TIMES,
                            getColor(box.left + x, box.top + y, shine, isCracking));
            }
            for (int i = 1; i < TIMES; i++) // the other big rows are copies of it
                System.arraycopy(pixels, row, pixels, row + i * width, width);
        }
        WritableImage picture = new WritableImage(width, height);
        picture.getPixelWriter().setPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);
        return picture;
    }

    private int getColor(int x, int y, double shine, boolean isCracking) {
        if (!isIce(x - 1, y) || !isIce(x, y - 1))
            return WHITE;
        if (!isIce(x + 1, y) || !isIce(x, y + 1))
            return OUTLINE;
        if (isEdge(x, y))
            return isCracking ? WHITE : EDGE;
        if (isCracking && (isEdge(x - 1, y) || isEdge(x, y - 1)))
            return WHITE;

        // Each facet is bright at its upper left side and dark at the lower right one
        int facet = getFacet(x, y);
        double level = brightness[y * SIZE + x] * 5.6 - 0.45 + light[facet];
        double lowerRight = (x - pointX[facet]) * 0.7 + (y - pointY[facet]) * 0.8;
        if (lowerRight < -2)
            level += 0.9;
        else if (lowerRight > 3)
            level -= 0.6;
        if (Math.abs(x + y * 0.55 - shine) < SHINE_WIDTH)
            level += 2.2;
        if (isCracking)
            level += 0.8;
        return COLORS[(int) Math.max(0, Math.min(Math.round(level), COLORS.length - 1))];
    }

    // Does another facet start right next to this pixel?
    private boolean isEdge(int x, int y) {
        int facet = getFacet(x, y);
        return isIce(x + 1, y) && getFacet(x + 1, y) != facet || isIce(x, y + 1) && getFacet(x, y + 1) != facet;
    }

    // ---- For IceCopy ----

    public int getFacetCount() {
        return count;
    }

    public Box getBox() {
        return wholeBox;
    }

    public Box getFacetBox(int facet) {
        return boxes[facet];
    }
}
