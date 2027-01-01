package com.arena.ui;

import javafx.scene.image.Image;

// The three kinds of fireballs the Mage can shoot
public enum FireBallType {
    NORMAL("Fire_Spell.png", 48), // left click
    BLUE("Fire_Spell_Blue.png", 72), // left click during the blue fire
    BIG("Fire_Spell.png", 80); // Fire Ring

    // Loaded once and shared by every fireball of this kind
    private final Image image;
    private final double size;

    FireBallType(String fileName, double size) {
        this.image = new Image("assets/heroes/" + fileName, 0, size, true, false);
        this.size = size;
    }

    public Image getImage() {
        return image;
    }

    public double getSize() {
        return size;
    }
}
