package com.arena;

import com.arena.ui.knight.KnightEntity;
import com.arena.ui.monster.MonsterEntity;
import com.arena.ui.monster.MonsterSpawner;

import javafx.scene.input.KeyCode;

// Only for testing: the same as DragonTest, but against the Frostfire Knight.
// Run it with: mvn compile javafx:run -Dmain.class=com.arena.KnightTest
public class KnightTest extends DragonTest {
    @Override
    protected String getBossName() {
        return "Knight";
    }

    @Override
    protected void chooseBoss(MonsterSpawner spawner) {
        spawner.setOnlyKnight();
    }

    @Override
    protected String getHelp() {
        return super.getHelp() + "\nN: slam and three slashes\nB: he starts to dodge";
    }

    @Override
    protected void pressTestKey(KeyCode key) {
        super.pressTestKey(key);
        MonsterEntity boss = battleView.getMonsterSpawner().getBoss();
        if (key == KeyCode.N && boss instanceof KnightEntity knight)
            knight.startSlashes();
        if (key == KeyCode.B && boss instanceof KnightEntity knight)
            knight.startDodging();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
