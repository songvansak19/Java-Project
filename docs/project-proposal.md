<!-- ===================================================== -->
<!-- COVER PAGE (Place on Page 1 when exporting to PDF)    -->
<!-- ===================================================== -->

# Project Proposal

**Project Title:** RPG Battle Arena  
**Course:** PDI2026 — SE Team Project  
**Team Number:** `SE-Team 6`  
**Team Members:**
`Song Vansak`,
`Sron Lyfang`,
`Mony Viseth Setha`

**Submission Date:** 21 December 2026  

---

## 1. Introduction to Project Topic

### a. Topic Name
**RPG Battle Arena** — A Java + JavaFX Turn-Based Role-Playing Game with Hero Management, Item Shop, and Secure Player Accounts.

### b. Objective
The objective of **RPG Battle Arena** is to build an interactive, user-friendly desktop RPG application in Java that demonstrates core Object-Oriented Programming (OOP) principles (**Encapsulation, Abstraction, Inheritance, Polymorphism**), clean data structures, persistent **File I/O** (CSV storage), and **security best practices** (SHA-256 password hashing, hidden password input, and login attempt limits).

Players register and log into their accounts, create and manage custom heroes (`Warrior` or `Mage`), battle preset monsters in turn-based combat to earn Gold and Wins, search and filter items in the Item Shop to upgrade their heroes, and compete on a global Leaderboard—all inside a **JavaFX GUI** (+Bonus).

---

## 2. Team Structure

### a. Team Member Information & Roles

| Profile Picture | Member Name | Role | Description & Responsibilities |
| :---: | :--- | :--- | :--- |
| `[Photo 1]` | `[Member 1 Name]` | **Auth, Security & Storage Lead** | `[Short description / student ID]`. Owns `pom.xml`, `User.java`, `AuthService.java` (SHA-256 hashing, duplicate check, 3-attempt lockout), `FileManager.java` (CSV File I/O), and `LoginView.java`. |
| `[Photo 2]` | `[Member 2 Name]` | **Game Engine & OOP Lead** | `[Short description / student ID]`. Owns `Character.java`, `Warrior.java`, `Mage.java`, `Monster.java`, `BattleService.java` (turn-based combat & Enemy factory), `BattleView.java`, and game sprites/animations. |
| `[Photo 3]` | `[Member 3 Name]` | **CRUD, Search & UI Lead** | `[Short description / student ID]`. Owns `Item.java`, `HeroService.java`, `ItemService.java` (CRUD + basic & advanced multi-filter search), `MainApp.java`, `DashboardView.java`, `ShopView.java`, and `style.css`. |

---

## 3. Project Requirement Features

| Module | Feature | Description |
| :--- | :--- | :--- |
| **Authentication & Security** | Register account | Create a new player account with **duplicate username check** and friendly validation messages. |
| | Password hashing | Hash passwords using **SHA-256** (`MessageDigest`) before storing in `users.csv`; never store plain text. |
| | Secure login & lockout | Hide password input using JavaFX `PasswordField` and lock out after **3 consecutive failed attempts**. |
| **Hero Management (CRUD)** | Create hero | Choose hero class (`Warrior` or `Mage`), verify unique hero name (**duplicate check**), and initialize default HP, Attack, and Gold. |
| | View heroes | Display all heroes belonging to the logged-in player with class, HP, Attack, Gold, Wins, and equipped item. |
| | Update hero | Rename a hero or equip a purchased item to permanently boost Attack. |
| | Delete hero | Remove an existing hero with confirmation and friendly status feedback. |
| | Leaderboard | Rank and display top heroes sorted by total wins descending. |
| **Item Shop & Search (CRUD)** | Manage shop items | **Create, Read, Update, Delete** shop items (`ID`, `Name`, `Category`, `Price`, `Bonus ATK`) with **duplicate ID/name check**. |
| | Basic search | Search shop items by a single criterion: **ID**, **Name**, or **Category** (e.g., Sword, Staff, Ring). |
| | Advanced search | Filter items using **multiple criteria simultaneously** (Category + Min/Max Price + Minimum Bonus Attack). |
| | Buy item | Purchase an item with Hero Gold, deduct balance, equip the item, and apply its Attack bonus. |
| **Battle Arena** | Select opponent | Choose an enemy difficulty (`Goblin`, `Orc`, `Dragon`) spawned via a **Factory** method in `BattleService`. |
| | Turn-based combat | Players take turns choosing **Basic Attack** or **Special Skill** (polymorphic behavior for `Warrior`, `Mage`, and `Monster`) with HP bars and visual hit animations. |
| | Battle rewards | Award Gold and increment Wins upon victory, restore HP after battle, and display a battle summary. |
| **Data Persistence (File I/O)** | CSV save & load | Automatically load on startup and save changes to `data/users.csv`, `data/heroes.csv`, and `data/items.csv`. |
| **Bonus Features** | JavaFX GUI | Full desktop GUI (`LoginView`, `DashboardView`, `ShopView`, `BattleView`) styled with CSS and free pixel-art assets (Kenney.nl / itch.io). |
| | SQLite Database *(Stretch)* | Optional local `game.db` SQLite persistence alongside CSV export. |

