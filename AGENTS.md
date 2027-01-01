# Project Rules

These rules are for the team and for any AI assistant that works on this project.

## For AI Assistants: Start Here

### 1. Find out who you are helping
Check `git config user.name`. If it isn't in the table, ask which member it is before changing any file.

| Member | Git name | Guide to read first | Files they own |
|---|---|---|---|
| **Lyfang** | `lyfang519` | `docs/lyfang-plan.md` | `pom.xml`, `User`, `AuthService`, `FileManager`, `LoginView`, and the new files in the guide |
| **Sak** | `saksaksak7473` | `docs/sak-plan.md` | `MainApp`, `GameWindow`, `DragonTest`, `DragonLauncher`, `Character`, `Warrior`, `Mage`, `Monster`, `BattleService`, `BattleView`, `HeroSelectView`, `GameOverView`, `hero-select.css`, `game-over.css`, and the hero (`HeroEntity`, `MageEntity`, `WarriorEntity`), monster, spawner and effect files in `ui/` |
| **Setha** | `Mony Viseth Setha` | `docs/setha-plan.md` | `Item`, `ItemService`, `HeroService`, `MenuView`, `ShopView`, `InventoryView`, `DashboardView`, `ShopTest`, `style.css` |

Then read `docs/game-modes-plan.md` for the game rules and how the three parts connect. The design of every screen is in `docs/UI-Design.pdf`.

### 2. Stay in that member's part
- Change only the files that member owns. If another member's file has to change, don't edit it: explain what is needed, so the user can ask that teammate.
- Do the tasks in the order of the guide, one at a time. Don't build a teammate's task, even if it is missing. Use a small temporary stand-in outside the project for testing.
- Don't change the methods in the "How the parts connect" table of `docs/game-modes-plan.md` before the team agrees.
- If the code and a guide say different things, tell the user instead of guessing.

### 3. Write code a student can explain
- Every member has to explain their own code in the presentation. Keep it simple, and follow the style of the files around it.
- Use clear names and short comments. Avoid advanced patterns and new libraries unless the user asks for them.
- After a change, explain in simple English what changed and why.

### 4. Be careful with data and Git
- Commit or push only when the user asks.
- Don't commit test accounts or saves from `rpg-battle-arena/data/`. `items.csv` may be committed, because it holds the shop.
- Never save or print passwords as plain text. Store only the hash.
- Don't add pictures, fonts or sounds without checking that the license allows it.

### 5. Check before saying it works
- Run `mvn -q compile` in `rpg-battle-arena/` (Java 25) after every change.
- Run the game with `mvn compile javafx:run`, only the shop with `mvn compile javafx:run -Dmain.class=com.arena.ShopTest`, or only the Dragon with `-Dmain.class=com.arena.DragonTest`.
- Go through the checklist at the end of the member's guide, and say honestly what wasn't tested.
- When a task is finished, update its status in that member's guide.

## Keep `README.md` Up to Date
Whenever important project information is decided, added, or changed, proactively update `README.md` in the same turn without waiting to be asked.

Important information includes:
- New, modified, or removed features and gameplay mechanics
- Folder structure, architecture, or file-by-file design changes
- Tech stack, framework, build tool, dependency, or asset updates (e.g., Maven, JavaFX, SQLite)
- Setup, build, or run instructions
- Team task division, milestones, or submission requirements

Keep updates concise, well-structured, and consistent with the existing sections in `README.md`.

## Team Git Workflow & Clean `main` Branch Rules

### 1. Work Directly on `main`
- All 3 team members work directly on the `main` branch since each member owns separate files.
- Always run `git pull` before starting work and again before pushing.

### 2. Stick to Assigned Files
- Each member edits only their own assigned files.
- Coordinate with teammates before editing shared configs (`pom.xml`, `README.md`, `AGENTS.md`, `docs/*`, `.gitignore`) or another member's files.
- Exceptions: each member can update their own guide in `docs/`, and the parts of `README.md` about their own work.

### 3. Keep `main` Clean & Buildable
- **Always buildable:** Verify the project compiles cleanly before committing and pushing to `main`.
- **No generated or local junk:** Never commit `target/`, `*.class`, IDE-specific files (`.vscode/`, `.idea/`), or OS files (`.DS_Store`, `Thumbs.db`).
- **Focused commits:** Keep commits small with clear messages; avoid mixing unrelated documentation and feature changes in the same commit.
- **Protect history:** Never force-push (`git push --force`) or rewrite commit history on `main`.
