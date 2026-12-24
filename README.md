# GUIToolkit

A menu framework for Spigot 1.8.8 servers and 1.8.9 clients. You describe what a menu shows; the toolkit opens the window, redraws only the slots that changed, keeps items safe and cleans up when the player leaves.

```java
public final class ShopPlugin extends JavaPlugin {

    private Menus menus;

    @Override
    public void onEnable() {
        menus = GuiToolkit.install(this);
    }

    @Override
    public void onDisable() {
        menus.shutdown();
    }

    void openShop(Player player) {
        menus.open(player, Menu.chest(3, "&6Shop", view -> {
            view.border(Item.of(Material.STAINED_GLASS_PANE, 15, " "));
            view.button(4, 1, Item.of(Material.DIAMOND, "&bBuy a diamond", "&7Costs 10 coins"), buyer -> buy(buyer));
        }));
    }
}
```

## Modules

| Artifact | Contents | Depends on |
|---|---|---|
| `guitoolkit` | `GuiToolkit.install`, the only class most plugins need besides the core | `bukkit`, `v1_8_R3` |
| `guitoolkit-core` | Menus, widgets, states, items, storages and texts, without any server code | Bukkit API, Kyori Adventure |
| `guitoolkit-bukkit` | Events, scheduler, plain windows, chat prompts and saved storages | `core` |
| `guitoolkit-v1_8_R3` | Anvil, beacon, merchant and enchanting windows, titles, tags, skins, sign and book prompts | `bukkit` |
| `guitoolkit-config` | Optional: menus, items and translations from files | `core` |
| `guitoolkit-annotations` | Optional: menu classes whose methods handle events through `@Handles` | `core` |

`guitoolkit-v1_8_R3-stubs` only exists to compile against the server ([why](docs/decisions/0001-stubs-instead-of-the-server-jar.md)). `demo` and `showcase` are example plugins. A test in `toolkit` fails the build when a module uses a package it may not.

Run `mvn install`, add the dependency and shade it into your plugin under your own package:

```xml
<dependency>
    <groupId>com.github.orisis</groupId>
    <artifactId>guitoolkit</artifactId>
    <version>3.0.0</version>
</dependency>
```

`demo/pom.xml` shows the shading.

## States

An item that reads a state is redrawn when the state changes, for everyone who sees it. A state that lives outside the menu is therefore all a shared menu needs.

```java
private final MutableState<Integer> votes = State.of(0);

Menu poll = Menu.chest(1, "&6Poll", view -> {
    view.item(0, 0, () -> Item.of(Material.PAPER, "&fVotes: " + votes.get()));
    view.button(8, 0, Item.of(Material.EMERALD, "&aVote"), player -> votes.update(count -> count + 1));
});
```

`view.load(placeholder, source)` runs a slow lookup off the main thread and gives a state to draw from. States may be set, and `menus.open`, `close`, `prompt`, `showBook` and `view.refresh()` called, from any thread; everything else belongs on the main thread.

An item that depends on something other than a state is redrawn by `view.refresh()`, `view.refreshEvery(ticks)`, `button.refreshEvery(ticks)` or, after a click, `button.refreshMenuOnClick()`. If building the item is expensive, `button.renderKey(...)` skips it while the key stays the same.

## Menus as classes

A lambda suits most menus. A larger one can be a class with a method for each step, and `SharedMenu` also knows who is looking at it:

```java
final class Auction extends SharedMenu {

    private final MutableState<Integer> bid = State.of(10);

    Auction() {
        super(layout -> Menu.chest(3, "&6Auction", layout));
    }

    @Override
    protected void render(MenuView view) {
        view.button(4, 1, () -> Item.of(Material.GOLD_INGOT, "&6" + bid.get()), player -> bid.update(coins -> coins + 1));
    }

    void finish() {
        forEveryone(MenuView::close);
    }
}
```

Open it with `menus.open(player, auction.menu())`. Everyone has their own view, so closing or renaming one never touches the others. The other steps are `mayOpen`, `update`, `clicked`, `closed`, `started` and `ended`. `AnnotatedMenu`, in its own module, calls methods marked with `@Handles(MenuEvent.CLICK)` instead.

## Layouts and lists

