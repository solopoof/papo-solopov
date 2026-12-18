package ru.mirea.solopov.maze.command;

import java.util.Objects;
import ru.mirea.solopov.maze.game.GameSession;
import ru.mirea.solopov.maze.game.MoveResult;
import ru.mirea.solopov.maze.model.Direction;

/** Параметризованная команда движения: одна реализация для W/A/S/D. */
public final class MoveCommand implements GameCommand {
    private final Direction direction;
    public MoveCommand(Direction direction) { this.direction = Objects.requireNonNull(direction); }
    @Override public MoveResult execute(GameSession session) { return session.move(direction); }
}
