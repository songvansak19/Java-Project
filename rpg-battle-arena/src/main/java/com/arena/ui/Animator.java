package com.arena.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Animator {
    private ImageView target;
    private Map<String, Image> images = new HashMap<>();
    private Map<String, ArrayList<Rectangle2D>> states = new HashMap<>();
    private String currentName;

    private int frameIndex = 0;
    private boolean loop = false;
    private boolean finished = false;

    private long lastAnimaitonFrame = 0;

    public Animator(ImageView target) {
        this.target = target;
    }

    public void addAnimation(String name, Image image) {
        images.put(name, image);
        int size = (int) image.getHeight();
        ArrayList<Rectangle2D> frames = new ArrayList<>();
        for (int i = 0; i < (int) image.getWidth() / size; i++) {
            Rectangle2D frame = new Rectangle2D(size * i, 0, size, size);
            frames.add(frame);
        }
        states.put(name, frames);
    }

    public void switchAnimation(String name, boolean loop) {
        if (loop) currentName = name;
    }

    public void update(long now) {
        if (now - lastAnimaitonFrame >= 100_000_000L) {
            frameIndex++;
            lastAnimaitonFrame = now;
        }
    }

    public boolean isFinished() {
        return isFinished();
    }

    public String getCurrentName() {
        return currentName;
    }
}
