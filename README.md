# Inventory Expansion

**Scrollable hotbar pages for Minecraft 26.3 — turn your whole backpack into one wheel.**

Made by **SHITP STUDIO** · Official website: **https://network.shit.pub/mod/Inventory-Expansion/**

**Documentation:** [`docs/README.md`](docs/README.md) — installation, first run,
the page model, commands, troubleshooting, building, licence.

---

## 1. What this mod is

Minecraft gives you nine hotbar slots. Everything else sits in the twenty-seven
storage slots behind them. Inventory Expansion lets you decide, from inside the
game, which part of your inventory answers to the number keys, the mouse wheel
and the usual right / left click actions.

You still have nine slots on screen. What changes is **which nine**. Each group
of nine slots is called a **page**. A page can be pinned to any row of your
inventory, and up to four pages — the whole thirty-six slot backpack — can be
placed on the wheel. Scroll the wheel and the hotbar flips to the next page, with
its items, ready to use.

Nothing about the vanilla hotbar is removed. With the default settings the mod is
invisible: one page, nine slots, no scrolling, no extra interface.

---

## 2. Feature list

| Feature | Detail |
| --- | --- |
| Pause-menu settings screen | A new button in the ESC menu opens the Inventory Expansion screen. |
| Pages | 1 to 4. One page equals nine slots. Four pages equal the complete 36-slot backpack. |
| Base row | Choose which inventory row the wheel starts at, so the wheel can cover any part of the backpack. |
| Wheel scrolling | Mouse wheel switches page while no screen is open. Selection inside a page stays where it is. |
| Wrap or clamp | Scrolling past the last page either wraps to the first or stops. |
| HUD page label | A small `2 / 4` label next to the hotbar, with its own X / Y offset. |
| Hotbar lift | Shift the hotbar up or down by pixels, for players who use a custom layout. |
| Commands | `/invexpansion` — status, set values, reset. Useful for servers and for testing. |
| Server authoritative | The server owns the page, the swap and the settings. Clients only ask. |
| Per-player, per-world | Settings are stored on the player, inside the world save. |
| No item loss | A page change only moves items between slots. Counts are never created or destroyed. |

---

## 3. Requirements

| Component | Version |
| --- | --- |
| Minecraft | **26.3** (Java Edition) |
| Java | 25 or newer |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.160.7+26.3 or newer |
| Side | Client and server. Works in single player and on a server. |

The mod is required on the client (it draws the settings screen and reads the
wheel). It is also required on the server, because the slot swapping has to
happen where the inventory is authoritative.

---

## 4. Installation

1. Install Fabric Loader for Minecraft 26.3.
2. Drop `fabric-api-0.160.7+26.3.jar` into `.minecraft/mods`.
3. Drop `inventory-expansion-1.0.0.jar` into `.minecraft/mods`.
4. Launch the game, enter a world, press **ESC**.

The button **Inventory Expansion** sits in the lower-left corner of the pause
menu. Press it to open the settings screen.

For a server, put both jars in the server `mods` folder as well. A client without
the mod will not see the extra pages and will see a normal nine-slot hotbar.

---

## 5. How pages work

### 5.1 Slots

The player inventory is thirty-six slots, laid out as four rows of nine:

```
row 0   slots  0 -  8    the hotbar       (on screen by default)
row 1   slots  9 - 17    backpack, first row
row 2   slots 18 - 26    backpack, second row
row 3   slots 27 - 35    backpack, third row
```

A **page** is one of those rows, nine slots wide. The hotbar on screen always
shows the page that is currently selected.

### 5.2 Windows

Two settings decide which rows are on the wheel:

* **Pages** — how many consecutive rows take part. `1` to `4`.
* **Base row** — the first row that takes part. `0` to `3`.

Examples:

| Pages | Base row | Wheel covers | Slots |
| --- | --- | --- | --- |
| 1 | 0 | row 0 only | 9 (vanilla behaviour) |
| 2 | 0 | rows 0 and 1 | 18 |
| 4 | 0 | rows 0, 1, 2 and 3 | 36 (whole backpack) |
| 2 | 2 | rows 2 and 3 | 18 |

If `Pages + Base row` would run past row 3, the base row is pulled back so the
window always fits inside the inventory.

### 5.3 What a page change does

Pages do not copy items. When you scroll from page A to page B, the mod swaps the
nine slots of the hotbar with the nine slots of page B, on the server, in one
step. The page you left keeps its contents, sitting where it was swapped to. The
swap is a pure exchange, so:

