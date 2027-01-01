# Two game modes: Endless and Story

**Status:** the rules and the design are ready. The game code is not built yet.

The team wants two modes: **Endless**, and **Story**, which the player can win. Today there is one battle that never ends, which becomes the base for Endless. Story adds 3 waves, a shop on the battlefield between waves, and a Victory screen.

This page has the game rules for everyone. Each member has their own guide:

| Member | Part | Guide |
|---|---|---|
| **Lyfang** | Saving, login, profile, leaderboard | [lyfang-plan.md](lyfang-plan.md) |
| **Sak** | Game modes, battle, connecting the screens | [sak-plan.md](sak-plan.md) |
| **Setha** | Shop, bag, items, Mira | [setha-plan.md](setha-plan.md) |

The design is in [UI-Design.pdf](UI-Design.pdf), in the order of the game:

| Page | Screen | Made by |
|---|---|---|
| 1, 2 | Login, register and messages | Lyfang |
| 3 | Hero selection | Sak |
| 4, 5 | Profile, change password and delete account | Lyfang |
| 6 | Leaderboard | Lyfang |
| 7 | Mode selection | Sak |
| 8, 9 | In battle: Mage, Warrior against the boss | Sak |
| 10 | Shop on the battlefield | Sak |
| 11, 12 | Shop, and the shop with filters open | Setha |
| 13 | Mira's animations | Setha |
| 14 | Bag | Setha |
| 15, 16 | Victory, Game over | Sak |

## How it will play
Login → choose hero → **choose mode** → battle.

### Endless
- Same spawning as today: a Skeleton every 5 s, an Orc every 8 s, and a boss after every 10 kills: first the Vampire, then the Dragon, then the Vampire again. Beating a boss gives the hero back half of their full health.
- Each dead boss makes it harder:
  - new monsters, including the next boss, get +15% of their normal health and attack
  - spawn waits get 10% shorter, but never under half of today's (2.5 s and 4 s)
- Game Over shows kills and time survived. The result is saved for the leaderboard (see [lyfang-plan.md](lyfang-plan.md)).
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

While a boss is alive, a wide purple health bar with its name shows at the top of the screen (in both modes, already built).

`I` opens only the bag in Story. Time doesn't count during pauses or breaks between waves.

### End screens (both modes)
- Buttons: Restart (Play again after a win), Change hero, Change mode, Quit.
- Change mode goes to the mode screen and keeps the hero type.
- Every new run starts with full health. The hero keeps the saved gold and items, in both modes. Until saving is built, every run starts with 500 gold and no swords.

### Shop items (both modes)
Every item belongs to one of five classes, from weakest to strongest:

**Common → Uncommon → Rare → Epic → Legendary**

- **Setha decides the prices**, and which item goes in which class.
- A new hero starts with 500 gold. After saving works, each kill gives gold: Skeleton 25, Orc 60, Vampire 150, Dragon 250. So items can cost more than 500 gold.
- The items and prices in `docs/UI-Design.pdf` are only examples. The PDF doesn't show the classes yet.

## How the parts connect

| What | Who makes it | Who uses it |
|---|---|---|
| `new MenuView(shop, hero)` and `new InventoryView(shop, hero)` | Setha | Sak opens them in `MainApp` |
| The list of shop items in `ItemService` | Setha | Sak, in `MainApp` |
| A method that gives a saved item back without paying | Setha | Sak, when loading a hero |
| `ProgressService`: load and save heroes and results | Lyfang | Sak, in `MainApp` |
| `loadItems()` / `saveItems()` in `FileManager` | Lyfang | Setha's shop items |
| `ProfileView` and `LeaderboardView` | Lyfang | Sak opens them from hero selection |

If one of these has to change, tell the others first, so the project still compiles.

## Not included
- Story text, and a boss bar in Endless
- An online leaderboard