---

## 4. Development Planning

| Week | Dates | Milestone | Planned Features & Tasks | Assigned To |
| :---: | :--- | :--- | :--- | :--- |
| **Week 1** | 15-Dec – 21-Dec | **Proposal Submission** | Finalize topic, features, UML class diagram, Maven + JavaFX project skeleton, and submit Proposal PDF. | All Members |
| **Week 2** | 22-Dec – 29-Dec | **Progress Follow-up 1** | Implement all `model/` classes (`User`, `Character`, `Warrior`, `Mage`, `Monster`, `Item`), `FileManager` CSV I/O, and `AuthService` (hashing + 3-attempt lockout) + `LoginView`. | Member 1 & Member 2 |
| **Week 3** | 30-Dec – 05-Jan | **Progress Follow-up 2** | Implement `HeroService` (Hero CRUD + duplicate check + leaderboard), `ItemService` (Item CRUD + basic & advanced search), and `DashboardView` + `ShopView`. | Member 3 & Member 1 |
| **Week 4** | 06-Jan – 12-Jan | **Progress Follow-up 3** | Implement `BattleService` (turn-based combat + Monster factory + rewards) and `BattleView` (sprites, HP bars, Attack/Special Skill buttons, hit animations). | Member 2 & Member 3 |
| **Week 5** | 13-Jan – 19-Jan | **Progress Follow-up 4** | Integrate all screens in `MainApp`, apply `style.css` & Kenney.nl/itch.io assets, test edge cases (duplicates, invalid inputs, lockout, file persistence), optional SQLite bonus. | All Members |
| **Week 6** | 20-Jan – 23-Jan | **Final Submission & Demo** | Bug fixes, code cleanup, record demo video, write Final Report PDF (with screenshots & meeting history), package `TeamNumber-RPGBattleArena.zip`, prepare 10-min presentation. | All Members |

---

## 5. Design of UML Class Diagram

### a. Class List

| Package | Class | Responsibility |
| :--- | :--- | :--- |
| `com.arena` | `MainApp` | JavaFX `Application` entry point; initializes services and switches scenes. |
| `com.arena.model` | `User` | Stores player credentials (`username`, `passwordHash`) and CSV conversion. |
| `com.arena.model` | `Character` *(abstract)* | Base combat entity with `name`, `hp`, `maxHp`, `attack`, `attack()`, `takeDamage()`, and abstract `useSpecialSkill()`. |
| `com.arena.model` | `Warrior` | Subclass of `Character` (high HP, *Power Strike* special skill + hero progression fields). |
| `com.arena.model` | `Mage` | Subclass of `Character` (high Attack, *Fireball* special skill + hero progression fields). |
| `com.arena.model` | `Monster` | Subclass of `Character` (adds `rewardGold`, *Savage Bite* special skill). |
| `com.arena.model` | `Item` | Shop/equipment item (`id`, `name`, `category`, `price`, `bonusAtk`). |
| `com.arena.storage` | `FileManager` | Reads and writes `users.csv`, `heroes.csv`, and `items.csv`. |
| `com.arena.service` | `AuthService` | Registration, SHA-256 hashing, login verification, and 3-attempt lockout. |
| `com.arena.service` | `HeroService` | Hero CRUD, duplicate name check, item equipping, and Leaderboard ranking. |
| `com.arena.service` | `ItemService` | Item CRUD, duplicate check, basic search, advanced multi-filter search, and purchases. |
| `com.arena.service` | `BattleService` | Monster factory (`createMonster`) and turn-based combat logic. |
| `com.arena.ui` | `LoginView`, `DashboardView`, `ShopView`, `BattleView` | JavaFX GUI screens interacting with the service layer. |

