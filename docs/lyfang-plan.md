# Lyfang's part: saving, login, profile and leaderboard

**Status:** the plan and the design are ready. The code isn't written yet.

Login, register, password hashing and the 3-attempt lock already work. But only accounts are saved: gold, items and results are lost when the game closes. This part fixes that.

It also covers a big part of the teacher's checklist: file storage, security, create/read/update/delete, search, and the database bonus.

**Design:** pages 1, 2 and 4 to 6 of [UI-Design.pdf](UI-Design.pdf). Page 3 shows the new Profile and Leaderboard buttons.

## What the team decided
- Each account has one Mage and one Warrior. Each hero has its own gold and items.
- Endless and Story use the same saved hero.
- Every finished battle is saved for the leaderboard.
- The leaderboard compares accounts **on one computer**. No server or internet is needed.
- CSV files first. SQLite is the last step, only if there is time.
- No "forgot password": the player makes a new account.

## Dates

| By | Lyfang |
|---|---|
| 5 January (follow-up 2) | Task 1: saving |
| 12 January (follow-up 3) | Tasks 2, 3 and 4 |
| 16 January | Task 5, then decide on SQLite |
| 19 January (follow-up 4) | Everything connected and tested |
| 23 January | Final submission |

If time is short, tasks 1 to 3 come first.

## Task 1: save heroes and results
Start here, because gold, the profile and the leaderboard need it.

**New files in `data/`:**

| File | One line holds | Example |
|---|---|---|
| `heroes.csv` | username, hero type, gold, equipped item ID, owned item IDs | `sak_01,Warrior,130,S4,S1;S4` |
| `results.csv` | username, mode, hero type, kills, seconds, won, date | `sak_01,Endless,Mage,42,363,false,2027-01-10` |

- Owned items are separated by `;`, because `,` already separates the columns.
- No equipped item or no items: leave that part empty, like `sak_01,Mage,500,,`. Use `line.split(",", -1)`, as `User` does, or Java drops the empty parts.

**New classes:**

| Class | What it does |
|---|---|
| `model/HeroSave.java` | One line of `heroes.csv`, with `toCsvLine()` and `fromCsvLine()` like `User` |
| `model/BattleResult.java` | One line of `results.csv`, same idea |
| `service/ProgressService.java` | What the other screens use (below) |

```java
HeroSave loadHero(String username, String heroType)   // no save yet: 500 gold, no items
void saveHero(HeroSave save)                          // replaces the old save of this hero
void resetHero(String username, String heroType)      // back to 500 gold, no items
void addResult(BattleResult result)
List<BattleResult> getResults()
void deleteUser(String username)                      // removes heroes and results
```

`FileManager.java` gets `loadHeroes()` / `saveHeroes()` and `loadResults()` / `saveResults()`, written like `loadUsers()` / `saveUsers()`: a missing file gives an empty list, and a bad line is skipped.

**Be careful:**
- **Don't save attack.** Start with the hero's normal attack and equip the item again. If you save attack with the bonus, the bonus is added again after every load.
- `Warrior` and `Mage` already have a `toCsvLine()` in an older format, and it saves attack. Don't use it for this.
- "Sak" and "sak" are the same account, so compare usernames without looking at capital letters.
- Write to a temporary file first, then replace the real file with `Files.move(..., StandardCopyOption.REPLACE_EXISTING)`. Then a crash can't destroy the saves.

## Task 2: better login lock
File: `AuthService.java`

- 3 wrong passwords lock the account for 30 seconds. After that, the player gets 3 new attempts.
- Save it in `locks.csv`: username, failed attempts, locked until. Example: `sak_01,3,1799582400000`. The last number is `System.currentTimeMillis() + 30_000`, or 0 when not locked.
- A right password removes the line.
- Restarting the game must not skip the lock. Today it does.
- Only save this for accounts that exist. Count unknown usernames in memory, as now.
- Add `getLockSeconds(username)` so the login screen can show the countdown.

