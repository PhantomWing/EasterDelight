@~/Documents/Projects/Minecraft/MinecraftDeveloperPortal/.claude/profiles/neoforge-moddev.md

# Easters Delight - `neoforge/1.21`

**This file describes the `neoforge/1.21` line**: Minecraft 1.21.1 (the jar covers 1.21 and 1.21.1), NeoForge. A **baseline** line: new features start here.
Built with NeoForge ModDevGradle.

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
- Datagen: `runData`. Output: `src/generated/resources`, never hand-edited.
- Game tests in `src/test`, run with `runGameTestServer`, laid out as Chopper's Delight's are: a body, an entry in `GameTests`, and whatever differs between versions in `TestCompat`.
- The placed Dyed Egg's colors are block tints, so its blockstate leaves `base_color` and `pattern_color` out: listing them made the game load for minutes with Dye Depot (#8).
- Placed eggs share `AbstractEggBlock`, the same file on both 1.21.1 lines but for one `.get()`: they break underfoot, and a knife cuts one with Farmer's Delight's own cutting recipe. The Boiled Egg is an `ItemNameBlockItem`, so it keeps its item's name key.
- The Dyed Egg item's dyes are tints too (`DyedEggTints`), in 13 models rather than one per combination: the blocks atlas splits the egg and each pattern into light and dark greys (`color_palettes/light.png`, `dark.png`), and each is tinted from the middle shades of the dye's palette in `color_palettes`. A color a dye mod adds has no palette and gets tints worked out from the dye; a `<color>.png` there would set them by hand. The crumbs of one being eaten take the tint through `DyedEggCrumbs`, since vanilla draws crumbs without tints. Dyes and patterns are saved by name, so never rename one.
- Publishes the `jar` with `publishMods` to Modrinth and CurseForge, tagged NeoForge and 1.21.1 alone (NeoForge 21.1 has no 1.21 build), with the `-PpublishDryRun` flag (`publishing.md`). Releases up to 1.2.1 were uploaded by hand, tagged 1.21 and 1.21.1. The configuration cache is off for it.
- GitHub Actions: `build.yml`.
- Hand-authored access transformer: `src/main/resources/META-INF/accesstransformer.cfg`. A first suspect when a port fails to load.
