package com.arena.model;

public class Item {
    private final String id;
    private String name;
    private String category;
    private int price;
    private int bonusAtk;

    public Item(String id, String name, String category, int price, int bonusAtk) {
        this.id = checkText(id);
        setName(name);
        setCategory(category);
        setPrice(price);
        setBonusAtk(bonusAtk);
    }

    // Commas would break the CSV file
    private static String checkText(String s) {
        if (s == null || s.isBlank() || s.contains(",")) {
            throw new IllegalArgumentException("Text must not be empty or contain commas");
        }
        return s.trim();
    }

    private static int checkNumber(int n) {
        if (n < 0) throw new IllegalArgumentException("Number cannot be negative");
        return n;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getPrice() { return price; }
    public int getBonusAtk() { return bonusAtk; }

    public void setName(String name) { this.name = checkText(name); }
    public void setCategory(String category) { this.category = checkText(category); }
    public void setPrice(int price) { this.price = checkNumber(price); }
    public void setBonusAtk(int bonusAtk) { this.bonusAtk = checkNumber(bonusAtk); }

    public String toCsvLine() {
        return id + "," + name + "," + category + "," + price + "," + bonusAtk;
    }

    public static Item fromCsvLine(String line) {
        String[] p = line.split(",");
        return new Item(p[0], p[1], p[2], Integer.parseInt(p[3].trim()), Integer.parseInt(p[4].trim()));
    }

    @Override
    public String toString() {
        return name + " (" + category + ") - " + price + " gold, +" + bonusAtk + " ATK";
    }
}