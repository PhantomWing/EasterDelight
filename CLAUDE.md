@~/Documents/Projects/Minecraft/MinecraftDeveloperPortal/.claude/profiles/legacy-forge.md

# Easters Delight - `neoforge/1.20`

**This file describes the `neoforge/1.20` line**: Minecraft 1.20.1, Forge.
Built with ForgeGradle (legacy, maintenance only).

It belongs to whichever folder has this branch checked out - the main `EasterDelight` folder or a worktree
under `EasterDelight/.worktrees/`. A session started in a worktree also loads the main folder's CLAUDE.md,
which describes another line; for this folder, this file is the one that applies. Confirm with
`git branch --show-current`. `MinecraftDeveloperPortal/data/mods.json` lists every line of the mod.

A cute add-on for Farmer's Delight adding egg painting and Easter-themed foods. Mod ID
`eastersdelight`; the repository and folder are `EasterDelight` (singular), which is historical.

Split build: the Fabric lines are `fabric/*` (Loom); the 1.21.1 NeoForge line is `neoforge/1.21`
(ModDevGradle), and `neoforge/1.20` is a Forge line despite its prefix.

## This line

- **Forge line (ForgeGradle) despite the `neoforge/` prefix.**
- Java 17, Mojang mappings with Parchment.
- Datagen: `runData`. Output: `src/generated/resources`, never hand-edited.
- The Dyed Egg item's dyes are tints (`DyedEggTints`), in 13 models rather than one per combination: the blocks atlas splits the egg and each pattern into light and dark greys (`color_palettes/light.png`, `dark.png`), and each is tinted from the middle shades of the dye's palette in `color_palettes`. A color a dye mod adds has no palette and gets tints worked out from the dye; a `<color>.png` there would set them by hand. The crumbs of one being eaten take the tint through `DyedEggCrumbs`, since vanilla draws crumbs without tints. Dyes and patterns are saved by name, in the item's tag, so never rename one.
- Placed eggs share `AbstractEggBlock`: they break underfoot, and a knife cuts one with Farmer's Delight's own cutting recipe, whose results it rolls itself (`getRollableResults`), since `rollResults` takes other arguments on some of its builds. The Boiled Egg keeps its item's name key from before it could be placed.
- No game tests yet. Writing the first one for whatever is ported next is the highest-value test available (`verification.md`).
- Publishes with `publishMods` to Modrinth and CurseForge, tagged Forge and NeoForge (NeoForge's 1.20.1 runs Forge
  jars) and 1.20.1, with the `-PpublishDryRun` flag (`publishing.md`). The upload tasks depend on `reobfJar`, which
  reobfuscates the jar in place. The plugin needs Gradle 8.9. Releases up to 1.2.0 were uploaded by hand.
- GitHub Actions: `build.yml`.
- Hand-authored access transformer: `src/main/resources/META-INF/accesstransformer.cfg`. A first suspect when a port fails to load.
