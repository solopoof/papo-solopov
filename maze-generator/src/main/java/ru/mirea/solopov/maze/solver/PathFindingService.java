package ru.mirea.solopov.maze.solver;

import java.util.List;
import java.util.Objects;
import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;

/** Контекст Strategy; алгоритм можно заменить во время работы. */
public final class PathFindingService {
    private PathFinder algorithm;
    public PathFindingService(PathFinder algorithm) {
        this.algorithm = Objects.requireNonNull(algorithm);
    }
    public void setAlgorithm(PathFinder algorithm) {
        this.algorithm = Objects.requireNonNull(algorithm);
    }
    public List<Position> find(Maze maze) { return algorithm.findPath(maze); }
    public List<Position> find(Maze maze, java.util.function.Consumer<Position> onVisit) {
        return algorithm.findPath(maze, onVisit);
    }
    public String algorithmName() { return algorithm.name(); }
}
