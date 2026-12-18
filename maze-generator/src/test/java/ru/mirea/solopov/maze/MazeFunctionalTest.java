package ru.mirea.solopov.maze;

import org.junit.jupiter.api.Test;
import ru.mirea.solopov.maze.command.CommandRegistry;
import ru.mirea.solopov.maze.game.GameSession;
import ru.mirea.solopov.maze.game.GameStatus;
import ru.mirea.solopov.maze.generation.DepthFirstMazeGenerator;
import ru.mirea.solopov.maze.model.Direction;
import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;
import ru.mirea.solopov.maze.solver.BreadthFirstPathFinder;
import ru.mirea.solopov.maze.solver.DepthFirstPathFinder;
import ru.mirea.solopov.maze.ui.MazeRenderer;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MazeFunctionalTest {
    private final DepthFirstMazeGenerator generator = new DepthFirstMazeGenerator();
    private final BreadthFirstPathFinder bfs = new BreadthFirstPathFinder();

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> generator.generate(1, 3, new Random()));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(3, 1, new Random()));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(400, 400, new Random()));
    }

    @Test
    void preservesRequestedDimensions() {
        for (int w = 2; w <= 6; w++) {
            for (int h = 2; h <= 6; h++) {
                Maze maze = generator.generate(w, h, new Random(w * 100L + h));
                assertEquals(w, maze.width());
                assertEquals(h, maze.height());
            }
        }
    }

    @Test
    void producesPerfectConnectedMazeWithoutCycles() {
        for (int seed = 0; seed < 25; seed++) {
            Maze maze = generator.generate(8, 9, new Random(seed));
            assertEquals(8 * 9 - 1, maze.internalPassageCount());
            Set<Position> visited = new HashSet<>();
            ArrayDeque<Position> queue = new ArrayDeque<>();
            queue.add(new Position(0, 0));
            visited.add(new Position(0, 0));
            while (!queue.isEmpty()) {
                for (Position next : maze.neighbors(queue.remove())) {
                    if (maze.contains(next) && visited.add(next)) queue.add(next);
                }
            }
            assertEquals(72, visited.size());
        }
    }

    @Test
    void bfsFindsValidPathFromEntranceToExit() {
        Maze maze = generator.generate(10, 6, new Random(15));
        List<Position> path = bfs.findPath(maze);
        assertEquals(maze.entrance(), path.get(0));
        assertEquals(maze.exit(), path.get(path.size() - 1));
        for (int i = 1; i < path.size(); i++) {
            Position before = path.get(i - 1);
            Position after = path.get(i);
            assertTrue(java.util.Arrays.stream(Direction.values())
                    .anyMatch(d -> before.move(d).equals(after) && maze.canMove(before, d)));
        }
    }

    @Test
    void bfsAndDfsReturnSameUniquePathInPerfectMaze() {
        Maze maze = generator.generate(13, 11, new Random(19));
        assertEquals(bfs.findPath(maze), new DepthFirstPathFinder().findPath(maze));
    }

    @Test
    void blockedMovementDoesNotIncrementSteps() {
        Maze maze = generator.generate(2, 3, new Random(1));
        GameSession session = new GameSession(maze);
        assertFalse(session.move(Direction.UP).moved());
        assertEquals(0, session.steps());
        assertEquals(maze.entrance(), session.player());
    }

    @Test
    void commandRegistryIsCaseInsensitive() {
        CommandRegistry registry = new CommandRegistry();
        for (String cmd : List.of("w", "A", "s", "D", "q")) assertTrue(registry.resolve(cmd).isPresent());
        assertTrue(registry.resolve("invalid").isEmpty());
    }

    @Test
    void completingPathMarksVictoryWithCorrectStepCount() {
        Maze maze = generator.generate(5, 5, new Random(40));
        GameSession session = new GameSession(maze);
        List<Position> path = bfs.findPath(maze);
        for (int i = 1; i < path.size(); i++) {
            Position a = path.get(i - 1), b = path.get(i);
            for (Direction d : Direction.values()) {
                if (a.move(d).equals(b)) { assertTrue(session.move(d).moved()); break; }
            }
        }
        assertEquals(GameStatus.WON, session.status());
        assertEquals(path.size() - 1, session.steps());
        assertFalse(session.move(Direction.LEFT).moved());
    }

    @Test
    void quitDoesNotMarkVictory() {
        GameSession session = new GameSession(generator.generate(2, 2, new Random(7)));
        session.quit();
        assertEquals(GameStatus.QUIT, session.status());
        assertEquals(0, session.steps());
    }

    @Test
    void asciiRendererUsesExpectedGridAndSymbols() {
        Maze maze = generator.generate(3, 2, new Random(3));
        String output = new MazeRenderer().render(maze, bfs.findPath(maze), null);
        String[] lines = output.split("\\R");
        assertEquals(5, lines.length);
        for (String row : lines) assertEquals(7, row.length());
        assertTrue(output.contains("S"));
        assertTrue(output.contains("E"));
        assertTrue(output.contains("*"));
        assertTrue(output.contains("#"));
    }
}
