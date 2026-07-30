# Superb Warfare: Persistent Wrecks

Addon mod ID: `sbwpersistentwrecks`

This project contains four loader/SBW-specific modules. The 0.8.9 modules implement the inspected persistent-wreck hook where SBW marks a vehicle as `isWreck` and removes it after `health <= -getMaxHealth()`.

The supplied SBW 0.8.8 source folders do not contain that wreck implementation (`isWreck`, `TurretWreckEntity`, or wreck-health expiry), so the 0.8.8 artifacts are intentionally not claimed as tested functional support in the final report.

See `FINAL_REPORT.md` for the exact build results, artifact paths, inspected SBW hooks, and unrun game-test items.
