## Essential Commands
- `mvn clean install` to build the project (required before any tests or execution)
- `mvn test` to run tests (Maven Surefire, JUnit 5)
- `mvn clean package` produces `target/PotionGamesX-<version>.jar`; it is a **Paper plugin** (copy it into `plugins/` of a Paper server), not a standalone executable

## Build/Execution Workflow
- Maven-based project: always run `mvn clean` before `mvn install` to purge build artifacts
- Tests in `src/test` are JUnit 5 unit tests (pure JVM, no Bukkit server needed)
- Plugin JAR path is `target/PotionGamesX-*.jar` (version matches pom.xml); `java -jar` does not work for a Bukkit plugin

## Important Rules
- NEVER commit changes unless explicitly asked. Stage with `git add` and wait for user confirmation before committing.
- The compile fails on javac warnings (`maven-compiler-plugin` `failOnWarning` = `-Werror` with `-Xlint:all`). Fix warnings instead of suppressing them; a justified `@SuppressWarnings` needs a comment.
- Whenever `README.md` changes (commands, config keys, features, version requirements), update `docs/store/spigot-description.txt` (the BBCode store description for SpigotMC/BuiltByBit) in the same change and tell the user to paste it again — README-only changes leave the store page stale.

## Repo-Specific Quirks
- Plugin configuration in `src/main/resources/plugin.yml` requires `mvn package` to generate JAR
- CI/CD uses `mvn` for all builds
- No official documentation for deployment; infrastructure flow inferred from `target/classes/config.yml`

