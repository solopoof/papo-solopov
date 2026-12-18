package ru.mirea.solopov.maze.command;

import ru.mirea.solopov.maze.game.GameSession;
import ru.mirea.solopov.maze.game.MoveResult;

/** Command: действие пользователя инкапсулировано как объект. */
public interface GameCommand { MoveResult execute(GameSession session); }
