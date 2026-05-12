# Tetris Online

[![CI](https://github.com/Dmitry-Ofitserov/tetris-online/actions/workflows/ci.yml/badge.svg)](https://github.com/Dmitry-Ofitserov/tetris-online/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-11%2B-blue)
![License](https://img.shields.io/badge/License-MIT-green)

[Русский](README.md) | [English](README.en.md)

Онлайн тетрис на Java. Игра считается на сервере, клиент только отправляет нажатия клавиш и рисует то состояние, которое ему пришло. Аккаунты, рекорды и таблица лидеров хранятся в PostgreSQL.

![Игровой процесс](docs/images/game.png)

## Скриншоты

| Главное меню | Таблица лидеров |
|---|---|
| ![Главное меню](docs/images/main_menu.png) | ![Таблица лидеров](docs/images/leaderboard.png) |

| Вход | Настройка игры |
|---|---|
| ![Вход](docs/images/login.png) | ![Настройка игры](docs/images/game_setup.png) |

## Как это устроено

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

Клиент не хранит игровое состояние. Действия приходят сообщениями (LEFT, RIGHT, ROTATE, DROP и так далее), сервер применяет их к движку, двигает фигуры по своему таймеру и после каждого изменения отправляет поле целиком. При старте передаются уровень и seed, поэтому одинаковые параметры дают одинаковую последовательность фигур.

Из чего состоит код:

- `client`: панели Swing для каждого экрана и ServerConnector, который держит сокет и передаёт входящие сообщения в поток интерфейса
- `common`: GameState и классы сообщений, общие для обеих сторон, поэтому сериализация не расходится
- `server`: цикл accept, по потоку ClientHandler на каждое подключение, GameRoom с планировщиком тиков, GameEngine отвечает за перемещение фигур, коллизии, снос линий и очки, DatabaseManager работает с PostgreSQL через пул HikariCP

Действия с неавторизованных подключений игнорируются, сервер проверяет авторизацию сам, без участия интерфейса.

### Протокол

JSON с разделением переводами строк поверх TCP, обе стороны разбирают сообщения по полю type:

| Тип | Направление | Назначение |
|---|---|---|
| `login` / `login_response` | К → С / С → К | Вход, в ответе статистика игрока |
| `register` / `register_response` | К → С / С → К | Регистрация аккаунта |
| `start_game` | К → С | Начать игру с заданным уровнем и seed |
| `game_action` | К → С | Нажатие клавиши: движение, поворот, сброс |
| `game_state` | С → К | Полное состояние поля |
| `game_over` | С → К | Итоговый счёт и линии, сохраняются на сервере |
| `stats_update` | С → К | Обновлённые рекорд и число игр |
| `leaderboard` / `leaderboard_response` | К → С / С → К | Таблица лидеров |
| `error` | С → К | Сообщение об ошибке |

### Технологии

| Слой | Технология |
|---|---|
| Язык | Java 11 |
| Интерфейс | Swing |
| Транспорт | TCP, JSON построчно |
| Сериализация | Gson |
| База данных | PostgreSQL + JDBC |
| Пул соединений | HikariCP |
| Сборка | Maven, Shade plugin |
| CI | GitHub Actions |

## Запуск в Docker

Compose поднимает базу данных и сервер одной командой:

```bash
docker compose up --build
```

PostgreSQL стартует как сервис db, схема создаётся из sql/create_tables.sql при первом запуске, сервер слушает порт 8888 на хосте. Клиенту нужен экран, поэтому он запускается на хосте как обычно:

```bash
java -jar target/TetrisOnline-1.0.jar
```

## Как запустить без Docker

Понадобятся JDK 11+, Maven 3.6+ и PostgreSQL 12+.

1. Создайте базу данных:

   ```bash
   psql -U postgres -c "CREATE DATABASE tetris_db"
   psql -U postgres -d tetris_db -f sql/create_tables.sql
   ```

2. Параметры подключения читаются из переменных окружения. По умолчанию используется localhost:5432/tetris_db:

   | Переменная | Значение по умолчанию |
   |---|---|
   | `TETRIS_DB_URL` | `jdbc:postgresql://localhost:5432/tetris_db` |
   | `TETRIS_DB_USER` | `postgres` |
   | `TETRIS_DB_PASSWORD` | нет |

3. Соберите проект и запустите сервер:

   ```bash
   mvn package
   java -cp target/TetrisOnline-1.0.jar com.tetris.server.TetrisServer
   ```

4. В другом терминале запустите клиент:

   ```bash
   java -jar target/TetrisOnline-1.0.jar
   ```

Подключайтесь к localhost:8888, зарегистрируйтесь и играйте.

## Управление

| Клавиша | Действие |
|---|---|
| ← / → | Перемещение |
| ↑ | Поворот |
| ↓ | Плавное падение |
| Space | Мгновенный сброс |

## Структура проекта

```
src/main/java/com/tetris/
    client/               приложение Swing и коннект к серверу
        ui/               панель на каждый экран
    common/               общее для клиента и сервера
        messages/         классы сообщений протокола
    server/               accept loop, обработчики, игровой движок, работа с БД
sql/                      схема базы данных
```

## Лицензия

[MIT](LICENSE)
