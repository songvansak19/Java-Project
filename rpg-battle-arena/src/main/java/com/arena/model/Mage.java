package com.arena.model;

public class Mage extends Character {
    private String ownerUsername;
    private int gold = 500;
    private int wins = 0;
    private String equippedItemName = "None";

    public Mage(
        String name,
        String ownerUsername
    ) {
        super(name, 100, 30);
        this.ownerUsername = ownerUsername;
    }

    public Mage(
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

    @Override
    public int specialAttack(Character target) {
        target.takeDamage(attack * 2);
        return (int) (attack * 2);
    }

    // Blue fireball: stronger than a normal one, weaker than the Fire Ring
    public int blueAttack(Character target) {
        int damage = (int) (attack * 1.5);
        target.takeDamage(damage);
        return damage;
    }

    public String toCsvLine() {
        return name + "," + ownerUsername + ",Mage," + maxHp + "," + attack + "," + gold + "," + wins + "," + equippedItemName;
    }

    
    public boolean spendGold(int amount) {
        if (amount <= gold) {
            gold -= amount;
            return true;
        }
        return false;   
    }
    
    public void addGold(int rewardGold) {
        this.gold += rewardGold;
    }

    // Getter and Setter
    public String getOwnerUsername() {
        return ownerUsername;
    }

    public int getGold() {
        return gold;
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
