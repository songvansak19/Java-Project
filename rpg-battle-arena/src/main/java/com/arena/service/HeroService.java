package com.arena.service;

import com.arena.model.Character;
import com.arena.model.Mage;
import com.arena.model.Warrior;
import java.util.ArrayList;
import java.util.List;

public class HeroService {
    private final ArrayList<Character> heroes = new ArrayList<>();

    // Create: type is "Warrior" or "Mage"
    public boolean createHero(String type, String name, String owner) {
        if (!validName(name)) return false;
        if (type.equalsIgnoreCase("Warrior")) return heroes.add(new Warrior(name.trim(), owner));
        if (type.equalsIgnoreCase("Mage")) return heroes.add(new Mage(name.trim(), owner));
        return false;
    }

    // Read
    public List<Character> getHeroesByUser(String owner) {
        List<Character> result = new ArrayList<>();
        for (Character h : heroes) {
            if (ownerOf(h).equals(owner)) result.add(h);
        }
        return result;
    }

    // Update
    public boolean updateHeroName(Character hero, String newName) {
        if (!validName(newName)) return false;
        hero.setName(newName.trim());
        return true;
    }

    // Delete
    public boolean deleteHero(Character hero) {
        return heroes.remove(hero);
    }

    // Most wins first
    public List<Character> getLeaderboard() {
        List<Character> result = new ArrayList<>(heroes);
        result.sort((a, b) -> winsOf(b) - winsOf(a));
        return result;
    }

    // Not empty, no commas, not already used
    private boolean validName(String name) {
        if (name == null || name.isBlank() || name.contains(",")) return false;
        for (Character h : heroes) {
            if (h.getName().equalsIgnoreCase(name.trim())) return false;
        }
        return true;
    }

    private String ownerOf(Character h) {
        return h instanceof Warrior w ? w.getOwnerUsername() : ((Mage) h).getOwnerUsername();
    }

    private int winsOf(Character h) {
        return h instanceof Warrior w ? w.getWin() : ((Mage) h).getWin();
    }
}