## Critical Paths
- Development: `mvn compile` -> `mvn test` -> `mvn package` (JAR for the server's `plugins/` folder)
- Testing: Skip `mvn package` if only running unit tests
- Failure Handling: `mvn clean` always resolves transient build errors

## Release Process
- Release triggers on push to `main` when version changes in pom.xml
- Release body is extracted from CHANGELOG.md:
  - Pre-release versions (contain `-`, e.g. `1.0.0-dev.2`): extracts `## [Unreleased]` section
  - Full releases (no `-`, e.g. `1.0.0`): extracts `## [version]` section
- **Before cutting a full release**, the CHANGELOG.md must be updated:
  1. Rename `## [Unreleased]` to `## [version] - YYYY-MM-DD`
  2. Add a fresh `## [Unreleased]` section at the top for future development
  3. Set pom.xml version to the release version (remove `-dev.X` suffix)

## Current State (2026-11-13)

Bug-fix wave against legacy 7.0.1: every audit finding is fixed, documented in `CHANGELOG.md` and merged. Invariants that must not regress:

- **Round time** is stored in **seconds**; `LobbyConfig.normalizeRoundTime` is the only minutes→seconds conversion.
- **Team count** = `maxPlayers / teamSize` (min. 2). `Lobby#assignTeam` keeps the lobby counters and the `ArenaStateManager` selector counters in sync; `clearTeams()`/`distributeTeams()` re-seed the selector, otherwise the GUI is empty after round 1.
- **Spawns/blocks**: `Lobby` tracks placed/broken/liquid blocks; `Lobby#isGameWorld` (hub + arenas) and `Game#isRoundWorld` (arena of a running round) scope world-level guards.
- **Lobby lifecycle**: `RESET` only touches its own lobby and returns its players to the hub; an emptied lobby ends a running round through `ENDING`, drops the pause flag and keeps exactly one tick task (`startTick()` is guarded).
- **Spectators**: `Lobby#addSpectatorPlayer` keeps the player at the death location, `removeSpectatorPlayer` restores gamemode/inventory/effects/collision/scoreboard.
- **Round start**: `Participant#startRound()` (survival, clean inventory, offhand cleared); `Lobby#giveRichKidCoins()` for the Rich Kid kit.
- **Shop**: purchases need coins plus one `GLASS_BOTTLE`; both come from the `shop` loot pool while `activateShop` is on.
- **Stats**: `DatabaseManager` is the only DB access, all APIs take UUID strings, counters increment in SQL, `Stats.UUID` is unique.
- **Messages**: all player-facing text lives in `messages.yml` (`en_US` + `de_DE`, key parity enforced by `MessagesYamlTest`) behind typed `Messages` accessors.
- **Legacy migration**: `LegacyConfigMigrator` runs from `BootstrapInitializer` before `Game.load()` and only fills gaps (lobbies from `arenadata.yml` / `pg.Lobby.*`, global arenas into every lobby with name-level dedup, `settings.*`, `pg.singleLobby` from `pg.lobbySystem`). `LegacyArenaImporter` is the pure copy logic; there is no import command, the admin deletes `arenadata.yml` when done.
- **Legacy parity switches**: `pg.singleLobby` enables the short setup command forms (lobby 1), `pg.activePotions` caps the shop entries that are shown *and* buyable, and the arena selector paper is only handed out when `Lobby#hasArenaChoice()`.
- **World restore**: `Lobby#restoreWorldState()` puts blocks and gamerules back and is used by `RESET`, `ReloadHandler` and `onDisable` — never drop block tracking without restoring.

## Session Summary (2026-06-11)

### Completed: Lobby GUI & Inventory Overhaul

**Arena Selector Fixes:**
- Fixed "Random" option displaying 0 votes — now shows actual vote count via `getLobbyVoteCount`
- Random item uses `Messages.RandomItem()` for proper naming

**Kit Selector Fix:**
- Added `handleKitSelection` listener method — now properly applies kit+items on selection

**Inventory Style Unification:**
- Arena selector, kit selector, team selector, stats, leave items all use `DARK_AQUA`, no prefix
- Inventory titles (ArenaSelectorTitle, KitSelector, SelectorTeamTitle) no longer use prefix line

**Messages.java Refactoring:**
- Eliminated all 107 `Messages.raw("key", "default")` calls project-wide
- Replaced with 86 typed `*Text()` methods in `Messages.java` (`Messages.SomethingText()`)
- Existing parameterized methods (`get(key, default, args...)`) left unchanged
- Methods that had both `raw` and parameterized usage were preserved as the parameterized versions are still needed.

### Completed: Dead Code Cleanup

**Removed 5 unused files:**
- `BlockTracker.java`, `PotionChest.java`, `LootTable.java` — never imported or instantiated
- `LobbySettings.java` — entire class dead (zero imports project-wide)
- `ConfigKeys.java` — 36/37 enum values dead; single live use inlined at call site

**Lobby.java cleanup (~30 dead methods removed):**
- Dead voting/team getters (`getVotingMap`, `getTeamsMap`, `getCurrentVote`, etc.) — migration to ArenaStateManager complete
- Dead flag getters/setters (`isForcearena`, `isVoteallowed`, `isKitallowed`, `isBuildAllowed`, `isSingleArena`, etc.) — state managed via LobbyStateManager
- Dead accessors (`getChests`, `getPlacedBlocks`, `getBreakeedBlocks`, `getArenaCount`, `hasArena`, etc.)
- Dead operations (`pauseGame`, `resumeGame`, `activateTeam`, `getTeamMembers`)

**Model cleanup (Arena, Game, LobbyConfig, Participant):**
- `Arena.java` — removed 13 dead methods (stale voting/chest/loot/settings accessors)
- `Game.java` — removed 8 dead orchestration methods + 10 empty loot/shop fields (data lives in ItemStateManager)
- `LobbyConfig.java` — removed 10 dead getters/setters (setters were also buggy — wrong config path)
- `Participant.java` — removed dead `getLobby()`

**Manager cleanup:**
- `ILobbyStateManager` / `LobbyStateManager` — removed 21 dead method declarations
- `IArenaStateManager` / `ArenaStateManager` — removed global voting (dead) + `clearLobbyVotes`, `getWinningArenaForLobby`, `getLobbyTeamAmount`, `markPlayerVotedInLobby`, `clearLobbyTeams`
- `IConfigurationManager` / `ConfigurationManager` — removed ~65 dead getter/setter methods; kept live ones
- `IBlockStateManager` / `BlockStateManager` — removed 28 dead methods, 5 unused fields
- `IPlayerStateManager` / `PlayerStateManager` — removed 22 dead methods, 3 unused fields
- `IDatabaseManager` / `DatabaseManager` — removed 20 dead Player-based convenience methods
- `IManager` — removed `reload()` (zero callers); removed `reload()` from 8 implementations
- `ISetupHandler` / `SetupHandler` — removed 9 dead parameterless overloads
- `Messages.raw()` — removed (zero callers after Text method migration)

**Settings.java cleanup:**
- Removed 19 dead static fields (all written but never read; duplicate of ConfigurationManager values)