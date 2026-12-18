package ru.mirea.solopov.maze.solver;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Objects;
import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;

/** Поиск в ширину (BFS); находит кратчайший путь по числу перемещений. */
public final class BreadthFirstPathFinder implements PathFinder {
    @Override public String name() { return "BFS (поиск в ширину)"; }

    @Override
    public List<Position> findPath(Maze maze, java.util.function.Consumer<Position> onVisit) {
        Objects.requireNonNull(maze);
        Queue<Position> queue = new ArrayDeque<>();
        Map<Position, Position> previous = new HashMap<>();
        Position start = maze.entrance();
        Position finish = maze.exit();
        queue.add(start);
        previous.put(start, null);
        while (!queue.isEmpty()) {
            Position current = queue.remove();
            onVisit.accept(current);
            if (current.equals(finish)) break;
            for (Position neighbor : maze.neighbors(current)) {
                if (!previous.containsKey(neighbor)) {
                    previous.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        if (!previous.containsKey(finish)) return List.of();
        List<Position> path = new ArrayList<>();
        for (Position step = finish; step != null; step = previous.get(step)) path.add(step);
        Collections.reverse(path);
        return List.copyOf(path);
    }
}
