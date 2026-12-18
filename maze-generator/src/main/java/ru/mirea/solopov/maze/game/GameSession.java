package ru.mirea.solopov.maze.game;

import java.util.Objects;
import ru.mirea.solopov.maze.model.Direction;
import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;

/** Состояние одной попытки; решение лабиринта хранится отдельно и не перемещает игрока. */
public final class GameSession {
    private final Maze maze;
    private Position player;
    private int steps;
    private GameStatus status;

    public GameSession(Maze maze) {
        this.maze = Objects.requireNonNull(maze);
        this.player = maze.entrance();
        this.steps = 0;
        this.status = GameStatus.ACTIVE;
    }

    public Maze maze() { return maze; }
    public Position player() { return player; }
    public int steps() { return steps; }
    public GameStatus status() { return status; }

    public MoveResult move(Direction direction) {
        Objects.requireNonNull(direction);
        if (status != GameStatus.ACTIVE) return new MoveResult(false, "Игровая попытка уже завершена");
        if (!maze.canMove(player, direction)) return new MoveResult(false, "Ход запрещён: стена или граница лабиринта");
        player = player.move(direction);
        steps++;
        if (player.equals(maze.exit())) {
            status = GameStatus.WON;
            return new MoveResult(true, "Победа! Лабиринт пройден за " + steps + " шаг(ов).");
        }
        return new MoveResult(true, "Ход выполнен");
    }

    public void quit() {
        if (status == GameStatus.ACTIVE) status = GameStatus.QUIT;
    }
}