## Task 3: login screen
Files: `LoginView.java`, new `login.css`. Design: pages 1 and 2.

- Login and Register are two tabs. Register asks for the password twice.
- The Show button shows the password: put a `TextField` and a `PasswordField` in the same place and show one of them.
- Use the messages from page 2. The locked message counts down every second with a JavaFX `Timeline`.
- Copy the colors and the font from `hero-select.css`. Look at `HeroSelectView.java` to see how the font is loaded.
- The title is "Dungeon Arena", not "RPG Battle Arena".

| Color | Use |
|---|---|
| `#24131a` | panels |
| `#3a2130` | text fields |
| `#7d5245` | borders |
| `#f7ead7` | text and the open tab |
| `#ffd15c` | main button |
| `#ff8a7a` / `#8be08b` | error / success message |

## Task 4: profile
File: new `ui/ProfileView.java`. Design: pages 4 and 5.

- Shows both heroes with gold and equipped item, then best kills, fastest Story win, battles and wins.
- **Change password:** old password, then the new one twice. Add `changePassword(username, oldPassword, newPassword)` to `AuthService`. The username is part of the hash, so always use `hashPassword()`.
- **Reset hero:** ask first. Gold goes back to 500 and the items are gone, but the results stay.
- **Delete account:** ask for the password. Remove the account's lines from **all** files.
- **Log out** goes to the login screen.

## Task 5: leaderboard
File: new `ui/LeaderboardView.java`. Design: page 6.

- **Endless:** most kills first. With the same kills, the longest time is better.
- **Story:** only wins, fastest first. This tab stays empty until Sak finishes Story.
- Each player is shown once, with their best result that fits the filters.
- **Basic search:** player name. **Advanced search:** hero and minimum kills, used together with the name and the mode.
- The player's own row is highlighted. Show "No results yet" when the table is empty.

## Task 6 (bonus): SQLite
Only if tasks 1 to 5 are finished by 16 January.

- New `storage/DatabaseManager.java` with the same load and save methods as `FileManager`, saved in `data/game.db`. `sqlite-jdbc` is already in `pom.xml`.
- Use `PreparedStatement` with `?`, never text joined with `+`. This protects against SQL injection, and it's a good security point for the report.
- Keep the CSV code. The teacher also wants file storage.

## What the others do
- **Sak** connects your classes in `MainApp`, adds the Profile and Leaderboard buttons, reports each battle, and adds gold for each kill. See "Connect saving" in [sak-plan.md](sak-plan.md).
- **Setha** adds a method that gives saved items back to the hero, and keeps the item IDs the same. See task 2 in [setha-plan.md](setha-plan.md).
- **You** also add `loadItems()` / `saveItems()` to `FileManager` for the shop items in `items.csv`, with Setha's `Item.toCsvLine()` and `fromCsvLine()`.
- `DashboardView.java` is empty. The Profile and the Leaderboard replace it, so the team can remove it.

## After saving works: save files and Git
Everyone's test accounts are in Git now, which causes conflicts. When task 1 is done, Lyfang stops tracking `users.csv`, `heroes.csv`, `results.csv` and `locks.csv`. `items.csv` stays in Git, because it holds the shop.

**Tell the team first.** Everyone copies their `data/` folder before pulling that change, because Git may remove the files.

## Checklist
- [ ] Buy and equip a sword, close the game, open it again: same gold, item and attack. Do it twice, and attack must not grow.
- [ ] The Mage and the Warrior don't share gold or items. Two accounts don't either.
- [ ] Lock an account and restart the game: still locked. After 30 seconds, login works.
- [ ] Change the password: the old one fails and the new one works.
- [ ] Delete an account: its lines are gone from every file, and other accounts are unchanged.
- [ ] Put a broken line in each file: the game still starts.
- [ ] The leaderboard order, search and filters are right, also when there are no results.
