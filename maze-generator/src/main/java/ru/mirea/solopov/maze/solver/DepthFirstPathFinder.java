package ru.mirea.solopov.maze.solver;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;

/** Альтернативная Strategy — DFS для сравнения; в идеальном лабиринте маршрут единственный. */
public final class DepthFirstPathFinder implements PathFinder {
    @Override public String name() { return "DFS (поиск в глубину)"; }

    @Override
    public List<Position> findPath(Maze maze, java.util.function.Consumer<Position> onVisit) {
        Objects.requireNonNull(maze);
        ArrayDeque<Position> stack = new ArrayDeque<>();
        Map<Position, Position> previous = new HashMap<>();
        Position start = maze.entrance();
        Position finish = maze.exit();
        stack.push(start);
        previous.put(start, null);
        while (!stack.isEmpty()) {
            Position current = stack.pop();
            onVisit.accept(current);
            if (current.equals(finish)) break;
            for (Position neighbor : maze.neighbors(current)) {
                if (!previous.containsKey(neighbor)) {
                    previous.put(neighbor, current);
                    stack.push(neighbor);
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
