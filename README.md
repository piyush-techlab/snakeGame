# Snake Game

A browser-based Snake game with a plain HTML, CSS, and JavaScript frontend and a Java Spring Boot backend.

The backend owns the game rules through REST APIs:

- Start or reset a game
- Change direction
- Advance each game tick
- Track score, food, snake body, and game-over state

## Requirements

- Java 17
- Maven 3.9+

## Run Locally

```bash
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080
```

## Build

```bash
mvn clean package
```

The runnable JAR will be created in `target/`.

## API

- `POST /api/game/start` creates a new game.
- `GET /api/game/{gameId}` returns the current game state.
- `POST /api/game/{gameId}/direction` changes direction with JSON like `{ "direction": "UP" }`.
- `POST /api/game/{gameId}/tick` advances the game by one step.