```java
Menu.chest(3, "&6Warps", view -> {
    view.layout(
            "#########",
            "#.......#",
            "###<#>###");
    view.bind('#', Item.of(Material.STAINED_GLASS_PANE, 15, " "));
    Pages<Warp> pages = view.pages('.', warps, warp -> Item.of(warp.icon(), "&b" + warp.name()), this::teleport);
    pages.previous(3, 2, Item.of(Material.ARROW, "&aPrevious"));
    pages.next(5, 2, Item.of(Material.ARROW, "&aNext"));
});
```

`pages.toolbar(row)` adds the usual previous button, page number and next button; pass a `Toolbar` to use your own items in every menu.

Coordinates are a column and a row, both starting at 0. A menu is a `Pane`, and panes nest, overlap, rotate and hide. The core also has `Scroll`, `Tabs`, `Flow`, `Toggle`, `Cycle`, `Counter`, `Slider`, `ProgressBar`, `Label` and `TextInput`. Write your own by extending `Element` for one slot or implementing `Component` for several.

## Items players may move

Every click in a menu is cancelled, so nothing can be taken unless you place a storage:

```java
Storage chest = Storage.of(27).accept((slot, stack) -> stack.getType() != Material.BEDROCK);
menus.open(player, Menu.chest(3, "&6Chest", view -> view.storage(0, 0, 9, 3, chest)));
```

Several players may open the same storage. `Storage.over(inventory)` shows a real inventory and closes the menu when its block or entity is gone. `StorageFolder` keeps storages on disk.

`storage.guard` refuses a change, `storage.adjust` stores another stack instead, and `storage.onChange` hears about it afterwards; `storage.silently` skips all three. `view.storage(WindowSlot.ANVIL_LEFT, storage)` opens a single slot of a special window, and the slots without a storage stay closed to every kind of click, including shift clicks.

A cancelled click is not free: after a left click, shift click or number key on an item, the server sends that player the whole window again. A `view.cooldown(ticks)` or a denied click type keeps your own code from running, but does not save that answer.

## Moving between menus

`view.open(menu)` remembers where the player came from, `view.back()` returns there with its states intact, and `view.replaceWith(menu)` does not remember. Closing with escape leaves all menus unless you call `view.backOnEscape()`. `view.rows(count)` changes the height of the open menu without running its open and close actions.

A menu with the same shape as the one before it takes over the open window, so no `InventoryCloseEvent` or `InventoryOpenEvent` is fired. Moving and closing wait until the current click is over, and clicks the player made before seeing the result are ignored.

## Questions

```java
view.prompt(Prompt.anvil("New name").require(text -> text.length() <= 16, "At most 16 characters."),
        (player, name) -> rename(player, name));
```

`Prompt.anvil`, `chat`, `sign` and `book` all return to the menu afterwards. A 1.8 server cannot open an editable book, so with `book` the player has to right-click it. `menus.showBook(player, pages)` opens one to read.

An answer can also decide what happens next:

```java
view.prompt(Prompt.anvil("Amount"), answer -> isNumber(answer)
        ? Arrays.asList(Reply.run(() -> pay(answer)), Reply.close())
        : Arrays.asList(Reply.askAgain("1")));
```

A teleport, another window, death, a timeout, quitting and `menus.shutdown()` all end a prompt without an answer. However a prompt or menu ends, the item on the cursor goes back into the player's inventory; what does not fit is dropped at their feet. Players who die drop it with everything else.

## Menus from files

```java
ConfiguredMenus configured = ConfiguredMenus.load(menus, getDataFolder().toPath(), new Extensions());
getCommand("shop").setExecutor(new MenuCommand(configured, "shop"));
```

This reads `menus/*.yml`, and shared layouts from `patterns/*.yml`:

```yaml
title: "&6Shop of {player}"
type: chest              # or hopper, dispenser, dropper
layout:
  - "#########"
  - "#   d   #"
items:
  "#": { material: "STAINED_GLASS_PANE:15", name: " " }
  d:
    - material: DIAMOND  # the first item whose "show" passes is drawn
      name: "&bDiamond"
      show: "permission: shop.vip"
      click:
        left:
          requires: "permission: shop.buy"
          do:
            - "console: give {player} diamond"
            - { type: message, value: "&aEnjoy!", delay: 20 }
          denied: "message: &cYou cannot buy this."
    - material: BARRIER
      name: "&cOnly for VIPs"
```

