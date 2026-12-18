package com.arena.ui;

import com.arena.model.Character;
import com.arena.model.Monster;
import com.arena.service.BattleService;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class BattleView extends BorderPane {
    private final Character hero;
    private final Monster monster;
    private final BattleService battleService;

    public BattleView(Character hero, int difficulty, BattleService battleService, Runnable onBack) {
        this.hero = hero;
        this.battleService = battleService;
        this.monster = battleService.createMonster(difficulty);

        // Build your UI inside this BorderPane:
        setTop(new Label("Battle: " + hero.getName() + " vs " + monster.getName()));
        // setCenter(...);  // Arena (Canvas + Hero/Monster sprites + HP bars)
        // setBottom(...);  // Attack, Special Skill, Back buttons + Battle Log
    }
}