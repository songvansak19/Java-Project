package com.arena.model;

public class Warrior extends Character {
    private String ownerUsername;
    private int gold = 500;
    private int wins = 0;
    private String equippedItemName = "None";

    public Warrior(
            String name,
            String ownerUsername
        ) {
        super(name, 150, 20);
        this.ownerUsername = ownerUsername;
    }

    public Warrior(
            String name,
            int maxHp,
            int attack,

            String ownerUsername,
            int gold,
            int wins,
            String equippedItemName
        ) {
        super(name, maxHp, attack);
        this.ownerUsername = ownerUsername;
        this.gold = gold;
        this.wins = wins;
        this.equippedItemName = equippedItemName;
    }

    // Power Strike: 1.5x damage, and heals the Warrior a little
    @Override
    public int specialAttack(Character target) {
        heal();
        target.takeDamage((int) (attack * 1.5));
        return (int) (attack * 1.5);
    }

    public String toCsvLine() {
        return name + "," + ownerUsername + ",Warrior," + maxHp + "," + attack + "," + gold + "," + wins + ","
                + equippedItemName;
    }

    public boolean spendGold(int amount) {
        if (amount <= gold) {
            gold -= amount;
            return true;
        }
        return false;
    }

    // Gettre and Setter
    public String getOwnerUsername() {
        return ownerUsername;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int rewardGold) {
        this.gold += rewardGold;
    }

    public int getWin() {
        return wins;
    }

    public void addWin() {
        this.wins += 1;
    }

    public String getEquippedItemName() {
        return equippedItemName;
    }

    public void setEquippedItemName(String item) {
        this.equippedItemName = item;
    }
}
