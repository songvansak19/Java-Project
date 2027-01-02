# Sak's part: game modes, battle and connecting the screens

**Status:** both heroes, four monsters (the newest is the Dragon: it bites and uses its tail when you are near, breathes fire from far away, leaps away when you stay close, and gets angry at half health), the special attacks and the effects work. The new Game Over screen is done. A new boss, the Frostfire Knight, has a basic attack (he leans and swings his sword around him), a special attack (slam, stun, dash backward, charging, and three flying slashes), and he dodges the hero's attacks like a teleport. In the normal game he is the next boss after the Dragon, and appears in his own movie scene. His stamp in this scene has an impact frame: the game stands still for a moment, and we see him in black and white. The modes aren't built yet.

The rules of both modes are in [game-modes-plan.md](game-modes-plan.md). **Design:** pages 3, 7 to 10, 15 and 16 of [UI-Design.pdf](UI-Design.pdf).

**Your files:** `MainApp.java`, `GameWindow.java`, `DragonTest.java`, `DragonLauncher.java`, `KnightTest.java`, `KnightLauncher.java`, `Character.java`, `Warrior.java`, `Mage.java`, `Monster.java`, `BattleService.java`, `BattleView.java`, `HeroSelectView.java`, `GameOverView.java`, and the hero (`HeroEntity.java`, `MageEntity.java`, `WarriorEntity.java`), monster, spawner and effect files in `ui/`

## Order of work
1. **Endless:** split the spawner, add the mode selection screen, and make monsters stronger and faster.
2. **Connect saving:** as soon as Lyfang's task 1 is ready, also if Endless isn't finished.
3. **Story:** waves, breaks, and Victory. The boss health bar is done (`BossBar`).
4. **Stall:** the stall on the battlefield, the `E` key, and Setha's item list.
5. **README:** replace the planned parts with the real rules, and add the new files and keys.

Mira's pictures, her video and the shop design are done.

## Files for the modes (in `rpg-battle-arena/src/main/`)

**New in `java/com/arena/ui/`**
- `GameMode.java`: enum `ENDLESS`, `STORY`.
- `ModeSelectView.java`: two cards, styled with the existing `hero-select.css` (page 7). Back goes to hero selection, and the chosen hero shows in the top right corner. "Your best" needs Lyfang's saved results, so leave it out until then.
- `EndlessSpawner.java`: today's timers and boss rule (the Vampire and the Dragon take turns), plus the difficulty increase.
- `StorySpawner.java`: wave lists, breaks and the win.
- `ShopStall.java`: stall picture, "E Open shop" message, and `isHeroNear()`.

**Changed**
- `ui/MonsterSpawner.java`: becomes the abstract parent of the two spawners. It keeps `spawn()` and `isTooClose()`, and `spawn()` also takes a strength (1.0 = normal).
- `ui/BattleView.java`: takes a `GameMode` and creates the matching spawner. Adds the play time, the big wave text, Enter, showing and hiding the stall, and `setOnVictory()`, using the same 1 second delay as Game Over.
- `ui/GameOverView.java`: also used for Victory, with a different title, color and first button. Adds the Change mode button. The new look with kills and time is done. Gold earned and total gold come after saving.
- `MainApp.java`: adds the mode screen, keeps the mode on Restart, handles `E` and `I` for each mode, gets the shop items from Setha's code. In Story, `I` shows Setha's `InventoryView` directly.
- `model/Character.java`: adds `heal(int amount)`. The current `heal()` stays.

Setha's and Lyfang's Java files don't change.

## The stall
- `Stall.png`: a short wooden stall with a striped roof. Swords and a shield hang on the back wall, and two potions stand on the counter.
- There is no seller on the battlefield. Mira only appears in the shop screen.
- It is 88x70 pixels, on open floor at around x 431, y 286. It isn't solid, so the hero can't get stuck in it.
- The license of the Mira and stall pictures allows use in games, but not sharing them as an asset pack. So only the pictures we use are in the project.

## Connect saving
Needs Lyfang's task 1 ([lyfang-plan.md](lyfang-plan.md)) and Setha's task 2 ([setha-plan.md](setha-plan.md)).

