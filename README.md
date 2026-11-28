# Villager Brain Config

Villager Brain Config is a lightweight Minecraft mod that gives server owners, modpack creators, and technical players full control over villager movement penalties (maluses). Fully configure how villagers perceive different terrain types, influence pathfinding, and make villages feel smarter (or dumber) with a config file.

---

## Features

- **Custom block malus values**: Assign movement penalties to any block (e.g., water = 10.0, path = 0.0, soul sand = 4.0)
- **Profession configs**: Create different malus behaviors for different villager professions
- **Cross-mod compatibility**: The mod should work with any modded or vanilla villager professions
- **Simple JSON config system**: Easy to edit, back up, and distribute with modpacks, plus an in-game YACL screen on the client
- **In-game config screen**: Opened from the NeoForge mod list through `IConfigScreenFactory`, requires YACL 3.8.1+ on the client
- **Server-side gameplay**: YACL is only needed on the client for the config screen

## Planned Features

- **Block malus radius**: Assign a malus and a radius to a block, profession specific (eg. Nitwits avoid walking within 4 blocks of a bookshelf or a job site)

---

## Compatibility

- Minecraft 1.21.1 on NeoForge
- Gameplay is server-side and works with modded villager professions and any modded blocks or tags
- The in-game config screen is client-side and requires YetAnotherConfigLib 3.8.1+; a dedicated server does not need YACL
- Editing the JSON or saving the screen requires a full game or server restart

---

## Wiki

Accesss the wiki [here](https://github.com/joshie-app/villager-brain-config/wiki)

---

## Secondary Modification Disclaimer

Code operation mainly conducted by Deepdeep. Please avoid this repo if you have concerns about AI-generated contents.