* no item is duplicated,
* no item is destroyed,
* stacks keep their count, durability, name and components,
* the operation is atomic and happens on the game thread.

Because a page change is a real exchange between slots, the rows you are *not*
looking at can end up in a different order after a long session of scrolling.
Your hotbar always returns to its own items when you scroll back to its page, and
the inventory screen always shows the truth: every item is somewhere, exactly
once. If you prefer a fixed layout, keep **Pages** at `1` and nothing is ever
moved.

### 5.4 Why the server does it

If the client swapped slots on its own, the server would reject the change on the
next click and the two sides would disagree about what you are holding. So the
client only sends an intent (`please move one page forward`), the server performs
the swap, and then re-sends the affected slots. This is also why the mod works
on a server and why it cannot be used to cheat: the server checks the page
window before touching anything.

---

## 6. The settings screen

Open with **ESC → Inventory Expansion**.

| Control | Range | Default | Meaning |
| --- | --- | --- | --- |
| Pages `< >` | 1 - 4 | 1 | Rows on the wheel. |
| Base row `< >` | 0 - 3 | 0 | First row on the wheel. |
| Wrap | ON / OFF | ON | Scrolling past the end returns to the start. |
| Page label | ON / OFF | ON | Draw the `n / total` label next to the hotbar. |
| Label X `< >` | -200 - 200 | 0 | Horizontal offset of that label. |
| Label Y `< >` | -200 - 200 | 0 | Vertical offset of that label. |
| Hotbar lift `< >` | -120 - 120 | 0 | Moves the hotbar itself up (negative) or down (positive). |
| Reset | button | — | Back to 1 page, row 0, no offsets. |
| Made with SHITP | button | — | Opens https://www.shit.pub/studio/ in the browser. |

Every change is applied immediately. There is no Apply button: the screen sends
the new settings to the server, the server validates and stores them, and the
server sends the result back. If a value is out of range the server clamps it and
the screen shows the clamped value.

The `< >` arrows step by one for pages and rows, and by four pixels for the three
pixel offsets.

Press **ESC** or **Done** to return to the pause menu.

---

## 7. Controls

| Input | Action |
| --- | --- |
| Mouse wheel (no screen open) | Previous / next page. Does nothing while **Pages** is 1, so vanilla hotbar scrolling is untouched by default. |
| `1` - `9` | Select a slot inside the current page, exactly as vanilla. |
| Left / right click | Use the item in the selected slot of the current page, exactly as vanilla. |
| `ESC` then the mod button | Open the settings screen. |

Scroll direction follows the mouse wheel direction: wheel up goes to the previous
page, wheel down to the next page. With **Wrap** on, the wheel keeps cycling.

---

## 8. Commands

Available to everyone, for their own settings. There is no target argument: the
command always applies to the player who typed it. See
[`docs/commands.md`](docs/commands.md) for the output format and recipes.

```
/invexpansion status
/invexpansion pages <1-4>
/invexpansion base <0-3>
/invexpansion wrap <true|false>
/invexpansion label <true|false>
/invexpansion labeloffset <x> <y>
/invexpansion lift <pixels>
/invexpansion reset
/invexpansion row <0-3>          jump straight to a row
```

`status` prints the current page, the window and the number of slots on the wheel.

---

## 9. Files and storage

| Path | Purpose |
| --- | --- |
| `mods/inventory-expansion-1.0.0.jar` | The mod. |
| World save, player data | Pages, base row, wrap, current row and the slot permutation are stored on the player through a Fabric data attachment, so they travel with the world and survive a restart. |

Nothing is written outside the world save. Deleting the world deletes the
settings with it. There is no config file: the server is the only copy, and every
client reads it back on join.

---

## 10. Compatibility

* **Vanilla clients** can join a server that has this mod. They get a normal
  hotbar; the server does not push pages to clients that did not announce the
  channel.
* **Other hotbar mods.** Anything that rewrites the hotbar renderer will fight
  with the page label and the hotbar lift. Modes that only add slots (for example
  inventory-expansion style mods) are not additive with this one by design.
* **Shaders / GUI packs.** The label uses the vanilla font and the vanilla GUI
  layer, so it follows GUI scale and any font resource pack.
* **Offhand and armour slots** are never touched. The mod works on slots 0 to 35
  only.
* **Creative mode** works, including the survival-inventory tab.

---

## 11. Building from source

The repository is plain Java plus one shell script. There is no Gradle wrapper
and no build tool to install: `javac` and `jar` from a JDK 25 are all that is
needed, because Minecraft 26.3 is shipped unobfuscated, so no remapping step
exists and no refmap is generated.

