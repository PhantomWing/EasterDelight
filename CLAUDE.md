@~/Documents/Projects/Minecraft/MinecraftDeveloperPortal/.claude/profiles/fabric-loom.md

# Easters Delight - `fabric/26.1`

**This file describes the `fabric/26.1` line**: Minecraft 26.1.2 (the jar covers 26.1, 26.1.1 and 26.1.2), Fabric.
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

- Java 25, no mappings and no Parchment (Mojang names are the runtime names).
- Datagen: `runDatagen`. Output: `src/main/generated/resources`, never hand-edited. Pinned to this mod with `modId = mod_id`.
- The Dyed Egg item's dyes are tints (`DyedEggTints`), in 13 models rather than one per combination: the blocks atlas splits the egg and each pattern into light and dark greys (`light.png` and `dark.png` in `color_palettes`), and the item definition gives each layer the tint source `eastersdelight:dyed_egg`, which takes its color from the middle shades of the dye's palette there. A color a dye mod adds has no palette and gets tints worked out from the dye; a `<color>.png` there would set them by hand. The crumbs of one being eaten take the tint through `DyedEggCrumbs`, since vanilla draws crumbs without tints. Dyes and patterns are saved by name, in the item's components, so never rename one.
- No game tests yet, three scenarios (`scenarios`). Writing the first one for whatever is ported next is the highest-value test available (`verification.md`).
- Published with `publishMods` from `build.gradle`, with the `-PpublishDryRun` flag. Uploads are tagged from `supported_minecraft_versions`.
- GitHub Actions: `build.yml`.
