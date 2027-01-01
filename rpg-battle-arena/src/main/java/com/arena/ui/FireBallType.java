package com.arena.ui;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;

// The three kinds of fireballs the Mage can shoot, and the big one of the Dragon
public enum FireBallType {
    NORMAL("Fire_Spell.png", 48, "#ffffff", "#fee761", "#feae34", "#b5311c"), // left click
    BLUE("Fire_Spell_Blue.png", 72, "#ffffff", "#2ce8f5", "#0099db", "#124e89"), // left click during the blue fire
    BIG("Fire_Spell.png", 80, "#ffffff", "#fee761", "#feae34", "#b5311c"), // Fire Ring
    DRAGON("Fire_Spell.png", 136, "#ffffff", "#fee761", "#feae34", "#b5311c"); // from the Dragon, in the air

    // Loaded once and shared by every fireball of this kind
    private final Image image;
    private final double size;
    private final Color[] colors; // for its flames, from hot to cold

    FireBallType(String fileName, double size, String... colorNames) {
        this.image = new Image("assets/heroes/" + fileName, 0, size, true, false);
        this.size = size;
        colors = new Color[colorNames.length];
        for (int i = 0; i < colors.length; i++) {
            colors[i] = Color.web(colorNames[i]);
        }
    }

    public Image getImage() {
        return image;
    }

    public double getSize() {
        return size;
    }

    public Color[] getColors() {
        return colors;
    }
}
