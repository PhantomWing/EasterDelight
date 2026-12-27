@~/Documents/Projects/Minecraft/MinecraftDeveloperPortal/.claude/profiles/fabric-loom.md

# Easters Delight - `fabric/1.21`

**This file describes the `fabric/1.21` line**: Minecraft 1.21.1 (the jar covers 1.21 and 1.21.1), Fabric. A **baseline** line: new features start here.
Built with Fabric Loom.

It belongs to whichever folder has this branch checked out - the main `EasterDelight` folder or a worktree
under `EasterDelight/.worktrees/`. A session started in a worktree also loads the main folder's CLAUDE.md,
which describes another line; for this folder, this file is the one that applies. Confirm with
`git branch --show-current`. `MinecraftDeveloperPortal/data/mods.json` lists every line of the mod.

A cute add-on for Farmer's Delight adding egg painting and Easter-themed foods. Mod ID
`eastersdelight`; the repository and folder are `EasterDelight` (singular), which is historical.

Split build: the Fabric lines are `fabric/*` (Loom); the 1.21.1 NeoForge line is `neoforge/1.21`
(ModDevGradle), and `neoforge/1.20` is a Forge line despite its prefix.

## This line

- Java 21, Mojang mappings with Parchment.
- Datagen: `runDatagen`. Output: `src/main/generated/resources`, never hand-edited. Pinned to this mod with `modId = mod_id`.
- Placed eggs share `AbstractEggBlock`, the same file on both 1.21.1 lines but for one `.get()`: they break underfoot, and a knife cuts one with Farmer's Delight's own cutting recipe. The Boiled Egg is an `ItemNameBlockItem`, so it keeps its item's name key.
- The Dyed Egg item's dyes are tints too (`DyedEggTints`), in 13 models rather than one per combination: the blocks atlas splits the egg and each pattern into light and dark greys (`color_palettes/light.png`, `dark.png`), and each is tinted from the middle shades of the dye's palette in `color_palettes`. A color a dye mod adds has no palette and gets tints worked out from the dye; a `<color>.png` there would set them by hand. The crumbs of one being eaten take the tint through `DyedEggCrumbs`, since vanilla draws crumbs without tints. Dyes and patterns are saved by name, so never rename one.
- Baked Cod Stew and Noodle Soup with a boiled egg are recipes of the mod's own beside Farmer's Delight's, never overrides: here Farmer's Delight's data loads after this mod's, and after a built-in data pack's too in a new world. Noodle Soup needs its own for Farmer's Delight builds that take raw eggs alone.
- No game tests yet, four scenarios (`scenarios`). Writing the first one for whatever is ported next is the highest-value test available (`verification.md`).
- Publishes the `remapJar` with `publishMods` to Modrinth and CurseForge, tagged Fabric and 1.21, 1.21.1, with the `-PpublishDryRun` flag (`publishing.md`). Releases up to 1.2.0 were uploaded by hand.
- GitHub Actions: `build.yml`.
