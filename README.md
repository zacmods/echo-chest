# Echo Coffer

A rare sculk box from the deep dark that makes an exact copy of an item.

- **Where to find it:** every Warden drops one. Ancient City chests hold one rarely (about 1 chest in 25).
- **How to use it:** place it, open it, put an echo shard in each of the **two shard slots** and any item (or stack) in the item slot, then close it. It glows and hums for 3 seconds, then the item and its exact copy fly out of the top.
- **What it won't copy:** echo shards, the box itself, and anything with items inside it (filled shulker boxes, bundles, chests picked up with their contents). Empty shulker boxes and bundles are fine. Data packs can block more items with the `zacs_echo_coffer:cannot_duplicate` item tag.
- The box keeps working forever. Each copy costs two echo shards.

## Versions

- **Fabric:** Minecraft 26.4, requires Fabric API.
- **Forge:** Minecraft 26.1, 26.2, 26.3 and 26.4 (any hotfix of each), one jar per version. On Forge the
  Ancient City and Warden chances are set in code instead of the `inject` loot tables.

## Building

- Fabric: `./gradlew build` (jar in `build/libs`)
- Forge: `./gradlew -p forge build -Pmc=26.4` (jar in `forge/build/libs`). Use `-Pmc=26.1.2`, `26.2` or `26.3` for the
  others; the Forge build for each Minecraft version is listed in `forge/gradle.properties`.

By ZacMods. MIT License.
