package com.arena.model;

public abstract class Character {
    protected String name;
    protected int hp;
    protected int maxHp;
    protected int attack;

    public Character(
        String name,
        int maxHp,
        int attack
    ) {
        this.name = name;
        this.hp = maxHp;
        this.maxHp = maxHp;
        this.attack = attack;
    }

    public int attack(Character target) {
        target.takeDamage(this.attack);
        return this.attack;
    }

    public void takeDamage(int amount) {
        hp -= amount;
        if (hp < 0) hp = 0;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void restoreHp() {
        hp += 10;
        if (hp > maxHp) hp = maxHp;
    }

    public abstract int specialAttack(Character target);
}
