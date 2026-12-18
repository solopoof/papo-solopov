package ru.mirea.solopov.maze.solver;

import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;
import java.util.List;

/** Strategy: разные способы найти путь, не меняя консольное приложение. */
public interface PathFinder {
    default List<Position> findPath(Maze maze) { return findPath(maze, position -> {}); }
    List<Position> findPath(Maze maze, java.util.function.Consumer<Position> onVisit);
    String name();
}
