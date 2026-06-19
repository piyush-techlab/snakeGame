package com.example.snakegame;

import java.util.List;

public record GameState(
        String gameId,
        int width,
        int height,
        List<Point> snake,
        Point food,
        Direction direction,
        int score,
        boolean gameOver,
        String message
) {
}
