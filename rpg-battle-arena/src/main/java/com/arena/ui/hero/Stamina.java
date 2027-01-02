package com.arena.ui.hero;

import javafx.scene.control.ProgressBar;

// Energy that is spent on an action and slowly grows back
public class Stamina {
    private static final double MAX = 100;
    private static final double REGROW_SPEED = 25; // per second
    private static final double REGROW_PAUSE = 0.5; // seconds to wait after using it

    private static final double BAR_WIDTH = 220;
    private static final double BAR_HEIGHT = 20;

    private double amount = MAX;
    private double pause = 0;
    private ProgressBar bar = new ProgressBar(1.0);

    public Stamina(String color) {
        bar.setPrefSize(BAR_WIDTH, BAR_HEIGHT);
        setColor(color);
    }

    public void setColor(String color) {
        bar.setStyle("-fx-accent: " + color + ";");
    }
    
    // Returns false if there is not enough stamina
    public boolean use(double cost) {
        if (amount < cost) {
            return false;
        }
        amount -= cost;
        pause = REGROW_PAUSE;
        return true;
    }

    public void fill() {
        amount = MAX;
    }

    public void update(double dt) {
        if (pause > 0) {
            pause -= dt;
        } else {
            amount = Math.min(amount + REGROW_SPEED * dt, MAX);
        }
        bar.setProgress(amount / MAX);
    }

    public ProgressBar getBar() {
        return bar;
    }
}
