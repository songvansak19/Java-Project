package com.arena.service;

import com.arena.model.Character;
import com.arena.model.Item;
import com.arena.model.Mage;
import com.arena.model.Warrior;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ItemService {
    private final HashMap<String, Item> items = new HashMap<>();
    private final HashMap<Character, Integer> appliedBonus = new HashMap<>();
    private final HashMap<Character, List<Item>> inventory = new HashMap<>();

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

    // Buy: pay once, the item goes to the inventory
    public boolean buyItem(Character hero, String itemId) {
        Item item = items.get(itemId);
        if (item == null || owns(hero, itemId)) return false;

        boolean paid;
        if (hero instanceof Warrior w) paid = w.spendGold(item.getPrice());
        else paid = ((Mage) hero).spendGold(item.getPrice());
        if (!paid) return false; // not enough gold

        inventory.computeIfAbsent(hero, h -> new ArrayList<>()).add(item);
        return true;
    }

    public List<Item> getInventory(Character hero) {
        return new ArrayList<>(inventory.getOrDefault(hero, new ArrayList<>()));
    }

    public boolean owns(Character hero, String itemId) {
        for (Item i : getInventory(hero)) {
            if (i.getId().equals(itemId)) return true;
        }
        return false;
    }

    // Equip an owned item: it replaces the old one
    public boolean equipItem(Character hero, Item item) {
        if (!getInventory(hero).contains(item)) return false;
        unequip(hero);
        hero.setAttack(hero.getAttack() + item.getBonusAtk());
        appliedBonus.put(hero, item.getBonusAtk());
        setEquipped(hero, item.getName());
        return true;
    }

    public void unequip(Character hero) {
        hero.setAttack(hero.getAttack() - appliedBonus.getOrDefault(hero, 0));
        appliedBonus.remove(hero);
        setEquipped(hero, "None");
    }

    // Remove from the inventory only, never from the shop
    public boolean discardItem(Character hero, Item item) {
        if (!getInventory(hero).contains(item)) return false;
        if (item.getName().equals(getEquipped(hero))) unequip(hero);
        return inventory.get(hero).remove(item);
    }

    public String getEquipped(Character hero) {
        if (hero instanceof Warrior w) return w.getEquippedItemName();
        return ((Mage) hero).getEquippedItemName();
    }

    private void setEquipped(Character hero, String name) {
        if (hero instanceof Warrior w) w.setEquippedItemName(name);
        else ((Mage) hero).setEquippedItemName(name);
    }

    private boolean nameTaken(String name, String ownId) {
        for (Item i : items.values()) {
            if (!i.getId().equals(ownId) && i.getName().equalsIgnoreCase(name.trim())) return true;
        }
        return false;
    }
}