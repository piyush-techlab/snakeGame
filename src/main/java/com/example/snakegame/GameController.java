package com.example.snakegame;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/start")
    public GameState start() {
        return gameService.start();
    }

    @GetMapping("/{gameId}")
    public GameState get(@PathVariable String gameId) {
        return gameService.get(gameId);
    }

    @PostMapping("/{gameId}/direction")
    public GameState changeDirection(
            @PathVariable String gameId,
            @RequestBody DirectionRequest request
    ) {
        if (request.direction() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Direction is required.");
        }
        return gameService.changeDirection(gameId, request.direction());
    }

    @PostMapping("/{gameId}/tick")
    public GameState tick(@PathVariable String gameId) {
        return gameService.tick(gameId);
    }

    @ExceptionHandler(GameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleGameNotFound(GameNotFoundException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    public record ErrorResponse(String message) {
    }
}
