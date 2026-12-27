# VSLimiter

**VSLimiter** is a lightweight Paper plugin by **Veyl Studio** that helps server owners control redstone activity, piston spam, nearby entity density, and dropped-item buildup.

## Requirements
- Paper or a compatible fork (Purpur supported)
- Paper 1.21.11 API (Purpur compatible)
- Java 21

## Features
- Redstone component, hopper, and piston/observer placement limits within a configurable radius of the placed block, restricted to its chunk.
- Per-chunk redstone pulse and piston movement throttling, reset on a configurable tick interval.
- Nearby monster, animal, villager, and dropped-item spawn limits.
- Admin control panel with area scan, two settings pages, statistics, language selector, and nearby item cleanup.
- Czech, English, Slovak, German, and Polish language selections.
- Persistent player language, limits, and statistics.
- Bypass permission and configurable admin permission.
- Geyser/Floodgate compatible: uses standard Bukkit commands, inventories, and gameplay events; no Java-edition-only client feature is required.

## Commands
| Command | Description |
|---|---|
| `/vslimiter` | Open the admin panel |
| `/vslimiter gui` | Open the admin panel |
| `/vslimiter scan` | Open area scan |
| `/vslimiter settings` | Open block limits |
| `/vslimiter stats` | View statistics |
| `/vslimiter clearitems` | Remove dropped items around you |
| `/vslimiter set <limit> <number>` | Change a limit |
| `/vslimiter reset` | Restore default limits |
| `/vslimiter resetstats` | Reset statistics |
| `/vslimiter reload` | Reload configuration and messages |
| `/vslang <cz/en/sk/de/pl>` | Change your language |

Accepted `set` names: `redstone`, `hoppers`, `pistons`, `pulses`, `pistonmoves`, `radius`, `monsters`, `animals`, `villagers`, `items`.

## Permissions
- `vslimiter.admin` — access admin commands and staff alerts (default: OP).
- `vslimiter.bypass` — bypass block placement limits (default: false).

## Configuration
- `config.yml` — default limits, minimum values, permissions, feature toggles, scan radius, warning cooldown, prefix, and GUI material overrides.
- `messages.yml` — localized messages. Missing translations fall back to English.
- `data.yml` — generated automatically; stores player language, customized limits, and statistics.

Limits are clamped to their configured minimum. Values can be changed without editing Java source.

## Build
```bash
mvn -B clean package
```
The resulting jar is `target/VSLimiter-1.0.0.jar`.

## Notes
The plugin uses server-side Bukkit/Paper APIs and does not require Geyser or Floodgate as a dependency. Cross-play behavior is inherited from the server's Geyser/Floodgate setup. The repository GitHub Actions workflow compiles the plugin; compilation is not a substitute for in-game testing.
