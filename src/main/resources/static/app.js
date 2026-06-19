const board = document.querySelector("#board");
const score = document.querySelector("#score");
const statusText = document.querySelector("#status");
const newGameButton = document.querySelector("#newGameButton");
const directionButtons = document.querySelectorAll("[data-direction]");

let gameId = null;
let timer = null;
let latestState = null;

async function request(path, options = {}) {
    const response = await fetch(path, {
        headers: {
            "Content-Type": "application/json",
            ...options.headers
        },
        ...options
    });

    if (!response.ok) {
        throw new Error(`Request failed: ${response.status}`);
    }

    return response.json();
}

async function startGame() {
    stopLoop();
    latestState = await request("/api/game/start", { method: "POST" });
    gameId = latestState.gameId;
    render(latestState);
    timer = window.setInterval(tick, 140);
}

async function tick() {
    if (!gameId || latestState?.gameOver) {
        stopLoop();
        return;
    }

    latestState = await request(`/api/game/${gameId}/tick`, { method: "POST" });
    render(latestState);
}

async function setDirection(direction) {
    if (!gameId || latestState?.gameOver) {
        return;
    }

    latestState = await request(`/api/game/${gameId}/direction`, {
        method: "POST",
        body: JSON.stringify({ direction })
    });
    render(latestState);
}

function stopLoop() {
    if (timer) {
        window.clearInterval(timer);
        timer = null;
    }
}

function render(state) {
    score.textContent = state.score;
    statusText.textContent = state.gameOver ? state.message : state.message;
    board.style.gridTemplateColumns = `repeat(${state.width}, 1fr)`;
    board.style.gridTemplateRows = `repeat(${state.height}, 1fr)`;

    const snakeCells = new Map(state.snake.map((part, index) => [`${part.x},${part.y}`, index]));
    const foodKey = `${state.food.x},${state.food.y}`;
    const cells = [];

    for (let y = 0; y < state.height; y += 1) {
        for (let x = 0; x < state.width; x += 1) {
            const key = `${x},${y}`;
            const cell = document.createElement("div");
            cell.className = "cell";

            if (snakeCells.has(key)) {
                cell.classList.add(snakeCells.get(key) === 0 ? "head" : "snake");
            }

            if (key === foodKey) {
                cell.classList.add("food");
            }

            cells.push(cell);
        }
    }

    board.replaceChildren(...cells);
}

document.addEventListener("keydown", (event) => {
    const directions = {
        ArrowUp: "UP",
        w: "UP",
        W: "UP",
        ArrowDown: "DOWN",
        s: "DOWN",
        S: "DOWN",
        ArrowLeft: "LEFT",
        a: "LEFT",
        A: "LEFT",
        ArrowRight: "RIGHT",
        d: "RIGHT",
        D: "RIGHT"
    };

    const direction = directions[event.key];
    if (direction) {
        event.preventDefault();
        setDirection(direction);
    }
});

directionButtons.forEach((button) => {
    button.addEventListener("click", () => setDirection(button.dataset.direction));
});

newGameButton.addEventListener("click", startGame);
startGame().catch((error) => {
    statusText.textContent = error.message;
});
