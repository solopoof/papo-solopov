package ru.mirea.solopov.maze;

import java.util.Random;
import ru.mirea.solopov.maze.generation.DepthFirstMazeGenerator;
import ru.mirea.solopov.maze.solver.BreadthFirstPathFinder;
import ru.mirea.solopov.maze.solver.PathFinder;
import ru.mirea.solopov.maze.solver.PathFindingService;
import ru.mirea.solopov.maze.ui.ConsoleApplication;
import ru.mirea.solopov.maze.verification.SelfTest;


public final class App {
    private App() { }

    public static void main(String[] args) {
        for (String arg : args) {
            if ("--self-test".equals(arg)) {
                SelfTest.run();
                return;
            }
        }
        PathFinder strategy = new BreadthFirstPathFinder();
        ConsoleApplication app = new ConsoleApplication(
                System.in, new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8),
                new DepthFirstMazeGenerator(),
                new PathFindingService(strategy),
                new Random());
        app.run();
    }
}
