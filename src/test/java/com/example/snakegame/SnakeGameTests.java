package com.example.snakegame;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SnakeGameTests {
    @Test
    void startsWithCenteredSnakeAndFood() {
        SnakeGame game = new SnakeGame();

        GameState state = game.state();

        assertThat(state.snake()).hasSize(3);
        assertThat(state.direction()).isEqualTo(Direction.RIGHT);
        assertThat(state.food()).isNotNull();
        assertThat(state.gameOver()).isFalse();
    }

    @Test
    void preventsImmediateReverseDirection() {
        SnakeGame game = new SnakeGame();

        GameState state = game.changeDirection(Direction.LEFT);

        assertThat(state.direction()).isEqualTo(Direction.RIGHT);
    }

    @Test
    void endsGameWhenSnakeHitsWall() {
        SnakeGame game = new SnakeGame();

        GameState state = game.state();
        for (int i = 0; i < state.width(); i++) {
            state = game.tick();
        }

        assertThat(state.gameOver()).isTrue();
        assertThat(state.message()).contains("Game over");
    }
}