### b. UML Class Diagram & Relationships

```mermaid
classDiagram
    class User {
        -String username
        -String passwordHash
        +getUsername() String
        +getPasswordHash() String
        +toCsvLine() String
        +fromCsvLine(String) User
    }

    class Character {
        <<abstract>>
        #String name
        #int hp
        #int maxHp
        #int attack
        +attack(Character target) int
        +takeDamage(int amount) void
        +isAlive() boolean
        +restoreHp() void
        +useSpecialSkill(Character target)* int
    }

    class Warrior {
        -String ownerUsername
        -int gold
        -int wins
        -String equippedItemName
        +useSpecialSkill(Character target) int
        +toCsvLine() String
    }

    class Mage {
        -String ownerUsername
        -int gold
        -int wins
        -String equippedItemName
        +useSpecialSkill(Character target) int
        +toCsvLine() String
    }

    class Monster {
        -int rewardGold
        +getRewardGold() int
        +useSpecialSkill(Character target) int
    }

    class Item {
        -String id
        -String name
        -String category
        -int price
        -int bonusAtk
        +toCsvLine() String
        +fromCsvLine(String) Item
    }

    class FileManager {
        +loadUsers() Map~String, User~
        +saveUsers(Map~String, User~) void
        +loadHeroes() List~Character~
        +saveHeroes(List~Character~) void
        +loadItems() Map~String, Item~
        +saveItems(Map~String, Item~) void
    }

    class AuthService {
        -Map~String, User~ users
        -Map~String, Integer~ failedAttempts
        +hashPassword(String) String
        +register(String, String) boolean
        +login(String, String) User
    }

    class HeroService {
        -List~Character~ heroes
        +createHero(String, String, String) Character
        +getHeroesByUser(String) List~Character~
        +updateHeroName(String, String) boolean
        +equipItem(Character, Item) void
        +deleteHero(String) boolean
        +getLeaderboard() List~Character~
    }

    class ItemService {
        -Map~String, Item~ items
        +addItem(Item) boolean
        +updateItem(Item) boolean
        +deleteItem(String) boolean
        +searchById(String) Item
        +searchByName(String) List~Item~
        +searchByCategory(String) List~Item~
        +advancedSearch(String, Integer, Integer, Integer) List~Item~
        +buyItem(Character, String) boolean
    }

    class BattleService {
        +createMonster(int difficulty) Monster
        +playerAttack(Character, Monster) int
        +playerSpecialSkill(Character, Monster) int
        +monsterTurn(Monster, Character) int
        +applyVictoryRewards(Character, Monster) void
    }

    class MainApp {
        +start(Stage) void
        +showLogin() void
        +showDashboard() void
        +showShop() void
        +showBattle() void
    }

    Character <|-- Warrior : extends
    Character <|-- Mage : extends
    Character <|-- Monster : extends

    User "1" --> "0..*" Warrior : owns
    User "1" --> "0..*" Mage : owns
    Warrior "0..*" --> "0..1" Item : equips
    Mage "0..*" --> "0..1" Item : equips

    AuthService --> FileManager : uses
    AuthService "1" o-- "*" User : manages
    HeroService --> FileManager : uses
    HeroService "1" o-- "*" Character : manages
    ItemService --> FileManager : uses
    ItemService "1" o-- "*" Item : manages
    BattleService ..> Monster : creates (Factory)
    BattleService ..> Character : battles

    MainApp --> AuthService
    MainApp --> HeroService
    MainApp --> ItemService
    MainApp --> BattleService
```
