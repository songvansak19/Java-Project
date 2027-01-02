package com.arena;

import com.arena.ui.MonsterSpawner;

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

    public static void main(String[] args) {
        launch(args);
    }
}
