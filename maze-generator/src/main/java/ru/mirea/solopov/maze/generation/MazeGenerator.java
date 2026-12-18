package ru.mirea.solopov.maze.generation;

import ru.mirea.solopov.maze.model.Maze;
import java.util.Random;

/** Контракт генератора: основной алгоритм в проекте — итеративный DFS. */
public interface MazeGenerator {
    Maze generate(int width, int height, Random random);
}
