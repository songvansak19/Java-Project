package com.arena.ui;

import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Animator {
    private ImageView target;
    private Map<String, Image> images = new HashMap<>();

    private String currentName;
    private int frameIndex = 0;
    private boolean loop = true;
    private boolean finished = false;
    private long lastAnimationFrame = 0;
    private long frameTime = 100; // milliseconds per frame

    public Animator(ImageView target) {
        this.target = target;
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

        Image img = images.get(name);
        double size = img.getHeight();
        target.setImage(img);
        target.setViewport(new Rectangle2D(0, 0, size, size));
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
            target.setViewport(new Rectangle2D(frameIndex * size, 0, size, size));
            lastAnimationFrame = now;
        }
    }

    // Show one picture of an animation, for when the time doesn't decide which one
    public void showFrame(String name, int index) {
        switchAnimation(name, false);
        frameIndex = index;
        double size = images.get(currentName).getHeight();
        target.setViewport(new Rectangle2D(frameIndex * size, 0, size, size));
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
