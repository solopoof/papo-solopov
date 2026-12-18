package ru.mirea.solopov.maze.command;

import ru.mirea.solopov.maze.game.GameSession;
import ru.mirea.solopov.maze.game.MoveResult;

public final class QuitCommand implements GameCommand {
    @Override public MoveResult execute(GameSession session) {
        session.quit();
        return new MoveResult(false, "Попытка завершена. Возвращаемся в главное меню.");
    }
}