### 11.1 Build

```bash
./build.sh
```

`build.sh` finds a JDK 25, asks `tools/classpath.py` for the compile classpath,
compiles `src/main/java` with `javac --release 25`, copies the resources and
writes `build/libs/inventory-expansion-1.0.0.jar`. The classpath is Minecraft
26.3, Fabric Loader, Fabric API (unpacked from the fat jar into
`build/classpath/api`) and the Mojang libraries, all read from the Gradle caches.

Overrides, all optional:

| Variable | Default |
| --- | --- |
| `JDK25_HOME`, `JAVA_HOME` | first JDK 25 the script finds |
| `MC_VERSION` | `26.3` |
| `MC_JAR` | the deobfuscated 26.3 jar in the Loom cache |
| `FABRIC_API_JAR` | newest `fabric-api` in the Gradle module cache |
| `LOADER_JAR`, `MIXIN_JAR`, `INTERMEDIARY_JAR` | newest matching jar in the module cache |
| `MC_HOME` | `~/.gradle/caches/fabric-loom` |
| `MODULE_CACHE` | `~/.gradle/caches/modules-2/files-2.1` |

The caches fill themselves the first time a 26.3 Fabric Loom project runs. If
they are empty, one `gradle runClient` in any 26.3 Fabric project is enough; this
mod then builds without Gradle.

### 11.2 Layout

```
build.sh                           the build
tools/classpath.py                 resolves the compile classpath
LICENSE.md                         SHITP STUDIO Licence 1.0, restated
docs/                              installation, first run, page model, commands,
                                   troubleshooting, building, licence
src/main/java/pub/shit/studio/inventoryexpansion/
  InventoryExpansion.java          entry point, registries, commands
  ExpansionSettings.java           the per-player data and its codec
  ExpansionService.java            page math, slot swap, validation
  ExpansionPayloads.java           the three network payloads
  ExpansionCommand.java            /invexpansion
  client/
    InventoryExpansionClient.java  client entry point, receivers
    ClientView.java                last known settings, used by HUD and screen
    ExpansionScreen.java           the ESC menu page
    PauseScreenMixin.java          adds the button to the pause menu
    MouseHandlerMixin.java         turns the wheel into a page change
    HudMixin.java                  page label and hotbar lift
src/main/resources/
  fabric.mod.json
  inventory_expansion.mixins.json
  assets/inventory_expansion/icon.png
  assets/inventory_expansion/lang/en_us.json
```

---

## 12. Licence and credits

This mod is released under the **SHITP STUDIO Licence 1.0**.
Text of record: **https://www.shit.pub/studio/license/1.0/**

Author attribution, as required by that licence:

```
SHITP STUDIO <creaddinscart>
```

The mod is made by **SHITP STUDIO**. Official website: **https://network.shit.pub/mod/Inventory-Expansion/**
Every published version carries the line **Made with SHITP** and a clickable link
to **https://www.shit.pub/studio/** — in this README, in the settings screen and
in the mod description.

The four conditions of the licence are met in the following places:

| Condition | Where |
| --- | --- |
| 1. Author attribution | `fabric.mod.json` (`authors` in the order `SHITP STUDIO`, `creaddinscart`, plus `contact`), this README, `LICENSE.md`. |
| 2. Made-with line | Settings screen footer button, this README, the mod description. |
| 3. Official link | Settings screen footer button (opens https://www.shit.pub/studio/ in the browser), this README, `LICENSE.md`. |
| 4. Code reuse credit | `fabric.mod.json` (`authors`, `license`, `contact`), the credits in this README and in `LICENSE.md`. |

`LICENSE.md` restates the licence and records where each condition is met. The
text of record is the page at https://www.shit.pub/studio/license/1.0/.

---

## 13. Mod description (for the listing page)

> **Inventory Expansion** — nine slots is a suggestion.
>
> Made by SHITP STUDIO. Official website: https://network.shit.pub/mod/Inventory-Expansion/
>
> Press ESC, open the new Inventory Expansion page, and decide how much of your
> backpack answers to the wheel: one page of nine slots, two, three, or all four
> rows of the inventory. Scroll and the hotbar flips to the next page with its
> items ready in hand. Default is vanilla, one page, no surprises.
>
> Made with SHITP. Licence: SHITP STUDIO Licence 1.0 —
> https://www.shit.pub/studio/license/1.0/
>
> Minecraft 26.3 · Fabric · client and server
