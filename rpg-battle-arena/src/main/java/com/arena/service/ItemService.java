package com.arena.service;
import com.arena.model.Character;
import com.arena.model.Mage;
import com.arena.model.Warrior;

import com.arena.model.Item;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ItemService {
    private final HashMap<String, Item> items = new HashMap<>();

    // Create (no duplicate ID or name)
    public boolean addItem(Item item) {
        if (items.containsKey(item.getId()) || nameTaken(item.getName(), item.getId())) {
            return false;
        }
        items.put(item.getId(), item);
        return true;
    }

    // Read
    public List<Item> viewAllItems() {
        return new ArrayList<>(items.values());
    }

    // Update
    public boolean updateItem(String id, String name, String category, int price, int bonusAtk) {
        if (!items.containsKey(id) || nameTaken(name, id)) {
            return false;
        }
        items.put(id, new Item(id, name, category, price, bonusAtk));
        return true;
    }

    // Delete
    public boolean deleteItem(String id) {
        return items.remove(id) != null;
    }

    // Basic search
    public Item searchById(String id) {
        return items.get(id);
    }

    public List<Item> searchByName(String name) {
        List<Item> result = new ArrayList<>();
        for (Item i : items.values()) {
            if (i.getName().toLowerCase().contains(name.trim().toLowerCase())) result.add(i);
        }
        return result;
    }

    public List<Item> searchByCategory(String category) {
        return advancedSearch(category, 0, Integer.MAX_VALUE, 0);
    }

    // Advanced search (blank category means any)
    public List<Item> advancedSearch(String category, int minPrice, int maxPrice, int minAtk) {
        List<Item> result = new ArrayList<>();
        for (Item i : items.values()) {
            boolean categoryOk = category.isBlank() || i.getCategory().equalsIgnoreCase(category.trim());
            if (categoryOk && i.getPrice() >= minPrice && i.getPrice() <= maxPrice
                    && i.getBonusAtk() >= minAtk) {
                result.add(i);
            }
        }
        return result;
    }

        // Buy and equip: the new item replaces the old one
    public boolean buyItem(Character hero, String itemId) {
        Item item = items.get(itemId);
        if (item == null) return false;

        String equipped;
        if (hero instanceof Warrior w) equipped = w.getEquippedItemName();
        else equipped = ((Mage) hero).getEquippedItemName();
        if (item.getName().equals(equipped)) return false; // already equipped

        boolean paid;
        if (hero instanceof Warrior w) paid = w.spendGold(item.getPrice());
        else paid = ((Mage) hero).spendGold(item.getPrice());
        if (!paid) return false; // not enough gold

        int oldBonus = 0;
        for (Item i : items.values()) {
            if (i.getName().equals(equipped)) oldBonus = i.getBonusAtk();
        }
        hero.setAttack(hero.getAttack() - oldBonus + item.getBonusAtk());

        if (hero instanceof Warrior w) w.setEquippedItemName(item.getName());
        else ((Mage) hero).setEquippedItemName(item.getName());
        return true;
    }

    private boolean nameTaken(String name, String ownId) {
        for (Item i : items.values()) {
            if (!i.getId().equals(ownId) && i.getName().equalsIgnoreCase(name.trim())) return true;
        }
        return false;
    }

    
}