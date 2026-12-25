# Echo Coffer

A rare sculk box from the deep dark that makes an exact copy of an item.

- **Where to find it:** every Warden drops one. Ancient City chests hold one rarely (about 1 chest in 25).
- **How to use it:** place it, open it, put an echo shard in each of the **two shard slots** and any item (or stack) in the item slot, then close it. It glows and hums for 3 seconds, then the item and its exact copy fly out of the top.
- **What it won't copy:** echo shards, the box itself, and anything with items inside it (filled shulker boxes, bundles, chests picked up with their contents). Empty shulker boxes and bundles are fine. Data packs can block more items with the `zacs_echo_coffer:cannot_duplicate` item tag.
- The box keeps working forever. Each copy costs two echo shards.

## Versions

Each jar is built from its own branch, and covers the Minecraft versions in its row. Every branch's CI
builds the jar and starts a real server and client on each version it claims.

| Minecraft | Fabric (needs Fabric API) | Forge | NeoForge |
|---|---|---|---|
| 1.20–1.20.1 | `mc-1.20.1` | `forge-1.20.1` (1.20.1 only) | — |
| 1.20.2 | `mc-1.20.2` | `forge-1.20.2` | `neoforge-1.20.2` |
| 1.20.3–1.20.4 | `mc-1.20.4` | `forge-1.20.4` | `neoforge-1.20.4` (1.20.4 only) |
| 1.20.5–1.20.6 | `mc-1.20.6` | `forge-1.20.6` (1.20.6 only) | `neoforge-1.20.6` (1.20.6 only) |
| 1.21–1.21.1 | `mc-1.21.1` (1.21.1 only) | `forge-1.21.1` (1.21.1 only) | `neoforge-1.21.1` |
| 1.21.2–1.21.3 | `mc-1.21.3` | `forge-1.21.3` (1.21.3 only) | `neoforge-1.21.3` (1.21.3 only) |
| 1.21.4 | `mc-1.21.4` | `forge-1.21.4` | `neoforge-1.21.4` |
| 1.21.5 | `mc-1.21.5` | `forge-1.21.5` | `neoforge-1.21.5` |
| 1.21.6–1.21.8 | `mc-1.21.8` | `forge-1.21.8` | `neoforge-1.21.8` (1.21.8 only) |
| 1.21.9–1.21.10 | `mc-1.21.10` | `forge-1.21.10` | `neoforge-1.21.10` (1.21.10 only) |
| 1.21.11 | `mc-1.21.11` | `forge-1.21.11` | `neoforge-1.21.11` |
| 26.1.x | `mc-26.1` (26.1.2) | this branch, `forge/` | `neoforge-26.1` (26.1.2) |
| 26.2 | `mc-26.2` | this branch, `forge/` | `neoforge-26.2` |
| 26.3 | `mc-26.3` | this branch, `forge/` | `neoforge-26.3` |
| 26.4 | this branch | this branch, `forge/` | `neoforge-26.4` |

Where a row says "only", the loader has no stable build for the other versions in the row, or lacks
something the mod needs there (Forge for 1.20 can't add loot pools; Fabric API for 1.21 and Forge for
1.21 can't look inside other mods' containers). The 1.21.1 Fabric jar needs Fabric API 0.106.0 or newer.

On Forge for 26.x the Ancient City and Warden chances are set in code instead of the `inject` loot tables;
everywhere else they're in those loot tables, so a data pack can change them.

The finished jar for each branch is attached to its latest "build" workflow run under "Artifacts".

## Building

- Any other branch: `./gradlew build` (jar in `build/libs`).
- Fabric 26.4 (this branch): `./gradlew build` (jar in `build/libs`).
- Forge 26.x (this branch): `./gradlew -p forge build -Pmc=26.4` (jar in `forge/build/libs`). Use `-Pmc=26.1.2`, `26.2` or `26.3` for the
  others; the Forge build for each Minecraft version is listed in `forge/gradle.properties`.

By ZacMods. MIT License.