| Kind | Built in |
|---|---|
| Actions | `message`, `command`, `console`, `sound` (`volume`, `pitch`), `book` (`pages`), `open` (`arguments`), `back`, `close`, `refresh`, `stop`; each also takes `delay` (ticks), `chance` (percent) and `otherwise` (actions for when the chance fails) |
| Requirements | `permission`, `equals` (`left`, `right`), `at-least` (`value`, `amount`), groups with `minimum` and `of`; each also takes `not` |
| Placeholders | `{player}`, `{text: key}`, `{argument: name}` |
| Arguments | `text`, `number` (`minimum`, `maximum`), `player`, `choice` (`choices`) |
| Content | `method` |

A menu also takes `pattern`, the name of a file in `patterns`, instead of `layout`; `arguments`, each with a `name` and a `type`; `requires`; `click-cooldown` in ticks; and `open` and `close`, the actions to run when it opens and closes. Under `click`, use `any` or a Bukkit click type such as `shift-left`.

An item also takes `amount`, `lore`, `flags`, `glow`, `unbreakable`, `nbt` and these keys:

| Key | Written as |
|---|---|
| `skull` | On `SKULL_ITEM:3`: a player's name, or id with its dashes, or the address, hash or base64 of a texture |
| `enchantments`, `stored-enchantments` | Bukkit's names with levels: `{ DAMAGE_ALL: 5 }` |
| `leather-color` | `"#ff8800"` |
| `banner` | `{ base: RED, patterns: [CROSS WHITE, BORDER BLACK] }` |
| `book` | `title`, `author` and `pages` |
| `firework-charge` | `type`, `colors` such as `["#ff8800"]`, and if you like `fade-colors`, `flicker` and `trail` |
| `firework` | `power` and `effects`, each written like a `firework-charge` |
| `potion-effects` | A type, seconds and a level: `[SPEED 30 2]` |

Items with placeholders are redrawn every 20 ticks and the whole menu every 100, which also checks `show` again. Set `refresh` on the item or the menu to change that; 0 turns it off.

Add your own kinds through `Extensions`, for example `extensions.actions().register("pay", settings -> ...)`. `items()` adds kinds of items, written as `item: "head: 123"` instead of `material`. `contents()` adds parts that code fills in, such as a list with pages:

```java
extensions.contents().register("warps", settings -> (context, view, key) ->
        view.pages(key, warps, this::icon, this::teleport).toolbar(5));
```

```yml
".": { content: warps }
```

With `extensions.owner(this)` a file can name members of your class instead: `field: shop` at the top of a menu keeps it in the field `shop`, and `content: "method: fillWarps"` calls a method with the same three parameters. Keys, types and values are checked while loading: a mistake is reported with its file and path, and `reload()` then keeps the menus that were loaded before. The name in `{argument: name}`, the key in `{text: key}`, the numbers of `at-least`, the arguments given to `open` and raw `nbt` are not checked at that point.

## Tests

The Spigot API is the only dependency outside Maven Central. Maven takes it from Spigot's repository, or from your own local repository once BuildTools has built 1.8.8.

`mvn verify` runs all tests. With a Spigot 1.8.8 server jar at `run/spigot.jar`, it also compares the stubs with that jar and plays through menus, storages, windows and prompts on the server's own classes, without starting a server. Without the jar those tests are skipped. [docs/performance.md](docs/performance.md) compares the cost of menus with chests written by hand.

`guitoolkit-core` publishes its test kit as a `test-jar`. `TestMenus` opens your menus without a server:

```java
TestMenus toolkit = new TestMenus();
TestPlayer player = toolkit.player("Alex");
toolkit.open(player, shop);
toolkit.click(player, 13);
assertEquals("§bBuy a diamond", player.window().name(13));
```

## License

GUIToolkit is free for noncommercial use under the [PolyForm Noncommercial License 1.0.0](LICENSE.md): you may use, change and share it for any noncommercial purpose. Commercial use is not allowed. If you pass it on, alone or inside a plugin, include the license or its URL and the `Required Notice` line at the end of [LICENSE.md](LICENSE.md).
