# Connect Four

A web-based implementation of the classic [Connect Four](https://en.wikipedia.org/wiki/Connect_Four) game, built with Kotlin/JS and Compose HTML on the frontend and Spring Boot on the backend.

---

## Features

### Core Gameplay
- **Configurable board** — rows and columns adjustable via the Settings screen
- **Configurable win condition** — Connect 4 through Connect 10
- **Gravity mechanics** — pieces stack from the bottom of each column
- **Two-player local multiplayer** — players alternate turns on the same device
- **Win and draw detection** — checks horizontal, vertical, and both diagonals
- **Undo move** — step back one move at any time during the game

### Bonus Features
- **Piece fall animation** — CSS transition simulates the piece dropping into the slot
- **Session persistence** — game state (board, player names, config) is saved to `localStorage` and survives a browser refresh; a "Resume Game" button appears on the menu when a saved game exists

### Beyond the Task
- **REST backend** — Spring Boot API stores completed game results in PostgreSQL
- **Leaderboard** — ranks all players by wins, losses, draws, and win rate
- **Game history** — full list of past games accessible via the API
- **Player names** — each player enters a custom name before the game starts

---

## Implementation Details

### Game Engine
The core logic lives in `frontend/src/jsMain/kotlin/com/connectfour/game/GameEngine.kt` as a pure stateless object — no UI dependencies. `dropPiece()` finds the lowest empty row in the selected column and returns a new `GameState`. Win detection scans all four directions (horizontal, vertical, two diagonals) from the last placed piece outward, returning the winning cells so the UI can highlight them. Draw is detected when the board is completely full with no winner.

### Persistence
`LocalStorageService` serializes the full `GameState` (board, current player, config, move history) to JSON and writes it to `localStorage` on every move. On app load, `App.kt` checks for a saved game and shows a "Resume Game" button on the menu if one exists. Move history is stored as a stack, enabling the undo feature.

### Animations
The piece fall animation is a CSS `@keyframes` transition defined in `styles.css`. Each cell rendered by `GameView.kt` receives a dynamic inline style with `animation-delay` calculated from the row index, so pieces appear to drop from the top of the column to their final position.

### Backend & Leaderboard
When a game ends, `ApiClient.kt` sends a `POST /api/games` request with the result. The backend persists it via Spring Data JPA to PostgreSQL. The leaderboard is computed in `LeaderboardService.kt` by aggregating all stored games per player — no separate stats table, calculated on read and sorted by wins then win rate.

### Responsive Layout
The board is built with CSS Grid where the column and row repeat counts are driven by the configured board dimensions. Cell size is calculated dynamically in `GameView.kt` and applied as inline `px` values, so the board scales to fit the screen. Column click targets span the full height of the grid, keeping the game playable on both desktop and touch screens.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | Kotlin/JS, Compose HTML, Webpack |
| Backend | Kotlin, Spring Boot 3.2.5, Spring Data JPA |
| Database | PostgreSQL 16 |
| Build | Gradle 8.10 (Kotlin DSL) |
| Containerization | Docker, Docker Compose |
| Testing | JUnit 5, Mockito |

---

## Project Structure

```
connect-four-game/
├── frontend/               # Kotlin/JS Compose HTML app
│   └── src/jsMain/kotlin/com/connectfour/
│       ├── Main.kt         # Entry point
│       ├── ui/             # App, Menu, Game, Settings, Leaderboard views
│       ├── game/           # GameEngine, GameState, GameConfig, GameResult
│       ├── api/            # HTTP client (save game, fetch leaderboard)
│       └── storage/        # localStorage persistence
├── backend/                # Spring Boot REST API
│   └── src/main/kotlin/com/connectfour/
│       ├── controller/     # GameResultController, LeaderboardController
│       ├── service/        # GameResultService, LeaderboardService
│       ├── repository/     # GameResultRepository (Spring Data JPA)
│       ├── entity/         # GameResultEntity
│       ├── dto/            # Request/response DTOs
│       └── model/          # GameResultType enum
├── docker-compose.yml
└── build.gradle.kts
```

---

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/games` | Save a completed game result |
| `GET` | `/api/games` | Retrieve full game history *(not exposed in UI, intended for future development)* |
| `GET` | `/api/leaderboard` | Retrieve player leaderboard |

---

## Running with Docker

### Prerequisites
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)

### Steps

```bash
 docker compose up --build
```

This starts three containers:
- **postgres** — PostgreSQL 16 database on port `5432`
- **backend** — Spring Boot API on port `8081`
- **frontend** — Nginx serving the compiled frontend on port `8080`

Open [http://localhost:8080](http://localhost:8080) in your browser.

To stop everything:
```bash
 docker compose down
```

To stop and delete the database volume:
```bash
 docker compose down -v
```

---

## Running Locally (except database, run via Docker)

### Prerequisites
- JDK 21 or higher
- Docker Desktop (for the database only)

No Gradle installation required — the project uses the Gradle wrapper (`gradlew`).

> The frontend works independently of the backend. The backend and database are only required for the Leaderboard feature.

### 1. Start the database

```bash
 docker compose up postgres
```

### 2. Start the backend

```bash
 .\gradlew :backend:bootRun
```

Backend runs on [http://localhost:8081](http://localhost:8081).

### 3. Start the frontend

```bash
 .\gradlew :frontend:jsRun
```

Frontend runs on [http://localhost:8080](http://localhost:8080).

---

## Running Tests

### Backend unit tests

```bash
 .\gradlew :backend:test
```

To force a re-run (bypassing Gradle's up-to-date cache):
```bash
 .\gradlew :backend:test --rerun-tasks
```

Test reports are generated at:
```
backend/build/reports/tests/test/index.html
```

### Frontend tests

```bash
 .\gradlew :frontend:jsTest --rerun-tasks
```

---

## Default Game Configuration

| Setting | Default | Range |
|---|---|---|
| Rows | 6 | 4 – 20 |
| Columns | 7 | 4 – 20 |
| Win condition | 4 | 3 – 10 |

All settings are adjustable in-app via the Settings screen before starting a game.
