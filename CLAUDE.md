@~/Documents/Projects/Minecraft/MinecraftDeveloperPortal/.claude/profiles/fabric-loom.md

# Easters Delight - `fabric/1.21.7`

**This file describes the `fabric/1.21.7` line**: Minecraft 1.21.7, on the 1.21.8 rung (the jar covers 1.21.7 and 1.21.8), Fabric.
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

- Compiles against 1.21.7, which the 1.21.8 rung also covers, so `fabric/1.21.8` is the same rung. Which of the two stays a line is undecided.
- Java 21, Mojang mappings with Parchment.
- Datagen: `runDatagen`. Output: `src/main/generated/resources`, never hand-edited. Pinned to this mod with `modId = mod_id`.
- The Dyed Egg item's dyes are tints (`DyedEggTints`), in 13 models rather than one per combination: the blocks atlas splits the egg and each pattern into light and dark greys (`light.png` and `dark.png` in `color_palettes`), and the item definition gives each layer the tint source `eastersdelight:dyed_egg`, which takes its color from the middle shades of the dye's palette there. A color a dye mod adds has no palette and gets tints worked out from the dye; a `<color>.png` there would set them by hand. The crumbs of one being eaten take the tint through `DyedEggCrumbs`, since vanilla draws crumbs without tints. Dyes and patterns are saved by name, in the item's components, so never rename one.
- Placed eggs share `AbstractEggBlock`: they break underfoot, and a knife cuts one with Farmer's Delight's own cutting recipe, whose results it rolls itself (`getRollableResults`), since `rollResults` takes other arguments on some of its builds. The Boiled Eggs keep their item's name key from before they could be placed.
- Baked Cod Stew with a boiled egg is a recipe of the mod's own beside Farmer's Delight's, never an override: here Farmer's Delight's data loads after this mod's, and after a built-in data pack's too in a new world.
- No game tests yet, six scenarios (`scenarios`). Writing the first one for whatever is ported next is the highest-value test available (`verification.md`).
- Publishes the `remapJar` with `publishMods` to Modrinth and CurseForge, tagged Fabric and 1.21.7 alone (`fabric/1.21.8` takes 1.21.8), with the `-PpublishDryRun` flag (`publishing.md`). Releases up to 1.1.0 were uploaded by hand.
- GitHub Actions: `build.yml`.
