package com.example.snakegame;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class GameService {
    private final Map<String, SnakeGame> games = new ConcurrentHashMap<>();

    public GameState start() {
        SnakeGame game = new SnakeGame();
        GameState state = game.state();
        games.put(state.gameId(), game);
        return state;
    }

    public GameState get(String gameId) {
        return find(gameId).state();
    }

    public GameState changeDirection(String gameId, Direction direction) {
        return find(gameId).changeDirection(direction);
    }

    public GameState tick(String gameId) {
        return find(gameId).tick();
    }

    private SnakeGame find(String gameId) {
        SnakeGame game = games.get(gameId);
        if (game == null) {
            throw new GameNotFoundException(gameId);
        }
        return game;
    }
}
