# Tetris Online

[![CI](https://github.com/Dmitry-Ofitserov/tetris-online/actions/workflows/ci.yml/badge.svg)](https://github.com/Dmitry-Ofitserov/tetris-online/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-11%2B-blue)
![License](https://img.shields.io/badge/License-MIT-green)

[Русский](README.md) | [English](README.en.md)

Online Tetris in Java. The game runs on the server, the client only sends key presses and draws the state it gets back. Accounts, high scores and the leaderboard are stored in PostgreSQL.

![Gameplay](docs/images/game.png)

## Screenshots

| Main menu | Leaderboard |
|---|---|
| ![Main menu](docs/images/main_menu.png) | ![Leaderboard](docs/images/leaderboard.png) |

| Login | Game setup |
|---|---|
| ![Login](docs/images/login.png) | ![Game setup](docs/images/game_setup.png) |

## How it works

```mermaid
flowchart LR
    subgraph client["Client (Swing)"]
        UI[UI panels] --> SC[ServerConnector]
    end
    SC --> CH[ClientHandler, thread per client]
    subgraph server["Server"]
        CH --> GR[GameRoom]
        GR --> GE[GameEngine]
        CH --> DB[DatabaseManager]
    end
    DB --> PG[(PostgreSQL)]
```

The client holds no game state. Moves arrive as messages (LEFT, RIGHT, ROTATE, DROP and so on), the server applies them to the engine, ticks gravity on its own timer and sends back the full board after every change. A game is seeded at start, so the same level and seed give the same piece sequence.

What each part does:

- `client`: Swing panels for the screens, plus ServerConnector, which owns the socket and forwards incoming messages to the UI thread
- `common`: GameState and one class per message type, shared by both sides so serialization stays in sync
- `server`: accept loop, one ClientHandler thread per connection, GameRoom with the tick scheduler, GameEngine for movement, collision, line clears and scoring, DatabaseManager for PostgreSQL access through a HikariCP pool

Actions from connections that have not logged in are ignored, the server checks auth itself.

### Protocol

Newline delimited JSON over TCP, both sides switch on the type field:

| Type | Direction | Purpose |
|---|---|---|
| `login` / `login_response` | C → S / S → C | Log in, response carries user stats |
| `register` / `register_response` | C → S / S → C | Create an account |
| `start_game` | C → S | Start a seeded game at a chosen level |
| `game_action` | C → S | Key press: move, rotate, drop |
| `game_state` | S → C | Full board state |
| `game_over` | S → C | Final score and lines, saved on the server |
| `stats_update` | S → C | Updated high score and games played |
| `leaderboard` / `leaderboard_response` | C → S / S → C | Top scores |
| `error` | S → C | Error report |

### Tech stack

| Layer | Technology |
|---|---|
| Language | Java 11 |
| UI | Swing |
| Transport | TCP, newline delimited JSON |
| Serialization | Gson |
| Database | PostgreSQL + JDBC |
| Connection pool | HikariCP |
| Build | Maven, Shade plugin |
| CI | GitHub Actions |

## Running with Docker

Compose starts the database and the server with one command:

```bash
docker compose up --build
```

PostgreSQL runs as the db service, the schema is created from sql/create_tables.sql on first start, and the server listens on port 8888 on the host. The client is a Swing app and needs a screen, so it still runs on the host:

```bash
java -jar target/TetrisOnline-1.0.jar
```

## How to run without Docker

You need JDK 11+, Maven 3.6+ and PostgreSQL 12+.

1. Create the database:

   ```bash
   psql -U postgres -c "CREATE DATABASE tetris_db"
   psql -U postgres -d tetris_db -f sql/create_tables.sql
   ```

2. Connection settings come from environment variables. Defaults point at localhost:5432/tetris_db:

   | Variable | Default |
   |---|---|
   | `TETRIS_DB_URL` | `jdbc:postgresql://localhost:5432/tetris_db` |
   | `TETRIS_DB_USER` | `postgres` |
   | `TETRIS_DB_PASSWORD` | none |

3. Build and start the server:

   ```bash
   mvn package
   java -cp target/TetrisOnline-1.0.jar com.tetris.server.TetrisServer
   ```

4. In another terminal start the client:

   ```bash
   java -jar target/TetrisOnline-1.0.jar
   ```

Connect to localhost:8888, register an account and play.

## Controls

| Key | Action |
|---|---|
| ← / → | Move |
| ↑ | Rotate |
| ↓ | Soft drop |
| Space | Hard drop |

## Project structure

```
src/main/java/com/tetris/
    client/               Swing app and socket connector
        ui/               one panel per screen
    common/               shared by client and server
        messages/         protocol message classes
    server/               accept loop, handlers, game engine, database access
sql/                      database schema
```

## License

[MIT](LICENSE)
