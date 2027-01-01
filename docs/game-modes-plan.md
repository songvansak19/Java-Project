# Two game modes: Endless and Story

**Status:** step 1 (shop design in the PDF) is done. The game code is not built yet.

## Context
The team wants two modes: **Endless**, and **Story**, which the player can win. Today there is one battle that never ends, which becomes the base for Endless. Story adds 3 waves, a shop on the battlefield between waves, and a Victory screen.

## How it will play
Login → choose hero → **choose mode** → battle.

### Endless
- Same spawning as today: a Skeleton every 5 s, an Orc every 8 s, and a Vampire after every 10 kills.
- Each dead Vampire makes it harder:
  - new monsters, including the next Vampire, get +15% of their normal health and attack
  - spawn waits get 10% shorter, but never under half of today's (2.5 s and 4 s)
- Game Over shows kills and time survived. Nothing is saved.
- `I` opens the shop and bag, as today.

### Story

| Wave | Monsters (one appears every 2 s) |
|---|---|
| 1 | 5 Skeletons |
| 2 | 5 Skeletons, 3 Orcs |
| 3 | Vampire first, then 2 Skeletons and 2 Orcs |

1. "Wave 1 of 3" shows for 2 seconds, then monsters come. A wave ends when **all** its monsters have appeared and died.
2. After waves 1 and 2, the hero gets back 30% of full health and the **shop stall** appears near the middle of the map.
3. Close to the stall, a small "E Open shop" message shows above it. `E` opens the shop and bag, and `E` closes them. The battle is paused meanwhile.
4. "Press Enter for wave 2" stays on screen with no time limit. Enter removes the stall and starts the wave.
5. When everything in wave 3 is dead, the **Victory** screen opens after 1 second: "You beat the Vampire", kills, time, and the buttons below.
6. If the hero dies, Game Over opens and Restart begins again at wave 1.

While the Vampire is alive in wave 3, a wide purple health bar with its name shows at the top of the screen (Story only).

`I` opens only the bag in Story. Time doesn't count during pauses or breaks between waves.

### End screens (both modes)
- Buttons: Restart (Play again after a win), Change hero, Change mode, Quit.
- Change mode goes to the mode screen and keeps the hero type.
- Every new run starts fresh: 500 gold, no swords, full health.

### Shop items (both modes)
Every item belongs to one of five classes, from weakest to strongest:

**Common → Uncommon → Rare → Epic → Legendary**

- **Setha decides the prices**, and which item goes in which class.
- The hero starts with 500 gold and there are no gold rewards yet, so an item above 500 gold can't be bought for now.
- The items and prices in `docs/UI-Design.pdf` are only examples. The PDF doesn't show the classes yet.

### The stall
- `Stall.png`: a short wooden stall with a striped roof. Swords and a shield hang on the back wall, and two potions stand on the counter.
- There is no seller on the battlefield. Mira only appears in the shop screen.
- It is 88x70 pixels, on open floor at around x 431, y 286. It isn't solid, so the hero can't get stuck in it.
- Her license allows use in games but not sharing the pictures as an asset pack, so only the pictures we use are in the project. Credit isn't required, but I'll add it to the README.

## Shop redesign in `docs/UI-Design.pdf` (done, pages 4 to 7)
Only the PDF changes. The shop in the game stays as Setha built it, and Setha can use the new pages as the guide for rebuilding it. Same size, colors and pixel fonts as the other pages. The PDF grew from 7 to 9 pages.

**New page: Shop on the battlefield** (before the Shop page)
- The small stall on the dungeon floor, the hero next to it, and the "E Open shop" message.
- "Wave 1 cleared" at the top and "Press Enter for wave 2" at the bottom.

**Shop page (redrawn)**
- **Top:** Shop and Bag tabs, gold, and Close with the `E` key.
- **Left:** Mira (in the game: `MiraView`, which moves and talks) under the striped stall roof, with a speech bubble: "Need a better sword?"
- **Middle:** search box and a **Filters** button, then 6 item cards in 2 columns with picture, name and price. Items the hero can't afford have a grey price, and owned ones say "Owned".
- **Right:** the selected item with a big picture, attack before and after, and the Buy button.
- The next page shows the open Filters box: category, min and max price, min attack.

**Bag page (redrawn)**
- The same frame, without Mira, since in Story the bag also opens away from the stall. Shows the cards, what is equipped, and Equip and Discard. For the equipped item, the Equip button says Unequip.

The items and prices on both pages are only examples. Iron Sword uses the silver sword picture, and I draw a small ring for the Power Ring. The other pages only get new page numbers.

The PDF is shared, so tell the team.

## Sak's changes (in `rpg-battle-arena/src/main/`)

**New in `java/com/arena/ui/`**
- `GameMode.java`: enum `ENDLESS`, `STORY`.
- `ModeSelectView.java`: two cards, styled with the existing `hero-select.css`.
- `EndlessSpawner.java`: today's timers and Vampire rule, plus the difficulty increase.
- `StorySpawner.java`: wave lists, breaks and the win.
- `ShopStall.java`: stall picture, "E Open shop" message, and `isHeroNear()`.

