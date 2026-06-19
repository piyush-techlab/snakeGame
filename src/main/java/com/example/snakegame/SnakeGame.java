package com.example.snakegame;

import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class SnakeGame {
    private static final int WIDTH = 24;
    private static final int HEIGHT = 18;

    private final String gameId;
    private final SecureRandom random;
    private final Deque<Point> snake;
    private Direction direction;
    private Point food;
    private int score;
    private boolean gameOver;
    private String message;

    public SnakeGame() {
        this(UUID.randomUUID().toString(), new SecureRandom());
    }

    SnakeGame(String gameId, SecureRandom random) {
        this.gameId = gameId;
        this.random = random;
        this.snake = new ArrayDeque<>();
        reset();
    }

    public synchronized GameState state() {
        return new GameState(
                gameId,
                WIDTH,
                HEIGHT,
                List.copyOf(snake),
                food,
                direction,
                score,
                gameOver,
                message
        );
    }

    public synchronized GameState changeDirection(Direction nextDirection) {
        if (!gameOver && !direction.isOpposite(nextDirection)) {
            direction = nextDirection;
        }
        return state();
    }

    public synchronized GameState tick() {
        if (gameOver) {
            return state();
        }

        Point head = snake.peekFirst();
        Point next = new Point(head.x() + direction.dx(), head.y() + direction.dy());
        Point tail = snake.peekLast();
        boolean eatsFood = next.equals(food);

        if (hitsWall(next) || hitsSelf(next, eatsFood ? null : tail)) {
            gameOver = true;
            message = "Game over. Final score: " + score;
            return state();
        }

        snake.addFirst(next);
        if (eatsFood) {
            score += 10;
            food = placeFood();
            message = "Nice bite.";
        } else {
            snake.removeLast();
            message = "Keep going.";
        }

        return state();
    }

    private void reset() {
        snake.clear();
        int centerX = WIDTH / 2;
        int centerY = HEIGHT / 2;
        snake.add(new Point(centerX, centerY));
        snake.add(new Point(centerX - 1, centerY));
        snake.add(new Point(centerX - 2, centerY));
        direction = Direction.RIGHT;
        score = 0;
        gameOver = false;
        message = "Ready.";
        food = placeFood();
    }

    private boolean hitsWall(Point point) {
        return point.x() < 0 || point.y() < 0 || point.x() >= WIDTH || point.y() >= HEIGHT;
    }

    private boolean hitsSelf(Point point, Point ignoredTail) {
        return snake.stream()
                .filter(bodyPart -> !bodyPart.equals(ignoredTail))
                .anyMatch(bodyPart -> bodyPart.equals(point));
    }

    private Point placeFood() {
        Set<Point> occupied = new HashSet<>(snake);
        List<Point> openCells = new ArrayList<>();

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                Point candidate = new Point(x, y);
                if (!occupied.contains(candidate)) {
                    openCells.add(candidate);
                }
            }
        }

        if (openCells.isEmpty()) {
            gameOver = true;
            message = "You filled the board. Perfect game.";
            return snake.peekFirst();
        }

        return openCells.get(random.nextInt(openCells.size()));
    }
}
