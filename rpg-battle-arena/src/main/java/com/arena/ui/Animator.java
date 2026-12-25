package com.arena.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Animator {
    private static final long FRAME_DURATION_NS = 100_000_000L; // 100ms (10 FPS)

    private final ImageView target;
    private final Map<String, Image> images = new HashMap<>();
    private final Map<String, ArrayList<Rectangle2D>> states = new HashMap<>();

    private String currentName;
    private int frameIndex = 0;
    private boolean loop = true;
    private boolean finished = false;
    private long lastAnimationFrame = 0;

    public Animator(ImageView target) {
        this.target = target;
    }

    public void addAnimation(String name, Image image) {
        images.put(name, image);
        int size = (int) image.getHeight();
        ArrayList<Rectangle2D> frames = new ArrayList<>();
        for (int i = 0; i < (int) image.getWidth() / size; i++) {
            frames.add(new Rectangle2D(size * i, 0, size, size));
        }
        states.put(name, frames);
    }

    public void switchAnimation(String name, boolean loop) {
        // Ignore if already playing this animation (and not finished)
        if (name.equals(currentName) && !finished) {
            return;
        }
        if (!images.containsKey(name)) {
            return;
        }

        this.currentName = name;
        this.loop = loop;
        this.finished = false;
        this.frameIndex = 0;
        this.lastAnimationFrame = 0;

        target.setImage(images.get(name));
        target.setViewport(states.get(name).get(0));
    }

    public void update(long now) {
        if (currentName == null || finished) {
            return;
        }
        if (lastAnimationFrame == 0) {
            lastAnimationFrame = now;
            return;
        }
        if (now - lastAnimationFrame >= FRAME_DURATION_NS) {
            ArrayList<Rectangle2D> frames = states.get(currentName);
            frameIndex++;
            if (frameIndex >= frames.size()) {
                if (loop) {
                    frameIndex = 0;
                } else {
                    frameIndex = frames.size() - 1;
                    finished = true;
                }
            }
            target.setViewport(frames.get(frameIndex));
            lastAnimationFrame = now;
        }
    }

    public boolean isFinished() {
        return finished;
    }

    public String getCurrentName() {
        return currentName;
    }
}
