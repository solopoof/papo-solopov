package ru.mirea.solopov.maze.generation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import ru.mirea.solopov.maze.model.Direction;
import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;

/** DFS со стеком: все клетки посещены, циклов нет, между клетками единственный путь. */
public final class DepthFirstMazeGenerator implements MazeGenerator {
    @Override
    public Maze generate(int width, int height, Random random) {
        Objects.requireNonNull(random, "Источник случайных чисел обязателен");
        Maze maze = new Maze(width, height);
        boolean[][] visited = new boolean[height][width];
        ArrayDeque<Position> stack = new ArrayDeque<>();
        Position current = new Position(0, 0);
        visited[0][0] = true;
        stack.push(current);

        while (!stack.isEmpty()) {
            current = stack.peek();
            List<Direction> choices = new ArrayList<>(List.of(Direction.values()));
            Collections.shuffle(choices, random);
            Direction selected = null;
            for (Direction direction : choices) {
                Position next = current.move(direction);
                if (maze.contains(next) && !visited[next.y()][next.x()]) {
                    selected = direction;
                    break;
                }
            }
            if (selected == null) {
                stack.pop();
            } else {
                maze.carve(current, selected);
                Position next = current.move(selected);
                visited[next.y()][next.x()] = true;
                stack.push(next);
            }
        }
        return maze;
    }
}