**Changed**
- `ui/MonsterSpawner.java`: becomes the abstract parent of the two spawners. It keeps `spawn()` and `isTooClose()`, and `spawn()` also takes a strength (1.0 = normal).
- `ui/BattleView.java`: takes a `GameMode` and creates the matching spawner. Adds the play time, the big wave text, Enter, showing and hiding the stall, and the boss bar, and `setOnVictory()`, using the same 1 second delay as Game Over.
- `ui/GameOverView.java`: also used for Victory, with a different title, color and first button. Adds the Change mode button. Shows kills and time.
- `MainApp.java`: adds the mode screen, keeps the mode on Restart, handles `E` and `I` for each mode, gets the shop items from Setha's code. In Story, `I` shows Setha's `InventoryView` directly.
- `model/Character.java`: adds `heal(int amount)`. The current `heal()` stays.

**Pictures in `resources/assets/shop/`**: `Mira_Big.png` (used in the PDF), `Mira_Faces.png` (used in the game), `Stall.png` and `Power_Ring.png` (all already added).

**`README.md`** (shared, so tell the team): replace "Game Modes (planned)" with the real rules, and add the new files, keys and Mira credit.

Setha's and Lyfang's Java files aren't changed.

## Who does what

**Setha: the shop, menu and bag screens**
- Files: `Item.java`, `MenuView.java`, `ShopView.java`, `InventoryView.java`, `ItemService.java`, `style.css`.
- **Item classes:** add Common, Uncommon, Rare, Epic and Legendary to `Item`, and show the class on the cards, in the details and in the bag.
- **Items and prices:** choose the items, their class, price and attack.
- Rebuild the screens to match pages 5 to 7 of `docs/UI-Design.pdf`: Mira, item cards, details, filters and bag.
- Pictures are ready in `assets/shop/` (`Power_Ring.png`) and `assets/items/swords/`.
- **Mira is ready to use:** `MiraView.java` (made by Sak) has her picture and her speech bubble. She breathes, blinks and talks, and greets the player by herself when the shop opens.
  - Put her on the left side of the shop screen, under the striped roof: `private final MiraView mira = new MiraView();`. She needs 232x326 pixels.
  - In `buy()`, call `mira.thankYou()` after a successful buy, and `mira.notEnoughGold()` when the hero can't afford the item.
  - When the player selects an Epic or Legendary item, call `mira.admire()`.
  - Draw the counter right below her, or a little over her lower edge, as in the PDF.
  - The bag page has no Mira.
  - To see her alone, run `mvn compile javafx:run -Dmain.class=com.arena.MiraTest` from `rpg-battle-arena/`.
- Draw the roof stripes as separate solid blocks, not as a color gradient, so they stay sharp.
- Keep using `ShopTest.java` to run only the shop and bag, without login or a battle. Update it for the new design:
  - window size 800x600, the same as the game (it is 720x600 now)
  - use the new items, with at least one from each class
  - try both a `Warrior` and a `Mage`, because their attack numbers differ
  - run it from `rpg-battle-arena/` with `mvn compile javafx:run -Dmain.class=com.arena.ShopTest`

**Sak: the game modes and the battle**
- **Mira (done):** `MiraView.java`, `MiraTest.java` and `Mira_Faces.png`, for Setha's shop screen.
- **Mode selection screen:** `ModeSelectView.java`, two cards (Endless and Story) shown after hero selection, in the same style as the hero cards.
- **Endless:** `EndlessSpawner.java`, monsters get faster and stronger.
- **Story:** `StorySpawner.java`, 3 waves, breaks between waves, and the Vampire's health bar.
- **End screens:** `GameOverView.java`, Game Over and Victory, with the Change mode button.
- **Stall on the battlefield:** `ShopStall.java`, and the `E` and `I` keys in `MainApp.java`, which only open and close Setha's screens.

**Lyfang:** nothing to do for this plan. Saving results is not included yet.

**How the two parts connect**
- `MainApp` opens the screens with `new MenuView(shop, hero)` and `new InventoryView(shop, hero)`. If these stay the same, both parts can be built separately, in any order.
- Until the new screens are ready, `E` and `I` open the current ones.
- Suggestion: keep the item list in `ItemService`, for example in a method `addDefaultItems()`. `MainApp` and `ShopTest` then both call it, and Setha can change prices without touching `MainApp`.
- `MainApp` creates two items with `new Item(id, name, category, price, bonusAtk)` today. If adding the class changes this, tell Sak, so `MainApp` is updated at the same time and the project still compiles.

## Not included
- Gold and win rewards, and saving results or best scores
- Story text, and a boss bar in Endless
- The new look of the shop, menu and bag screens in the game (Setha's part, see "Who does what")

## Order of work (Sak)
1. ~~Redesign the shop pages in the PDF.~~ Done.
2. Split the spawner, add the mode screen, and finish Endless.
3. Story waves, breaks, boss bar and Victory.
4. Stall, `E` key, and Setha's item list.
5. README.

## Verification
1. `mvn -q compile` after each step.
2. Temporary test programs outside the project, without a game window, check for both heroes that:
   - Endless gets harder by the right amounts and stops at half the wait
   - each wave has the right monsters and doesn't end early while some haven't appeared yet
   - healing is 30% and never goes above full health
   - Enter works only during a break, and not while the shop is open
   - `E` works only near the stall, and `I` opens only the bag in Story
   - Victory opens once, only after wave 3 is fully dead, and never if the hero is dead
   - Restart keeps the hero type and mode, and starts at wave 1
   - Change mode keeps the hero type, and every new run has 500 gold and no swords
   - the boss bar follows the Vampire health, and shows only in Story wave 3
3. Save pictures of the mode screen, the stall next to a hero, and the Victory screen, and look at them.
4. You play both modes, and we adjust the numbers.

Nothing is committed until you ask.
