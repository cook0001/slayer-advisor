# Slayer Advisor

Live Slayer task assistant for Old School RuneScape covering all 10 Slayer Masters (Turael/Aya, Spria, Mazchna, Vannaka, Chaeldar, Konar quo Maten, Nieve/Steve, Duradel/Kuradel, Krystilia, and Mortimer) from beginner tasks to endgame bosses.

## Features

- Live Task & Konar Area Detection: Reads your active Slayer task, remaining kills, Konar location restriction, active Slayer Master, Slayer points, and auto-finish unlocks directly from game state (works even if RuneLite's built-in Slayer plugin is disabled). Browse and search any of the 141 tasks and boss tasks even while off-task.
- Required Gear & Immunity Checks: Checks 27 Slayer-specific gear and immunity rules (Slayer Helmet/Facemask/Nose Peg/Earmuffs/Spiny/Goggles, Rock Hammer, Mirror/V's Shield, Leaf-Bladed/Broad, Boots of Stone/Brimstone/Granite, Dragonfire, Wyvern Shield, Antipoison/Antivenom, Blisterwood/Ivandis Flail/Sunspear, Witchwood Icon, Light Source, Lit Bug Lantern, Fungicide Spray, Bag of Salt, Ice Cooler, Insulated Boots, Slayer Gloves, Fishing Explosive, Slayer Bell, Waterskin/Desert Amulet 4/Circlet, and Looting Bag). Automatically enforces Boots of Stone on any Konar task in Karuulm Slayer Dungeon and exempts it when the Kourend & Kebos Elite Diary is completed.
- Remembered Per-Task Loadouts: Click Save Current once to snapshot your worn gear, inventory, carried Rune Pouch runes, and active spellbook for that Slayer task. Next time you receive that task, your saved loadout auto-loads, flags spellbook mismatches, and highlights missing items in your open bank.
- Open-Bank Highlights: Highlights both missing required task gear (`REQ`) and missing saved loadout items (`-N`) inside the open bank window. Clicking any requirement or saved item card copies its search term to your clipboard.
- Locations & Shortest Path Routing: Shows multi-location recommendations with Konar area auto-matching, Multi/Cannon/Catacombs/Wilderness/Boss tags, teleport hints, OSRS Wiki links, and one-click Route Here integration with the Shortest Path plugin, World Map pins, and in-scene hint arrows, plus one-click routing to Slayer Masters.
- All-Master Weights & Block/Skip Calculator: Inspect exact task weights and assignment percentages for all 10 Slayer Masters. Toggle up to 7 blocks and any number of skips to calculate live expected points per task, average skip cost (30 pts), and net point sustainability.
- Compact On-Task HUD: Displays your active task, Konar area, remaining kills, live kills/hr, ETA, Slayer XP/hr, superior spawns, and missing mandatory gear warnings (configurable to show on active task only, always, or hidden).

## Configuration

- Bank Highlights: Independently toggle and color-customize bank highlights for required task gear and saved per-task loadouts.
- On-Task HUD: Choose HUD visibility (`On active task`, `Always`, or `Hidden`) and toggle pace/rate metrics and missing-gear alerts.
- Routing & Defaults: Configure Shortest Path integration, World Map pins, in-scene hint arrows, and your default Slayer Master when off-task.

## Compliance

Slayer Advisor is strictly informational and UI-only. It never automates gameplay input, alters game state, modifies menu actions, or sends external network requests.

## Support

Optional support is welcome via [GitHub Sponsors](https://github.com/sponsors/cook0001) or [Ko-fi](https://ko-fi.com/patchcraft).

## License

BSD 2-Clause License. Copyright (c) 2026, Daniel Cook.