- `MainApp.java`: load the hero before a battle and on Restart. Save it when the shop closes, when a battle ends, and when the game closes. Open the Profile and the Leaderboard.
- `HeroSelectView.java`: Profile and Leaderboard buttons, and the saved gold on each card (page 3).
- `BattleView.java`: report each battle once. Kills and time are already counted: `getKills()` and `getPlayTime()`. The mode is "Endless" until Story exists.
- **Gold for each kill:** use the reward each monster already has (Skeleton 25, Orc 60, Vampire 150, Dragon 250). The hero keeps it after dying. Don't call `BattleService.victoryRewards()` for each kill, because it also heals and adds a win.

## Testing the Dragon
`DragonTest.java` opens a battle with only the Dragon, without login. In VS Code, open `DragonLauncher.java` and click **Run**. Or run it from `rpg-battle-arena/`:

```
mvn compile javafx:run -Dmain.class=com.arena.DragonTest
```

Keys: `1` Mage, `2` Warrior, `R` puts the Dragon at half health (rage), `H` heals the hero, `I` makes the hero immortal (on or off).

## Testing the Frostfire Knight
The same with `KnightLauncher.java`, or `-Dmain.class=com.arena.KnightTest`. The keys are the same too, but at half health nothing special happens yet. It starts with his movie scene, and `Space` skips it. When he stamps his foot at the end of it, you see an impact frame. Two more keys: `N` starts his special attack as soon as he stands still. Without it, stay close to him for 6 seconds. `B` starts his dodging. Without it, dodge his sword two times and stay close, or stay far away for 5 seconds.

How to dodge the basic attack: he leans forward, and light fills his sword. Dash in any direction before the sword is full, also past him. Walking is often too slow. After the swing he is open for about 1 second.

How to dodge the special attack: get away when he lifts his leg. If he catches you, wait until "Stunned!" disappears: dash to the side at once, and do the same for the other two slashes. Running far away doesn't help much, because the slashes get faster on their way. If he doesn't catch you, you can hit him while he charges, but watch his sword: when it is full, the slashes come. He is also open when he slowly stands up after the third one.

How to fight him while he dodges: he avoids three attacks, and after the third one he stands right behind you and slams. So use three cheap attacks, not Q, turn around and get away at once. You can hit him again while he charges, and when he rests after the third slash. If you don't attack, the slam comes after 3 seconds.

There are no signs on the floor for now. To see them again (a red circle, and a line that turns white), set `SHOW_WARNINGS` in `KnightSlashes.java` to `true`.

In the normal game he is the next boss after the Dragon. Still to decide: what he does at half health.

## Later: a bigger map or bigger inner walls
Not started. The Dragon's logic already works on other maps: simulated fights on 11 maps, up to 40x30 tiles and with walls up to 30 tiles wide, had no Dragon stuck or inside a wall. Before the map changes:

- [ ] `BattleView.java`: `getDepth()` is made for a map 750 pixels high. On a map taller than about 18 tiles, characters near the bottom would be drawn in front of the fireballs and flames. Use the height of the map instead.
- [ ] `MapView.java`: add a tile number for the solid middle of an inner wall that is 3 or more tiles wide and tall. With `1` (floor) in the middle, monsters can appear inside and are trapped.
- [ ] `DragonLeap.java`: on very big maps, give long jumps more time. Every jump takes 1.2 seconds now, also across 35 tiles.
- [ ] Play against the Dragon on the new map. Walking around a bigger wall may be too safe, because the Dragon doesn't stun there.

Rules for drawing a map:
- Keep paths at least 2 tiles wide, better 3, because the Dragon is almost 2 tiles wide.
- Keep the top left corner free, because the hero starts there.
- Keep the place of the stall free, or move the stall.
- Change the number of tiles, not `TILE_SIZE`: speeds and attack ranges are in pixels and don't grow with it.

## Checks
1. `mvn -q compile` after each step.
2. Temporary test programs outside the project, without a game window, check for both heroes that:
   - Endless gets harder by the right amounts and stops at half the wait
   - each wave has the right monsters and doesn't end early while some haven't appeared yet
   - healing is 30% and never goes above full health
   - Enter works only during a break, and not while the shop is open
   - `E` works only near the stall, and `I` opens only the bag in Story
   - Victory opens once, only after wave 3 is fully dead, and never if the hero is dead
   - Restart keeps the hero type and mode, and starts at wave 1
   - Change mode keeps the hero type, and every new run has full health. Gold and items are kept once saving is built
   - the boss bar follows the health of the boss, and disappears when the boss dies
3. Save pictures of the mode screen, the stall next to a hero, and the Victory screen, and look at them.
4. Play both modes and adjust the numbers.
5. With saving: gold and items are the same after Restart and after closing the game, and each battle is saved only once.
