# Setha's part: shop, bag, items and Mira

**Status:** the design and the pictures are ready. The new screens aren't built yet.

The shop and the bag already work: search, buy, equip and discard. This part gives them the new look, adds item classes, and brings Mira to life.

It covers these points of the teacher's checklist: create/read/update/delete, duplicate check, basic search, advanced search and friendly messages.

**Design:** pages 10 to 14 of [UI-Design.pdf](UI-Design.pdf). The game rules are in [game-modes-plan.md](game-modes-plan.md).

**Your files:** `Item.java`, `ItemService.java`, `MenuView.java`, `ShopView.java`, `InventoryView.java`, `style.css`, `ShopTest.java`

## Task 1: items and classes
Start here, because Sak and Lyfang need it.

- Add the five classes to `Item`: **Common → Uncommon → Rare → Epic → Legendary**.
- Choose the items, and the class, price and attack of each one. The items and prices in the PDF are only examples.
- A new hero has 500 gold. After saving works, each kill gives gold (Skeleton 25, Orc 60, Vampire 150, Dragon 250), so items can cost more than 500.
- Keep the item list in one place, for example a method `addDefaultItems()` in `ItemService`. `MainApp` and `ShopTest` both call it, and you can change prices without touching `MainApp`.
- `MainApp` creates two items with `new Item(id, name, category, price, bonusAtk)` today. If adding the class changes this, **tell Sak**, so `MainApp` is updated at the same time and the project still compiles.

## Task 2: help with saving
- Add a method to `ItemService` that gives a saved item back to the hero without paying. If the item is no longer in the shop, skip it.
- Don't change item IDs once people have saves.
- Update `toCsvLine()` and `fromCsvLine()` in `Item` for the class. Lyfang uses them for `items.csv`.

## Task 3: shop screen
Design: pages 11 and 12.

- **Top:** Shop and Bag tabs, gold, and Close with the `E` key.
- **Left:** Mira under the striped stall roof, with a speech bubble.
- **Middle:** search box and a **Filters** button, then the item cards in 2 columns with picture, name, class and price. Items the hero can't afford have a grey price, and owned ones say "Owned".
- **Right:** the selected item with a big picture, its class, attack before and after, and the Buy button.
- **Filters box:** category, min and max price, min attack.
- Draw the roof stripes as separate solid blocks, not as a color gradient, so they stay sharp.
- Pictures are in `assets/shop/` (`Power_Ring.png`, `Mira_Faces.png`) and `assets/items/swords/`. Iron Sword uses the silver sword picture.

The PDF doesn't show the item classes yet, so you choose how they look.

## Task 4: bag screen
Design: page 14.

- The same frame as the shop, but without Mira, because in Story the bag also opens away from the stall.
- Shows the item cards with their class, which one is equipped, and the Equip and Discard buttons. For the equipped item, the Equip button says Unequip.

## Task 5: Mira's animations
![Mira in the shop](mira-animations.gif)

Full video with every state and a slow blink: [mira-animations.mp4](mira-animations.mp4). The same states are on page 13 of `docs/UI-Design.pdf`.

**Pictures:** `assets/shop/Mira_Faces.png` is one row of 8 pictures, each 256x256. Picture `n` starts at x = `n * 256`. Show one at a time with `imageView.setViewport(new Rectangle2D(n * 256, 0, 256, 256))`.

| 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|
| smile | eyes half closed | eyes closed | round mouth | open mouth | laugh | sad | sad, talking |

**States:** while she talks, repeat the talking pictures. When the text is finished, show the resting picture.

| When | Talking | Resting | Lines (pick one at random) |
|---|---|---|---|
| The shop opens | 0, 3, 4, 3 | 0 | "Welcome back! Still in one piece?" / "Need a better sword?" / "Fresh blades, warm scarves!" |
| Click on an Epic or Legendary item | 3, 4 | 3 | "Ooh, good eye! That one is special." / "Careful, that one is powerful!" |
| Item bought | 5, 3 | 5 | "Great choice! Go get them!" / "That one suits you!" |
| Not enough gold | 6, 7 | 6 | "Oh, you need more gold for that one." / "Come back when you have more gold!" |
| 10 s without a click or key | 0, 3, 4, 3 | 0 | "Take your time, the monsters can wait." / "Just looking? That's fine!" / "The Vampire asked for garlic bread. Strange." / "No refunds if you get eaten!" / "Browsing is free. Swords are not." |

**Movement**
- **Talking:** show 30 letters per second in the speech bubble, and change the mouth picture every 0.1 s.
- **Back to the smile:** 2 s after she stops talking, show picture 0 again.
- **Blinking:** pictures 1, 2, 1 for 0.07 s each, then 0. Every 2 to 5 s (random), only while she smiles and is quiet.
- **Breathing:** move her down by 4 px and up again in 3 s, all the time. Never move her above her normal place, or a gap shows at the bottom.
- **New line:** it replaces the old one right away. Don't use the same line twice in a row.
- **Waiting line:** say it once, then only again after the player has clicked or pressed a key.

**Tips**
- One `AnimationTimer` is enough for everything. `SlamEffect.java` and `BlueFireEffect.java` are examples of moving things over time with `dt`.
- Stop the timer when the shop closes, so it doesn't keep running during the battle.
- Keep the speech bubble the same size for every line (about 200x62 px, font size 16), so nothing jumps while she talks.
- Draw the counter over her lower edge, as in the PDF. The bag page has no Mira.
- If you get stuck, a working version is in the Git history: `git show 60411ae:rpg-battle-arena/src/main/java/com/arena/ui/MiraView.java`

## How your part connects to the game
- `MainApp` opens your screens with `new MenuView(shop, hero)` and `new InventoryView(shop, hero)`. Keep these the same, then you and Sak can work in any order.
- Until the new screens are ready, `E` and `I` open the current ones.
- Sak makes the stall on the battlefield (page 10) and the keys that open and close your screens.
- `DashboardView.java` is empty. Lyfang's Profile and Leaderboard replace it, so the team can remove it.

## Test only the shop
`ShopTest.java` opens the shop and the bag without login or a battle. Run it from `rpg-battle-arena/`:

```
mvn compile javafx:run -Dmain.class=com.arena.ShopTest
```

Update it for the new design: window size 800x600 like the game (it is 720x600 now), and the new items with at least one from each class.

## Checklist
- [ ] Every item shows its class on the card, in the details and in the bag.
- [ ] Buying takes the gold once. Without enough gold, nothing is bought and a message shows.
- [ ] Equip, Unequip and Discard change the attack correctly. Equipping twice doesn't add the bonus twice.
- [ ] Search by name or ID works. All filters work together, also when nothing is found.
- [ ] Adding an item with a used ID or name is refused.
- [ ] Try both a `Warrior` and a `Mage`, because their attack numbers differ.
- [ ] Mira greets, talks, blinks and breathes, and reacts to buying, special items and too little gold.
- [ ] Mira's timer stops when the shop closes.
