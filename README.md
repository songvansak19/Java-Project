# RPG Battle Arena

A Java + JavaFX real-time RPG Battle Arena team project built for **PDI2026 (AIECS)** by a team of 3 students.

## Tech Stack & Setup

- **Language & GUI:** Java 25+ LTS (`maven.compiler.release: 25`) + **JavaFX 21** (`javafx-controls`, `javafx-fxml`, non-modular setup — no `module-info.java`)
- **Build Tool:** **Maven** (`rpg-battle-arena/pom.xml`, `javafx-maven-plugin` `0.0.8`) — no Docker required
- **IDE:** VS Code with **Extension Pack for Java**
- **Game Assets:** Free sprites & UI assets from [Kenney.nl](https://kenney.nl/) (CC0) / [itch.io](https://itch.io/)
- **Storage:** CSV File I/O (`data/*.csv`) + optional SQLite (`sqlite-jdbc`) for +Bonus Database

### How to Run

**VS Code (1-click Run / Debug — recommended):**
   Open `rpg-battle-arena/src/main/java/com/arena/Launcher.java` and click **Run** or **Debug** *(no global Maven install required—uses VS Code's Extension Pack for Java)*.

## Core Gameplay Loop

1. **Sign In:** Players register or log in securely with password hashing and brute-force protection.
2. **Create a Hero:** Choose a class (`Warrior` or `Mage`) with unique base stats and special skills.
3. **Battle Monsters:** Fight Skeletons and Orcs, and two bosses (the Vampire and the Dragon), in real-time combat: move, aim with the mouse, attack, and dash to avoid hits.
4. **Earn Gold & Upgrade:** Winning awards **Gold** and **+1 Win**. Search and filter the **Item Shop** to buy gear that boosts Attack, and climb the **Leaderboard**.
5. **Auto-Save:** Accounts, heroes, and shop items persist automatically via File I/O (CSV).

### Game Modes (planned)

- **Endless:** Monsters keep coming until the hero dies. The current battle already works this way.
- **Story:** Win by clearing 3 waves, with the Vampire as the boss in the last one. A shop appears on the battlefield between waves. Not built yet.

Game rules: [docs/game-modes-plan.md](docs/game-modes-plan.md). Guide for each member: [Lyfang](docs/lyfang-plan.md), [Sak](docs/sak-plan.md), [Setha](docs/setha-plan.md).

### Saving, Profile and Leaderboard (planned)

- **Saving:** each account has one Mage and one Warrior, each with its own saved gold and items. Only accounts are saved today.
- **Gold:** each kill gives gold, and the hero keeps it after dying.
- **Login lock:** 30 seconds after 3 wrong passwords, also after restarting the game.
- **Profile:** own results, change password, reset a hero, delete the account.
- **Leaderboard:** best result of every account on the same computer, with search and filters.

Lyfang's guide: [docs/lyfang-plan.md](docs/lyfang-plan.md). Design: pages 1, 2 and 4 to 6 of [docs/UI-Design.pdf](docs/UI-Design.pdf).

---

## Project Features

| Module | Feature | Description |
| :--- | :--- | :--- |
| **Authentication & Security** | Register account | Create a new user account with **duplicate username check** and friendly feedback. |
| | Secure password storage | Hash passwords using **SHA-256** before saving; never store plain text. |
| | Login & brute-force protection | Hide password characters while typing and lock out after **3 failed attempts**. |
| **Hero Management (CRUD)** | Create hero | Choose class (`Warrior` or `Mage`), enter a unique name (**duplicate check**), and start with default stats & Gold. |
| | View heroes | Display all owned heroes with class, HP, Attack, Gold, Wins, and equipped item. |
| | Update hero | Rename a hero or equip a purchased item to increase Attack. |
| | Delete hero | Remove an existing hero with confirmation and friendly status messages. |
| | Leaderboard | Display heroes ranked from highest to lowest total wins. |
| **Item Shop & Search (CRUD)** | Manage shop items | **Create, Read, Update, Delete** shop items (`ID`, `Name`, `Category`, `Price`, `Bonus ATK`) with **duplicate ID/name check**. |
| | Basic search | Search items by a single field: **ID**, **Name**, or **Category** (e.g., Sword, Staff, Ring). |
| | Advanced search | Filter items using **multiple criteria at once** (e.g., Category + Min/Max Price + Minimum Bonus Attack). |
| | Buy item | Purchase an item using Hero Gold, deduct the price, and equip/apply its Attack bonus. |
| **Battle Arena** | Choose opponent | Pick a difficulty/enemy (e.g., Skeleton, Orc, Dragon) generated via a **Factory** method. |
| | Real-time combat | Move, aim, attack and dash while monsters chase and attack the hero (different attacks for `Warrior` vs. `Mage` via **Polymorphism**) until HP reaches 0. |
| | Battle rewards | Award Gold and increment the Hero's win count upon victory; display battle summary. |
| **Data Persistence (File I/O)** | Save & load data | Read/write `users.csv`, `heroes.csv`, and `items.csv` automatically on startup and after every change. |
| **Bonus** | GUI (JavaFX) | Visual screens for Login (`PasswordField`), Dashboard, Shop/Search (`TableView`), and Battle (`ImageView`, `ProgressBar`, hit/attack animations). |
| | Database (SQLite) *(Optional)* | Store users, heroes, and items in a local `game.db` SQLite database alongside CSV export. |

---

## OOP & Data Structures Used

- **Encapsulation:** Private fields with getters/setters and validation across all model classes.
- **Abstraction:** Abstract `Character` base class with abstract `specialAttack()` method.
- **Inheritance:** `Warrior`, `Mage`, and `Monster` extend `Character`.
- **Polymorphism:** `attack()` and `specialAttack()` behave differently for each subclass during combat.
- **Design Pattern:** Factory method in `BattleService` to spawn preset monsters by difficulty.
- **Data Structures:** `ArrayList` (storing heroes/items), `HashMap` (fast lookup by username/item ID & duplicate checks), and sorting/`PriorityQueue` (leaderboard ranking).

---

## Folder Structure (Maven + JavaFX)

```text
rpg-battle-arena/
├── pom.xml                           # Maven config (Java 25, JavaFX + optional SQLite)
├── data/
│   ├── users.csv
│   ├── heroes.csv
│   └── items.csv
└── src/
    ├── main/
    │   ├── java/com/arena/
    │   │   ├── Launcher.java         # 1-click VS Code Run/Debug entry point (launches MainApp)
    │   │   ├── MainApp.java          # JavaFX Application entry point & scene switching
    │   │   ├── GameWindow.java      # The window: the game starts in full screen, F11 or Esc leaves it
    │   │   ├── DragonTest.java      # Only for testing: a battle with only the Dragon
    │   │   ├── DragonLauncher.java  # 1-click VS Code Run/Debug entry point for DragonTest
    │   │   ├── KnightTest.java      # Only for testing: a battle with only the Frostfire Knight
    │   │   ├── KnightLauncher.java  # 1-click VS Code Run/Debug entry point for KnightTest
    │   │   ├── model/
    │   │   │   ├── User.java
    │   │   │   ├── Character.java    # Abstract class (Encapsulation + Abstraction)
    │   │   │   ├── Warrior.java      # Inheritance + Polymorphism
    │   │   │   ├── Mage.java         # Inheritance + Polymorphism
    │   │   │   ├── Monster.java      # Inheritance + Polymorphism
    │   │   │   └── Item.java
    │   │   ├── service/
    │   │   │   ├── AuthService.java  # Login, register, hashing, attempt limit
    │   │   │   ├── HeroService.java  # Hero CRUD + duplicate check + leaderboard
    │   │   │   ├── ItemService.java  # Item CRUD + basic & advanced search
    │   │   │   └── BattleService.java# Battle rules + Enemy factory
    │   │   ├── storage/
    │   │   │   └── FileManager.java  # Read/Write the 3 CSV files
    │   │   └── ui/                   # The screens. Everything else of the battle is in the 5 folders
    │   │       ├── LoginView.java    # Login/Register screen (PasswordField)
    │   │       ├── DashboardView.java# Hero CRUD, Leaderboard, Navigation
    │   │       ├── ShopView.java     # Item CRUD, Basic & Advanced Search, Buy
    │   │       ├── HeroSelectView.java # Choose Mage or Warrior after login
    │   │       ├── BattleView.java   # Real-time arena: game loop, camera, input
    │   │       ├── MapView.java      # Draws the arena, and knows where the walls are
    │   │       ├── GameOverView.java # Kills, time, Try again, Change hero & Quit after the hero dies
    │   │       ├── hero/                # The heroes and everything they use
    │   │       │   ├── HeroEntity.java     # The hero in the arena: what both heroes share
    │   │       │   ├── MageEntity.java     # Fireballs, Fire Ring and blue fire
    │   │       │   ├── WarriorEntity.java  # Sword and ground slam
    │   │       │   ├── Movement.java       # How the hero walks and dashes, and stops at walls
    │   │       │   ├── Stamina.java        # Stamina amount + its bar
    │   │       │   ├── FireBall.java       # Special-attack projectile
    │   │       │   ├── FireBallType.java   # Normal, blue and big fireballs
    │   │       │   └── BlueFireEffect.java # Blinking outline and sparks of the Mage
    │   │       ├── monster/             # What all monsters share, and the Vampire
    │   │       │   ├── MonsterEntity.java  # A monster in the arena: what all monsters share
    │   │       │   ├── MonsterSpawner.java # When and where monsters appear
    │   │       │   ├── BossBar.java        # Boss name and health at the top of the screen
    │   │       │   └── VampireDash.java    # Vampire mini boss dash skill
    │   │       ├── dragon/              # The Dragon and its attacks
    │   │       │   ├── DragonEntity.java   # Dragon boss: 8 directions, chooses its attacks
    │   │       │   ├── DragonEntrance.java # Flies in and lands
    │   │       │   ├── DragonRoar.java     # Roar after the landing
    │   │       │   ├── DragonBite.java     # Dragon bite
    │   │       │   ├── DragonBreath.java   # Dragon fire breath
    │   │       │   ├── DragonTail.java     # Dragon tail hit
    │   │       │   ├── TailTrail.java      # Wind and bright trail of the tail
    │   │       │   ├── DragonLeap.java     # Leaps away from a hero who stays near
    │   │       │   ├── DragonBurst.java    # Short fire breath while it hovers in the air
    │   │       │   ├── DragonRage.java     # Movie scene when the Dragon gets angry
    │   │       │   ├── DragonGlow.java     # Orange light around the angry Dragon
    │   │       │   └── BurntFloor.java     # Burnt place where it got angry
    │   │       ├── knight/              # The Frostfire Knight and his attacks
    │   │       │   ├── KnightEntity.java   # Frostfire Knight boss: 8 directions
    │   │       │   ├── KnightEntrance.java # Movie scene when the Frostfire Knight appears
    │   │       │   ├── ImpactFrame.java    # When he stamps his foot: the game stands still, and we see him in black and white
    │   │       │   ├── KnightSteps.java    # How he stands, walks and stops, so his pictures always fit together
    │   │       │   ├── KnightSwing.java    # His basic attack: he leans and swings his sword around him
    │   │       │   ├── KnightSlashes.java  # His special attack: slam, stun, dash backward and three flying slashes
    │   │       │   ├── FlyingSlash.java    # One of these slashes in the air
    │   │       │   ├── IceSpikes.java      # Spikes of ice that shoot out of the floor at his slam
    │   │       │   ├── KnightDodge.java    # How he dodges: he is suddenly behind the hero
    │   │       │   ├── KnightBlink.java    # The star of light when he disappears and appears
    │   │       │   ├── IceCopy.java        # The crystal copy that stays at his old place
    │   │       │   ├── IceCrystal.java     # Turns his picture into a crystal with about 30 facets
    │   │       │   └── IceShard.java       # One flying piece of the crystal
    │   │       └── effect/              # Animations, fire, warnings and movie scenes, used by heroes and monsters
    │   │           ├── Animator.java       # Shows the right picture of an animation at the right time
    │   │           ├── FireParticles.java  # Pixel flames: trails and explosions
    │   │           ├── SlamEffect.java     # Ground slam reach, shockwave, cracks
    │   │           ├── CircleWarning.java  # Circle that shows where the Dragon attacks
    │   │           ├── DashWarning.java    # Arrow that shows the dash, or the first flying slash
    │   │           ├── FloatingStones.java # Stones that lift off (the Dragon's scene, the charging Knight)
    │   │           ├── LightRays.java      # Rays of light in the movie scenes
    │   │           ├── MovieScene.java     # What all movie scenes share: camera, darkness, black bars, skipping
    │   │           └── MovieBars.java      # Black bars and flash of the movie scene
    │   └── resources/
    │       ├── style.css             # JavaFX theme & button/table styling
    │       ├── hero-select.css       # Styling of the hero selection screen
    │       ├── game-over.css         # Styling of the Game Over screen
    │       └── assets/               # PNG sprites & backgrounds (kenney.nl / itch.io)
    │           ├── heroes/           # warrior.png, mage.png
    │           ├── monsters/         # Orc, skeleton and vampire sprites
    │           ├── items/            # sword.png, staff.png, ring.png
    │           └── backgrounds/      # arena_bg.png
    └── test/java/                    # Unit tests
```

---

## File-by-File Breakdown

### 1. Root & `data/` — Config & CSV Storage
- **`pom.xml`** — Configures Java version, `javafx-controls`, `javafx-maven-plugin` (`mvn javafx:run`), and optional `sqlite-jdbc`.
- **`data/users.csv`** — Registered accounts (`username,passwordHash`). Passwords are never stored in plain text.
- **`data/heroes.csv`** — Saved heroes, still empty. Planned format: `username,heroType,gold,equippedItemId,ownedItemIds`. Attack isn't saved, so an item bonus is never added twice.
- **`data/results.csv`**, **`data/locks.csv`** *(planned)* — Finished battles for the leaderboard, and the login lock.
- **`data/items.csv`** — Shop items (`id,name,category,price,bonusAtk`).

### 2. `src/main/java/com/arena/model/` — OOP Data Classes
- **`User.java`** *(Encapsulation)* — Fields: `username`, `passwordHash`. Methods: constructor, getters, `toCsvLine()`, `fromCsvLine()`.
- **`Character.java`** *(Abstract Base Class — Abstraction & Encapsulation)* — Fields: `name`, `hp`, `maxHp`, `attack`. Methods: `attack(target)`, `takeDamage(amount)`, `isAlive()`, and `abstract int specialAttack(target)`.
- **`Warrior.java`** *(extends `Character` — Inheritance & Polymorphism)* — High HP (`150`), balanced Attack (`20`). Overrides `specialAttack()` (*Power Strike*: `1.5x` damage + heal `10` HP for each monster hit). Also tracks `ownerUsername`, `gold`, `wins`, and `equippedItemName`.
- **`Mage.java`** *(extends `Character` — Inheritance & Polymorphism)* — Lower HP (`100`), high Attack (`30`). Overrides `specialAttack()` (*Fireball* and *Fire Ring*: `2x` damage).
- **`Monster.java`** *(extends `Character` — Inheritance & Polymorphism)* — Field: `rewardGold`. Overrides `specialAttack()` (*Savage Bite*: `1.3x` damage).
- **`Item.java`** *(Encapsulation)* — Fields: `id`, `name`, `category`, `price`, `bonusAtk`. Methods: getters/setters, `toCsvLine()`, `fromCsvLine()`, `toString()`.

### 3. `src/main/java/com/arena/storage/` — File I/O
- **`FileManager.java`** — Reads/writes `users.csv`, `heroes.csv`, and `items.csv` using `BufferedReader`/`BufferedWriter` (auto-creates `data/` and empty files if missing). Methods: `loadUsers()` / `saveUsers()`, `loadHeroes()` / `saveHeroes()`, `loadItems()` / `saveItems()`.

### 4. `src/main/java/com/arena/service/` — Core Logic
- **`AuthService.java`** *(Security)* — Uses `HashMap<String, User>` for fast lookup and duplicate username checks. Implements `hashPassword()` (SHA-256 via `MessageDigest`), `register()`, and `login()` with a **3-attempt lockout**.
- **`HeroService.java`** *(Hero CRUD + Leaderboard)* — Uses `ArrayList<Character>`. Implements `createHero()` (duplicate name check), `getHeroesByUser()`, `updateHeroName()`, `equipItem()`, `deleteHero()`, and `getLeaderboard()` (sorted by wins descending).
- **`ItemService.java`** *(Item CRUD + Basic & Advanced Search)* — Uses `HashMap<String, Item>`. Implements `addItem()` (duplicate ID/name check), `viewAllItems()`, `updateItem()`, `deleteItem()`, basic search (`searchById`, `searchByName`, `searchByCategory`), `advancedSearch(category, minPrice, maxPrice, minAtk)`, and `buyItem(hero, itemId)`.
- **`BattleService.java`** *(Gameplay + Factory Pattern)* — Implements `createMonster(difficulty)` factory (`1` Skeleton, `2` Orc, `3` Dragon, `4` Vampire, `5` Frostfire Knight) and battle rules (`playerAttack()`, `playerSpecialSkill()`, `monsterAttack()`, `victoryRewards()`). The real-time loop itself is in `BattleView`.

### 5. `src/main/java/com/arena/ui/` & `MainApp.java` — JavaFX GUI
The screens are directly in `ui/`. Everything else of the battle is in 5 folders, so all files about one character are in one place.

**Windows and screens** (`com/arena/` and `ui/`)
- **`MainApp.java`** — Extends JavaFX `Application`, initializes `FileManager` and services, loads `style.css`, and switches scenes between views.
- **`GameWindow.java`** — The window of the game. The game starts in full screen (the two test windows start small). `F11` switches to the small window and back, `Esc` leaves the full screen. All screens are made for 800 x 600, and in full screen everything gets bigger until it fits the height of the monitor. New screens need nothing special: use `window.createScene(screen)` and `window.show(scene)`.
- **`DragonTest.java`** — Only for testing: opens a battle against the Dragon, without login and without other monsters. Keys: `1` Mage, `2` Warrior, `R` Dragon to half health (starts the movie scene), `H` heal, `I` immortal on or off (the health bar still goes down, but fills up again at half health). Open `DragonLauncher.java` and click **Run**, or use `mvn compile javafx:run -Dmain.class=com.arena.DragonTest`.
- **`KnightTest.java`** — The same test for the Frostfire Knight, with the same keys and two more: `N` starts his special attack as soon as he stands still, and `B` starts his dodging. It begins with his movie scene (`Space` skips it). Open `KnightLauncher.java` and click **Run**, or use `mvn compile javafx:run -Dmain.class=com.arena.KnightTest`.
- **`LoginView.java`** — Login & Register form using `PasswordField` (hidden password typing), friendly error/success labels, and 3-attempt lockout feedback.
- **`DashboardView.java`** — Displays the player's heroes (with sprites & stats), Hero CRUD dialogs (Create/Rename/Delete), Leaderboard `TableView`, and navigation buttons to Shop and Battle Arena.
- **`ShopView.java`** — `TableView` of shop items with Basic Search bar, Advanced Search multi-filter controls (Category, Price range, Min ATK), Buy button, and Shop CRUD form.
- **`BattleView.java`** — The battle itself: the map, the camera, keyboard & mouse controls, the screen shake, the kill count, and an `AnimationTimer` game loop that updates the hero, the monsters and the fireballs every frame. It also decides what is drawn in front (`getDepth()`): whoever stands lower on the screen is in front of the others, dead monsters lie on the floor, and the health bars are always visible. While a movie scene or an impact frame is running, everything else stands still.
- **Hero choice & controls** — After login, the player picks the Mage or the Warrior in `HeroSelectView`. Heroes are not saved yet. Left click attacks toward the mouse: Warrior swings a sword, Mage shoots a fireball (hold the button to keep shooting). `Q` uses the special attack: the Warrior's **Power Strike** slams the ground and hits every monster in a circle 5 tiles across (30 damage and 10 HP healed for each monster), but the Warrior can't move for 1 second. The Mage's **Fire Ring** shoots 8 big fireballs in all directions (60 damage) and starts 5 seconds of **blue fire**: the Mage's outline blinks blue, yellow and white with sparks around it, and the Mage shoots bigger, stronger blue fireballs (45 damage instead of 30) for free and 2 times faster. During that time the stamina doesn't refill and Fire Ring can't be used. A white arc around the hero shows the aiming direction. Shift or right click dashes while moving. `I` opens the Shop/Bag menu and pauses the battle. The top right corner shows the kill count of the current battle.
- **`MapView.java`** — Draws the arena from a number grid. It has two inner walls (numbers 7, 8, 9), a closed block (7, 8, 9 above 10, 11, 12) and a column that block heroes, monsters and fireballs. Monsters walk around them and never spawn inside a wall.
- **`GameOverView.java`** — Screen shown 1 second after the hero dies (design: page 16 of `docs/UI-Design.pdf`, styled by `game-over.css`). It fades in and shows the fallen hero, who won, and the kills and time counting up from 0. Buttons: **Try again** (new battle with a new hero of the same type), **Change hero** (back to the hero selection screen) and **Quit** buttons.
- **`HeroSelectView.java`** — "Choose your hero" screen shown after login: a card for the Mage and the Warrior with idle animation, stats, special attack and a Play button (design: page 3 of `docs/UI-Design.pdf`, styled by `hero-select.css`).

**The heroes** (`ui/hero/`)
- **`HeroEntity.java`** *(abstract class)* — What both heroes share in the arena: picture, hitboxes, walking, dash, stun, HP bar, stamina and the aiming arc. While stunned, the hero can't walk, dash or attack, but the dash key already works 0.1 seconds before the stun ends. In the flames of the Frostfire Knight the hero walks slowly, but the dash is as fast as always. Each hero must write its own `tryAttack()`, `trySpecialAttack()`, `updateAttack()` and effects (polymorphism).
- **`MageEntity.java`** / **`WarriorEntity.java`** *(extends `HeroEntity`)* — The attacks of each hero: fireballs, Fire Ring and blue fire; or the sword and the ground slam.
- **`Stamina.java`** — Stamina bar, shown in the bottom left corner, used for dashing (both heroes, 30 per dash) and attacks (Mage: 15 per fireball, 60 per Fire Ring; Warrior: 60 per Power Strike). Each bar holds 100 and regrows 25 per second after a 0.5 second pause.
- **`FireBall.java`** — Animated projectile for the hero's special attack: flies toward an angle, damages the first living monster it touches, and disappears on hitting a monster or wall.
- **`FireBallType.java`** — The three kinds of Mage fireballs (normal, blue, big) with their picture, size and flame colors.
- **`BlueFireEffect.java`** — The blinking outline, the magic circle and the sparks around the Mage during the blue fire.

**What all monsters share** (`ui/monster/`)
- **`MonsterEntity.java`** — A monster in the arena: picture, movement, attacks and HP bar. `loadOrc()` and `loadSkeleton()` set what is different for each one. The Orc is slow but strong; the Skeleton is weak but faster than the player. `loadVampire()` sets up the mini boss. `loadDragon()` loads the Dragon's pictures; what the Dragon does is in `DragonEntity`.
- **`MonsterSpawner.java`** — Decides when and where monsters appear: a Skeleton every 5 seconds, an Orc every 8 seconds, and a boss after every 10 kills (one at a time). The Vampire comes first, then the Dragon, then the Frostfire Knight, and then it starts again with the Vampire. Beating a boss gives the hero back half of their full health. Monsters never appear in a wall, and normally not close to the player or each other.
- **`BossBar.java`** — The name and the wide purple health bar of the Vampire or the Dragon at the top of the screen. It turns orange-red when the Dragon gets angry.
- **`VampireDash.java`** — The Vampire's special skill: it pauses for 1 second while a red arrow on the floor fills up, then dashes at the player. In the last 0.3 seconds the arrow gets a bright edge: the aim is locked, so the player can step aside. The dash itself deals no damage: a hit cancels the player's attack and stuns them for 1 second, then the Vampire bites right away for 2.5x damage. Hitting the Vampire does not stop its dash.

**The Dragon** (`ui/dragon/`)
- **`DragonEntity.java`** — The second boss (`extends MonsterEntity`): 900 HP, slow, and it looks in 8 directions (5 pictures, the left ones are mirrored). It decides what to do next: **near** the hero (2.5 tiles) it only bites or uses its tail, from **far** away it breathes fire. Hits turn it red for a moment but never stop it. At half health it gets angry in a short movie scene (`DragonRage`). From that moment until the scene is over, it can't lose more health. After that its eyes glow, it walks faster and waits less between attacks. What it can do is in the small classes below.
- **`DragonEntrance.java`** — It flies in and lands with a shockwave that pushes a close hero away. It can't be hit in the air.
- **`DragonRoar.java`** — The roar after the landing.
- **`DragonBite.java`** — A quick bite in front of it (15 damage). After two bites it uses its tail.
- **`DragonBreath.java`** — The Dragon's fire: a circle 3 tiles wide follows the player and locks 0.8 seconds before the fire. Then fire fills it for 1 second (15 damage every 0.25 seconds, up to 60), and the burning circle moves after the player at 80 pixels per second (the player walks at 100). Only the circle hurts, and it can't follow through a wall. Then it needs 0.4 seconds to close its mouth, a good moment to hit it. An angry Dragon reaches 7 tiles instead of 5 and makes two circles in a row, 4 tiles wide, with a longer warning (1.6 seconds, locked for 1.05) and 10 damage per hit.
- **`DragonTail.java`** — The tail hit, when the player is beside or behind the Dragon or after two bites. First a wind-up of 0.8 seconds (0.6 when angry): a red circle blinks, the Dragon looks back, lifts its tail and rattles with it, then crouches and pulls the tail to one side while its tip flashes. Then it spins once like a whip: slowly at first, very fast in the middle and slowly again. The body turns first, the tail follows, and at the end the heavy tail swings past the body and comes back. The pictures of the three parts (`TailAim`, `TailSpin`, `TailEnd`) fit together and each one stays for 0.08 seconds, so it looks like one movement. The trail and the hit move from picture to picture too. The tail hits at the moment it passes the player: 15 damage, a burst of pixels and a push of at least 2 tiles. It spins even if the player leaves the circle.
- **`TailTrail.java`** — The lines of wind before the spin, which turn in the same direction and meet at the tail, and the pixel trail behind the tail. Every square remembers how hot it is: the tail makes the squares hot that it passes, and they cool down by themselves. So a fast tail has a long trail, and the trail fades out. Normally it looks like a sharp white slash made of many streaks. When the Dragon is angry, it is flickering fire, and a few small flames stay on the floor for a moment (they don't hurt).
- **`DragonLeap.java`** — The Dragon leaps away if the player stays near for 5 seconds (3.5 when angry) or hides close behind a wall, and it jumps closer if its fire can't reach the player for 2 seconds (1.2 when angry). It crouches, pushes a near player 1 tile with its wings and stuns them, and lands as far from the player as its fire reaches (5 tiles, 7 when angry). In the air it hovers and breathes fire for a moment (`DragonBurst`), and after the landing it breathes fire for longer. It can fly over walls, and can't be hit in the air.
- **`DragonBurst.java`** — The short breath in the air: a circle 2.5 tiles wide follows the player and locks 0.15 seconds after the take-off. A player who was near is stunned from the take-off until the fire leaves the Dragon's mouth (0.75 seconds). Then the circle turns white, and 0.3 seconds later the fire hits it once (20 damage). Walking is too slow then, so a stunned player has about 0.2 seconds to dash out (30 stamina). It goes over walls, and only the circle hurts.
- **`DragonRage.java`** — The movie scene at half health (7 seconds, `Space` skips it). Everything else stands still and nobody can get hurt. Black bars slide in, it gets dark, and the camera flies to the Dragon. It wraps its wings around itself, and its chest beats like a heart, five times and faster and faster. With each beat glowing cracks spread over its body, stones lift off and the camera jumps closer. Then it rips its wings open, roars with a flash, rays of light and a ring of fire, and breathes a column of fire into the sky. The roar pushes a close hero away. After the scene, embers float through the arena until the Dragon is dead, and its body keeps a few weak cracks (the pictures in `assets/monsters/dragon/rage/`).
- **`DragonGlow.java`** — The orange light on the floor: strong in the scene, and weak under the angry Dragon after it.
- **`BurntFloor.java`** — The burnt place with glowing cracks where the Dragon got angry. It stays until the Dragon's body disappears.

**The Frostfire Knight** (`ui/knight/`)
- **`KnightEntity.java`** — The Frostfire Knight (`extends MonsterEntity`): 700 HP. Like the Dragon, he looks in 8 directions (5 pictures, the left ones are mirrored). When he turns while he stands or walks, we see him for a short moment halfway between two sides. When he dies or turns in an attack, the old picture fades out in 0.1 seconds. He holds his sword straight up with both hands and walks to the hero with heavy steps: each one shakes the screen a little and leaves a burning blue footprint (only for the looks, no damage). Then he swings his sword. If the hero stays close to him for too long, he uses his special attack. If he misses the hero two times, or can't reach him, he dodges the hero's attacks for a while. When he dies, he falls on one knee and burns to ash, and only his sword stays. In the normal game he is the next boss after the Dragon, and he appears in a movie scene (`KnightEntrance`).
- **`KnightEntrance.java`** — The movie scene when the Frostfire Knight appears (7 seconds). In the dark, a small star lights up just over the floor and beats three times like a heart. Then a half sphere of blue energy bursts out of it, with spikes of ice at its edge, and bright waves run around it. It collapses into a small point, and for half a second it is dark and quiet. The point flashes, and he kneels there with his sword in the floor. His eyes light up, he lifts his head, stands up and stamps his foot on the floor: first we see an impact frame (`ImpactFrame`), then a cold wave runs out, and blue fire shoots out of the cracks.
- **`ImpactFrame.java`** — An impact frame, like in an anime: for a split second the game stands still, and we see a hit only in black, white and ice blue, with rough ink strokes around it. It comes when the Frostfire Knight stamps his foot at the end of his movie scene: 3 pictures in 0.18 seconds, first him in black, then with flipped colors, then in black again. For people who are sensitive to flashing lights, there are never more than 3 flashes in one second.
- **`KnightSteps.java`** — How he stands, starts to walk, walks and stops. He can only do something new at the end of a breath (he finishes it quickly) or after the right step, and there are extra pictures for starting and stopping. So every picture fits to the one before, and every attack starts in the same pose.
- **`KnightSwing.java`** — His basic attack: slow, very fast, and slow again. He leans far forward and pulls his sword back at his side. Light fills the blade for about 0.5 seconds: that is the warning. Then he stays low, and the sword flies around him in a wide circle (20 damage and a push). His feet stay where they are. The floor breaks in a half circle under the sword (only for the looks). He stays low for a moment, and then he stands up again: for 1 second the player can hit him safely. He can't turn during the swing, so a dash in any direction helps, also behind him. Next to him the sword reaches less far than in front of him, as in the pictures. The light and the arc of fire and ice are in the pictures.
- **`KnightSlashes.java`** — His special attack, against a hero who was close to him (2.5 tiles) for 6 seconds in total. He lifts his leg, and the hero has 0.5 seconds to get away. Then he slams his foot down: a shock wave runs over the floor, spikes of ice shoot out of it and break, and blue fire comes out of the cracks (all of this is only for the looks). A hero who is still close is pushed away and stunned for about 1.6 seconds. He always dashes backward then: he jumps low over the floor, very fast at first, lands low and brakes, and his boots scratch burning lines into the floor. Near a wall he dashes further, so there is always enough space. He stays low with his sword behind him and charges it for 0.9 seconds: light fills the blade, ice and fire fly into it, small stones lift off around him, and the screen trembles more and more. When the sword is full, everything comes out at once: the stones fly away, the floor breaks (the longest cracks run to the hero), and he cuts left, right, left without standing up. Each cut sends a slash to the hero. The only sign for the hero is that "Stunned!" disappears, 0.3 seconds before the first slash arrives: now only a dash helps. The flames make the hero walk slowly until the last slash, but the dash is as fast as always, and the slam fills the dash energy for three dashes. A hero who gets away from the slam isn't stunned or slow, and can hit him while he charges, but has to watch the sword: when it is full, the slashes come. At the end he slowly stands up and rests. The signs on the floor (a red circle before the slam, and a line that turns white before the first slash) are finished but turned off for now: `SHOW_WARNINGS` in this class turns them on.
- **`FlyingSlash.java`** — One slash in the air: a sharp blade of ice with long blue flames behind it. The first one leans like `/`, the second one like `\`, and the last one is two blades that cross like an X. It starts slowly and gets faster and faster (1000 pixels per second faster every second). At the normal distance of 4 to 5 tiles it needs about 0.4 seconds, and at 10 tiles only about 0.7 seconds, so running far away doesn't help much. The faster it is, the longer its flames, the wider the crack it breaks into the floor (only for the looks), and the bigger the burst of ice when it breaks on a wall. It hits the hero once. The first two do 15 damage, the last one is wider and 20% faster and does 20.
- **`IceSpikes.java`** — The spikes of ice at his slam. They come out in front of him and at his sides, the inner ones first, stand for a moment and break into pieces. None come out in walls or right next to the hero, so we always see him. They do no damage.
- **`KnightDodge.java`** — He starts to dodge when his sword misses a close hero two times in a row, or when the hero is further than 3 tiles away for about 5 seconds. Then he doesn't attack. He looks at the hero, walks backward when the hero comes closer, and follows when the hero walks away. About 0.2 seconds before any attack hits him (sword, fireball, Power Strike or Fire Ring), he disappears in a flash. He is gone for 0.13 seconds, and after another flash he stands calmly behind the hero, about 2 tiles away. From the first flash on, nothing can hit him for 0.35 seconds. Each attack costs him one dodge. After the third dodge, or when no attack could hit him for 3 seconds, he makes a last step behind the hero, stands there for 0.3 seconds, and starts his special attack with the slam.
- **`KnightBlink.java`** — The flash at both places: a star of light, its light on the floor, and his white figure. When he disappears, the figure shrinks into a thin line of light. Behind the hero the line opens again, and he gets his normal colors back.
- **`IceCopy.java`** — The crystal copy of him that stays at his old place, with small spikes of ice at its feet. Light runs over it once. When the fireball or the sword hits it, all its edges shine, and then it bursts. All of this is only for the looks.
- **`IceCrystal.java`** — Turns his picture into a crystal, in every pose. It chooses about 30 random points on him, and every pixel belongs to the nearest point: these are the facets, like on a cut gem. Each facet is bright on one side and dark on the other, with a white line between two facets.
- **`IceShard.java`** — One facet of the crystal after it burst: it spins away from the hero's attack, falls on the floor and melts.

**Effects that heroes and monsters use** (`ui/effect/`)
- **`Animator.java`** — Shows the right picture of an animation at the right time. For the heroes and monsters it also enlarges each picture itself (`makeSharp()`), because JavaFX makes small pictures blurry when it enlarges them.
- **`FireParticles.java`** — Small pixel flames: trails behind fireballs, explosions when they hit, the Fire Ring blast, the Dragon's breath and burst, its column of fire in the movie scene, embers and smoke, the sparks and the hit of its tail, and the Frostfire Knight's burning footprints, the sparks of his hit, the shock wave of his slam, the glowing cracks in the floor and the fire that shoots out of them, the stones that jump out of it, and the flames behind his foot. There are three of them: in front of everyone, right in front of the Dragon, and on the floor under the hero.
- **`SlamEffect.java`** — The circle on the floor for the Warrior's ground slam: in the air, the reach fills up; on landing, a flash, two shockwaves, and pixel-style glowing cracks, rocks, dust and sparks.
- **`CircleWarning.java`** — The pixel-style red circle on the floor for the fire, the burst and the tail hit. It turns white in the last moment of the burst. It disappears when the attack starts (in the burst: when the fire hits).
- **`DashWarning.java`** — The pixel-style arrow on the floor that shows where the Vampire will dash, or where the first slash of the Frostfire Knight will fly. For the knight it turns white when the hero has to dash, but it is turned off for now (see `KnightSlashes.java`).
- **`FloatingStones.java`** — Small stones that lift off the floor. In the scene of the Dragon they rise with each heartbeat, fall down, and fly away at the roar. Around the Frostfire Knight they rise while he charges his sword, and fly away at his first slash.
- **`LightRays.java`** — The wide rays of light in the movie scenes: orange behind the roaring Dragon, and blue behind the half sphere of the Frostfire Knight.
- **`MovieScene.java`** *(abstract class)* — What all movie scenes share: everything else stands still, black bars slide in, it gets dark, the camera flies to a boss and back to the hero at the end, and `Space` skips it. `DragonRage` and `KnightEntrance` extend it, and only say what happens in their scene (`play()`) and what it looks like after skipping (`jumpToEnd()`).
- **`MovieBars.java`** — The black bars, the white flash and "Space: skip" on the screen.

### 6. `src/main/resources/` — Styles & Assets
- **`style.css`** — Fonts, dark RPG theme colors, button hover styles, and table styling.
- **`assets/`** — PNG sprites for heroes, monsters, items, and arena background (from Kenney.nl / itch.io). `Mage_Idle.png`, `Fire_Spell_Blue.png`, `Soldier_Slam.png`, `Mage_Death.png`, `Mage_Special.png`, `Skeleton_Hurt.png` and `Vampire_Hurt.png` were made for this project from the original sprites. The Mage pictures also got a shadow like the Warrior's. The pictures in `monsters/dragon/` are based on a dragon design that our team made with an AI tool. An AI assistant wrote the code that redrew it for all directions. The pictures in `monsters/knight/` were made in the same way: his design comes from AI pictures (the rules of the tools still have to be checked), and an AI assistant wrote the code that draws him as a 3D model, picture by picture. `fonts/PixelifySans.ttf` is from Google Fonts (SIL Open Font License, included next to it), and so is `fonts/VT323.ttf`, used for numbers. `Mira_Faces.png` (her faces for blinking and talking) was edited from her original portraits; how to use it is in [docs/setha-plan.md](docs/setha-plan.md). `shop/` has Mira, the shop seller (by [theholocl](https://theholocl.itch.io), free to use in games, not to be shared as an asset pack).

---

## Team Task Division (3 Members)

| Member | Responsibilities |
| :--- | :--- |
| **Member 1 — Lyfang** | `pom.xml`, `User.java`, `AuthService.java` (hashing, lockout), `FileManager.java` (CSV I/O), `LoginView.java`. Planned: `HeroSave.java`, `BattleResult.java`, `ProgressService.java`, `ProfileView.java`, `LeaderboardView.java`, `login.css` ([guide](docs/lyfang-plan.md)) |
| **Member 2 — Sak** | `MainApp.java`, `Character.java`, `Warrior.java`, `Mage.java`, `Monster.java`, `BattleService.java` (combat & Enemy factory), `BattleView.java`, `HeroEntity.java`, `MageEntity.java`, `WarriorEntity.java`, `HeroSelectView.java`, `GameOverView.java` + sprites/animations |
| **Member 3 — Setha** | `Item.java`, `HeroService.java`, `ItemService.java` (CRUD + basic & advanced search), `DashboardView.java`, `ShopView.java`, `style.css` |

### Git Workflow
- All 3 members work directly on `main` since each member owns separate files.
- Always run `git pull` before starting work and again before pushing.
- Stick to your own assigned files, coordinate before editing shared configs (`pom.xml`, `README.md`, `AGENTS.md`, `docs/*`), and keep `main` clean and buildable.

---

## Project Timeline

| Milestone | Date | Deliverable | Weight |
| :--- | :--- | :--- | :---: |
| Project proposal submission | 21-Dec-26 | Proposal PDF ([draft](docs/project-proposal.md)) | 10% |
| Progress follow-up 1 | 29-Dec-26 | Live update + video | 10% |
| Progress follow-up 2 | 05-Jan-27 | Live update + video | 10% |
| Progress follow-up 3 | 12-Jan-27 | Live update + video | 10% |
| Progress follow-up 4 | 19-Jan-27 | Live update + video | 10% |
| Final submission | 23-Jan-27 | Code + Report PDF + Demo video | 30% |
| Presentation + Demo | TBD | Live presentation & video | 20% |
