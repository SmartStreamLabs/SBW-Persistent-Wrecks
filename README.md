# Superb Warfare: Persistent Wrecks

Addon mod ID: `sbwpersistentwrecks`

Multi-loader template sharing `common/` game logic across:

| Module | Loader | Minecraft | SBW target |
| --- | --- | --- | --- |
| `forge-1.20.1-sbw-0.8.8` | Forge | 1.20.1 | Original 0.8.8* |
| `forge-1.20.1-sbw-0.8.9` | Forge | 1.20.1 | Original 0.8.9 |
| `neoforge-1.21.1-sbw-0.8.8` | NeoForge | 1.21.1 | Original 0.8.8* |
| `neoforge-1.21.1-sbw-0.8.9` | NeoForge | 1.21.1 | Original 0.8.9 |
| `fabric-1.21.1-sbw-0.8.9` | Fabric | 1.21.1 | **ReFabricated 0.8.9** |

\* 0.8.8 modules intentionally omit the wreck mixins / functional wreck hook (source SBW 0.8.8 folders lack `isWreck` / wreck-health expiry).

## Build

```bash
# Fabric (ReFabricated)
./gradlew :fabric-1.21.1-sbw-0.8.9:build

# NeoForge original 0.8.9
./gradlew :neoforge-1.21.1-sbw-0.8.9:build

# Forge original 0.8.9
./gradlew :forge-1.20.1-sbw-0.8.9:build
```

## Shared common layer

- Platform-agnostic wreck logic lives in `common/`.
- Entity persistent NBT: Forge/NeoForge use native `Entity#getPersistentData()`; Fabric uses a mixin holder under the `ForgeData` key (`SbwpwEntityData`).
- Fabric-only mixin: `EntityPersistentDataMixin` (registered only in the Fabric `mixins.json`).

## Fabric runtime stack (ReFabricated)

Hard depends: Fabric API, Fabric Language Kotlin, GeckoLib, Cloth Config, Forge Config API Port, Extensible Enums, Trinkets, SBW ReFabricated ≥0.8.9.

Jar-in-jar (same as SBW ReFabricated): SimpleBedrockModel, CCA base/entity, Team Reborn Energy, Extensible Enums.

## Notes

- Forge/NeoForge modules still point at local SBW jars under sibling project paths (`../SuperbWarfare-…`); adjust those paths if your SBW original builds live elsewhere.
- Compiling a module does not prove full in-game parity; exercise wreck lifecycle per loader.
