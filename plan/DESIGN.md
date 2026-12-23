# Solar Panel — Design

**One sentence:** One solar panel block that makes Forge Energy (FE), takes unlimited upgrades, and joins touching panels into a flat group that shares its energy.

Mod id `solar_panels` (kept from the old mod, so old worlds load `solar_panels:solar_panel`), name "Solar Panel", package `com.example.solarpanels`. Single player and servers.

**Versions:** this plan builds **26.3 NeoForge**; later plans port it to **1.21.1 NeoForge** and **1.20.1 Forge** with the same ids, config and numbers. Item upgrades are data component `solar_panels:installed_upgrades` (an NBT tag on 1.20.1).

## The panel (`solar_panel`)

- Flat slab, 16 × 6 × 16 pixels, hardness 2.0, pickaxe, metal sound, can't be pushed by pistons.
- Recipe: `GGG / LRL / III` (glass pane, lapis lazuli, redstone dust, iron ingot) → 1.
- The block entity stores `energy`, `efficiency` (int ≥ 0), `capacity` (int ≥ 0) and `lens` (boolean). Block state `lens` shows a lens overlay on the model.
- **Full-sun output** = `baseGeneration` + efficiency × `efficiencyPerUpgrade` (5 + 5 per upgrade).
- **Storage** = `baseCapacity` + capacity × `capacityPerUpgrade` (10,000 + 10,000 per upgrade).
- **Each tick:** output = floor(full-sun × factor). Factor: 1.0 clear day, `rainMultiplier` (0.5) in rain/thunder, `nightMultiplier` (0.0) at night, the smaller when both. A **Celestial Lens** makes it 1.0 at night and in rain. Always 0 without sky (`canSeeSky(pos.above())`) or skylight. Energy over capacity is lost.
- Maths in `long`, capped at `Integer.MAX_VALUE`.
- **Breaking:** drops the panel with its upgrades kept on the item (restored on placing); stored energy is lost. Creative breaking drops nothing.

## Upgrades (unlimited)

| Item id | Effect | Recipe |
|---|---|---|
| `efficiency_upgrade` | +1 efficiency | `RGR / GOG / RGR` redstone, glowstone dust, gold ingot |
| `capacity_upgrade` | +1 capacity | `ICI / CBC / ICI` iron ingot, copper ingot, redstone block |
| `celestial_lens` | sets lens (once per panel) | `AGA / GDG / AGA` amethyst shard, glass, diamond |
| `group_efficiency_upgrade` | +1 efficiency on every panel in the group | 8 `efficiency_upgrade` around a diamond block |
| `group_capacity_upgrade` | +1 capacity on every panel in the group | 8 `capacity_upgrade` around a diamond block |
| `group_celestial_lens` | lens on every panel in the group | 8 `celestial_lens` around a nether star |

- **Right-click** a panel with an upgrade: applies 1 to that panel and uses 1 item.
- **Sneak + right-click** with a single upgrade: puts 1 into each panel of the group, starting with the clicked panel and then nearest first, until the stack runs out. One item is used per panel upgraded.
- A group item upgrades every panel in the group and uses 1 item.
- Panels at `maxEfficiencyUpgrades`/`maxCapacityUpgrades` (default 0 = no limit), or that already have a lens, are skipped. If nothing changes, no item is used and the action bar says why ("Already has a Celestial Lens", "Upgrade limit reached"). Creative mode uses no items.
- **Sneak + right-click with an empty hand** removes one upgrade (lens, then capacity, then efficiency) into the inventory, or drops it if full. Energy above the new capacity is lost. With nothing installed: "No upgrades installed".
- Sounds: `block.smithing_table.use` on apply, `entity.item.pickup` on removal.
- With `enableCelestialLens` false, lenses can't be applied; tooltip says "Disabled on this server".

## Groups

- Panels that touch on the north, east, south or west side form a group of any shape. Panels above or below each other never connect. The group is found by flood fill, never loads chunks, and is never saved.
- `maxGroupSize` (default 64): placing a panel that would make a group bigger than this is refused, and the item is not used.
- Model borders hide toward neighbors (block states `north/east/south/west`, multipart).
- The energy capability of any panel shows the whole group: stored and capacity are the sums. Panels can't be charged from outside. Energy is kept spread over the group's panels in proportion to each panel's capacity.
- Each panel pushes energy from the group into each touching non-panel block that accepts FE. The limit per panel per tick is max(`baseOutput` 1,000, 2 × that panel's full-sun output).
- **Breaking a panel in a group:** the energy is evened out first. The broken panel's share is lost, and the rest stays with the remaining group(s).

## Placement preview

While holding a panel and looking at a spot where it would join a group, the client draws one outline around the outer edge of the new group (existing panels plus the new spot), 1 pixel above the panel tops: cyan (`previewColor`), or red if it would exceed `maxGroupSize`. The action bar shows "Joins group: 9 → 10 panels". Nothing when the spot touches no panel.

## Tooltips

- Colors: gold title, gray labels, white values, aqua for the lens, dark gray hints. Numbers use thousands separators (`12,500 FE`), with k/M above 100,000.
- **Panel item:** full-sun output, storage, upgrade counts (`Efficiency ×4 · Capacity ×2`), and lens status (`☾ Works at night and in rain`, or `Daytime only · 50% in rain`). Holding Shift adds the base-plus-upgrade breakdown and a sneak-click hint. Without Shift: "Hold [Shift] for details".
- **Upgrade items:** what one does with real config numbers, then "Right-click: this panel · Sneak + right-click: whole group" (group items: "Upgrades every panel in the group").

## Integrations (optional, no hard dependencies)

- **Jade and The One Probe:** a status line (`Generating 25 FE/t`, or the reason it isn't: `Night`, `No sky`, `Raining 50%`, `Full`), group energy with a bar, group size, upgrade counts and lens. Values come from the server.
- **JEI:** a custom "Panel Upgrades" category that shows each of the 6 upgrade items applied to a panel and the effect text, with the panel as the crafting station. Info pages for the panel and the lens.

## Config

- **Server (synced):** `baseGeneration` 5, `efficiencyPerUpgrade` 5, `baseCapacity` 10000, `capacityPerUpgrade` 10000, `baseOutput` 1000, `maxEfficiencyUpgrades` 0, `maxCapacityUpgrades` 0, `rainMultiplier` 0.5, `nightMultiplier` 0.0, `enableCelestialLens` true, `enableGroupUpgrades` true, `maxGroupSize` 64 (1–1024). Setting the multipliers to 1.0 gives every panel full output at night or in rain, without a lens.
- **Client:** `showPlacementPreview` true, `previewColor` `#55FFFF`, `showDetailedTooltips` true.

## Not included

GUI, batteries, cables, panel tiers as separate blocks, and bonuses for group size. Old panels from the previous mod load as panels with no upgrades; their old stored data is not read. The 1.21.1 and 1.20.1 versions come in later plans.

## Decisions I made

All numbers, recipes, config defaults, removal order, push limit, preview colors; energy spread by capacity; license All Rights Reserved.
