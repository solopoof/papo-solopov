package ru.mirea.solopov.maze.ui;

import java.util.List;
import java.util.Objects;
import ru.mirea.solopov.maze.model.Direction;
import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;

/** Консольная сетка из #, пробелов, S, E, @, *; сохранены строки и столбцы. */
public final class MazeRenderer {
    public String render(Maze maze, List<Position> solution, Position player) {
        return render(maze, solution, player, java.util.Set.of());
    }

    public String render(Maze maze, List<Position> solution, Position player, java.util.Set<Position> visited) {
        Objects.requireNonNull(maze);
        int rows = maze.height() * 2 + 1;
        int columns = maze.width() * 2 + 1;
        char[][] chars = new char[rows][columns];
        for (char[] line : chars) java.util.Arrays.fill(line, '#');
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                Position current = new Position(x, y);
                chars[2 * y + 1][2 * x + 1] = visited.contains(current) ? '.' : ' ';
                if (x < maze.width() - 1 && maze.canMove(current, Direction.RIGHT)) {
                    chars[2 * y + 1][2 * x + 2] = ' ';
                }
                if (y < maze.height() - 1 && maze.canMove(current, Direction.DOWN)) {
                    chars[2 * y + 2][2 * x + 1] = ' ';
                }
            }
        }
        chars[1][0] = 'S';
        chars[rows - 2][columns - 1] = 'E';
        if (solution != null) {
            for (Position step : solution) {
                if (maze.contains(step)) chars[2 * step.y() + 1][2 * step.x() + 1] = '*';
            }
            for (int i = 1; i < solution.size(); i++) {
                Position from = solution.get(i - 1);
                Position to = solution.get(i);
                if (maze.contains(from) && maze.contains(to)) {
                    chars[from.y() + to.y() + 1][from.x() + to.x() + 1] = '*';
                }
            }
        }
        if (player != null) {
            if (player.equals(maze.entrance())) chars[1][0] = '@';
            else if (player.equals(maze.exit())) chars[rows - 2][columns - 1] = '@';
            else if (maze.contains(player)) chars[2 * player.y() + 1][2 * player.x() + 1] = '@';
        }
        StringBuilder result = new StringBuilder(rows * (columns + 1));
        for (char[] line : chars) result.append(line).append(System.lineSeparator());
        return result.toString();
    }
}
