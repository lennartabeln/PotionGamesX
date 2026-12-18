# PotionGamesX - Official Documentation

> A modern Minecraft minigames plugin for Paper servers with potions, loot, and team-based gameplay.

## 📋 Documentation Index

- **[README.md](README.md)** - Main plugin features and installation
- **[CHANGELOG.md](CHANGELOG.md)** - Version history and release notes

## 🚀 Quick Start

### Build
```bash
mvn clean install        # build + unit tests (add -DskipTests to skip them)
```

Javac warnings fail the build (`failOnWarning` with `-Xlint:all`), so a green build is also a warning-free build.

### Deploy
1. Copy `target/PotionGamesX-*.jar` to server `plugins/`
2. Restart server
3. Configure in `plugins/PotionGamesX/config.yml`
4. Use `/pg help` for commands

## 📦 What's Included

### Core Features
- ✅ Multi-lobby minigames system (unlimited lobbies)
- ✅ Customizable loot chests with probability-weighted pools
- ✅ Team-based gameplay with custom team sizes and team-aware win conditions
- ✅ Potion shop system with kit sale prices
- ✅ Player kits
- ✅ Deathmatch mode for final battles
- ✅ Spectator mode for eliminated players and late joiners (`spectateRunningRound`)
- ✅ Player statistics (SQLite/MySQL)
- ✅ Top 3 player display wall
- ✅ Built-in update check with clickable download link, `/pg version download` and optional auto-download into `plugins/update`

### Modern Architecture
- ✅ Class-based OOP (no monolithic patterns)
- ✅ Manager-based state delegation
- ✅ Individual command classes (not monolithic)
- ✅ Separated event listeners
- ✅ Configuration-driven design
- ✅ Warning-free build (`-Xlint:all` + `-Werror`), enforced in CI

### Admin Commands
- `/pg setup` - Interactive setup wizard (lobbies, arenas, spawns, chests, signs)
- `/pg config` - View configuration
- `/pg status` - Show server status and lobbies
- `/pg reload` - Reload every config file
- `/pg gameserver` - Toggle game server mode (game server vs. hub/lobby server)
- `/pg database` - Switch MySQL/SQLite
- `/pg kick` - Remove players from lobbies
- `/pg top [kills|deaths|wins|kd]` - Show leaderboards
- `/pg start` / `/pg pause` / `/pg force <arena>` - Control the running round
- `/pg build` - Toggle build mode in the lobby you stand in
- `/pg sign <lobby>` - Turn the sign you look at into a join sign
- `/pg setcountdown <seconds>` - Change the countdown (console: the global default)
- `/pg version [download]` - Show the plugin and the latest release version; `download` fetches the release into `plugins/update`

The complete command and permission table lives in [README.md](README.md).

## ⬆️ Upgrading from the legacy release (7.0.1)

Copy your old `plugins/PotionGames/arenadata.yml` and `config.yml` into `plugins/PotionGamesX/` and start the server. The plugin migrates automatically:

| Legacy source | Becomes |
|---|---|
| `arenadata.yml` → `pg.lobbies.<id>` | lobby with `spawn` (from `coords`) and `settings.*` |
| `config.yml` → `pg.Lobby.coords`/`pg.Lobby.sign` | lobby **1** (single-lobby servers) |
| `arenadata.yml` → `pg.arenas.<n>` | arenas of every lobby (existing names skipped, spawns/deathmatch verbatim) |
| `config.yml` → `pg.lobbySystem` | `pg.singleLobby` (`false` → `true`) |
| `lobbies.yml` root settings | `pg.lobbies.<id>.settings.*` |

Nothing is overwritten and the migration is idempotent (it only logs when it did something), so **no command is needed** for the upgrade.

**After a successful migration delete `arenadata.yml`.** While the file exists, its arenas are checked again on every start — an arena an admin deleted on purpose would be re-imported. A differently named legacy file (e.g. a backup) just has to be renamed to `arenadata.yml` before the next start.

## 🛠️ Configuration

All config files in `plugins/PotionGamesX/`:

| File | Purpose |
|------|---------|
| **config.yml** | Global settings |
| **lobbies.yml** | Lobbies, arenas, spawn locations |
| **chests.yml** | Chest loot item definitions |
| **shop.yml** | Shop item definitions |
| **kits.yml** | Kit definitions |
| **messages.yml** | Localized text messages |

Every file documents its own keys in English - what each toggle does, which values are allowed and how to add an entry. An existing installation keeps its own values and comments; the shipped files are the reference.

## 🔄 Updates

On start (and on `/pg version`) the plugin asks the GitHub releases of the project for a newer build and follows the channel of the installed build: a dev build also sees the next stable release, a stable build only sees newer stable releases.

- **`/pg version`** - shows the version, the check result and a clickable direct link to the release asset.
- **`/pg version download`** - downloads the release into `plugins/update`.
- **`pg.autoUpdate: true`** - does the same automatically on start (default `false`).

A running plugin jar is never replaced: the download is written under the **same file name as the loaded plugin jar** into `plugins/update`, which Paper installs on the next server start. Every download is verified against the SHA-256 digest GitHub reports for the release asset before anything is written.

## 📊 Build Status

| Metric | Status |
|--------|--------|
| Java | 25+ required |
| Paper | 26.4.1+ required |
| Compiler | Warning-free (`-Xlint:all`, `-Werror`) |
| Tests | ✅ JUnit 5 unit tests (`mvn test`) |
| JAR Size | ~0.30 MB (dependencies are downloaded by the server) |

## 🔗 Requirements

- **Java 25+**
- **Maven 3.8+**
- **Paper 26.4.1+**
- **VaultAPI 1.7.1** (optional, for economy)
- **Multiverse-Core** (soft dependency)

## 🏗️ Project Structure

```
src/main/java/com/tw0far/potiongames/
├── models/              # Domain models (Game, Lobby, etc)
├── managers/            # State managers (Config, Database, etc)
├── commands/            # Individual command classes
├── listeners/           # Separated event handlers
├── handlers/            # Complex workflows
├── bootstrap/           # Startup initialization
├── util/                # Utilities and helpers
└── PotionGamesX.java    # Main plugin class
```

## 📝 Key Files

| File | Purpose |
|------|---------|
| pom.xml | Maven build configuration |
| plugin.yml | Minecraft plugin metadata |

## 🚨 Support

For issues, features, or questions:
1. Check console logs for error messages
2. Verify config files are valid YAML
3. Open an issue on the [GitHub repository](https://github.com/lennartabeln/PotionGamesX/issues)

## 📜 License

Licensed under the [MIT License](LICENSE).
