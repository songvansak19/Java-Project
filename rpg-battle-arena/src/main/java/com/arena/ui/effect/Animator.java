package com.arena.ui.effect;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

public class Animator {
    private ImageView target;
    private Map<String, Image> images = new HashMap<>();

    private String currentName;
    private int frameIndex = 0;
    private boolean loop = true;
    private boolean finished = false;
    private long lastAnimationFrame = 0;
    private long frameTime = 100; // milliseconds per frame

    // JavaFX blurs small pictures when it makes them bigger. So a sharp animator enlarges them itself.
    private final double SHARP_SIZE = 640; // about this many pixels
    private boolean isSharp = false;
    private WritableImage bigPicture;
    private int[] bigPixels;
    private Image shownImage;
    private int shownIndex;

    public Animator(ImageView target) {
        this.target = target;
    }

    // For characters. Small things that appear all the time, like fireballs, don't need it.
    public void makeSharp() {
        isSharp = true;
    }

    public void addAnimation(String name, Image image) {
        images.put(name, image);
    }

    public void switchAnimation(String name, boolean loop) {
        // Ignore if already playing this animation (and not finished)
        if (name.equals(currentName) && !finished) {
            return;
        }
        // In case the animation does not exist!
        if (!images.containsKey(name)) {
            return;
        }

        this.currentName = name;
        this.loop = loop;
        this.finished = false;
        this.frameIndex = 0;
        this.lastAnimationFrame = 0;

        showPicture();
    }

    public void update(long now) {
        if (currentName == null || finished) {
            return;
        }

        double size = images.get(currentName).getHeight();
        int frames = (int) (images.get(currentName).getWidth() / size);

        if (lastAnimationFrame == 0) {
            lastAnimationFrame = now;
            return;
        }

        if (now - lastAnimationFrame >= frameTime * 1_000_000L) {
            frameIndex++;
            if (frameIndex >= frames) {
                if (loop) {
                    frameIndex = 0;
                } else {
                    frameIndex = frames - 1;
                    finished = true;
                }
            }
            showPicture();
            lastAnimationFrame = now;
        }
    }

    // Show one picture of an animation, for when the time doesn't decide which one
    public void showFrame(String name, int index) {
        currentName = name;
        frameIndex = index;
        finished = true; // so update() doesn't change the picture
        showPicture();
    }

    // The pixels of the picture that is shown now, in its small size
    public int[] getPixels() {
        int size = (int) shownImage.getHeight();
        int[] pixels = new int[size * size];
        shownImage.getPixelReader().getPixels(shownIndex * size, 0, size, size, PixelFormat.getIntArgbInstance(),
                pixels, 0, size);
        return pixels;
    }

    private void showPicture() {
        Image image = images.get(currentName);
        if (image == shownImage && frameIndex == shownIndex)
            return; // it is already there
        shownImage = image;
        shownIndex = frameIndex;
        int size = (int) image.getHeight();
        if (isSharp) {
            showBigPicture(image, size);
        } else {
            target.setImage(image);
            target.setViewport(new Rectangle2D(frameIndex * size, 0, size, size));
        }
    }

    // Every pixel becomes a square of the same color
    private void showBigPicture(Image image, int size) {
        int times = Math.max((int) Math.round(SHARP_SIZE / size), 1);
        int bigSize = size * times;
        int[] pixels = new int[size * size];
        image.getPixelReader().getPixels(frameIndex * size, 0, size, size, PixelFormat.getIntArgbPreInstance(), pixels,
                0, size);

        if (bigPicture == null || bigPicture.getWidth() != bigSize) {
            bigPicture = new WritableImage(bigSize, bigSize);
            bigPixels = new int[bigSize * bigSize];
        }
        for (int y = 0; y < size; y++) {
            int row = y * times * bigSize; // where the first big row of this small row starts
            for (int x = 0; x < size; x++) {
                Arrays.fill(bigPixels, row + x * times, row + (x + 1) * times, pixels[y * size + x]);
            }
            for (int i = 1; i < times; i++) { // the other rows are copies of it
                System.arraycopy(bigPixels, row, bigPixels, row + i * bigSize, bigSize);
            }
        }
        bigPicture.getPixelWriter().setPixels(0, 0, bigSize, bigSize, PixelFormat.getIntArgbPreInstance(), bigPixels, 0,
                bigSize);
        target.setImage(bigPicture);
        if (target.getFitWidth() == 0) { // show it as big as the small picture
            target.setFitWidth(size);
            target.setFitHeight(size);
        }
    }

    public void setFrameTime(long milliseconds) {
        frameTime = milliseconds;
    }

    public boolean isFinished() {
        return finished;
    }

    public String getCurrentName() {
        return currentName;
    }

    public int getFrameIndex() {
        return frameIndex;
    }

    public void setFrameIndex(int index) {
        frameIndex = index;
    }
}
