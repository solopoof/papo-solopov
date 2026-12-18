package ru.mirea.solopov.maze.verification;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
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

/** Проверки без сторонних библиотек; запуск: java -jar ... --self-test. */
public final class SelfTest {
    private int checks;

    public static void run() {
        SelfTest test = new SelfTest();
        test.verify();
        System.out.println("SELF-TEST OK: " + test.checks + " проверок успешно.");
    }

    private void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    private void verify() {
        DepthFirstMazeGenerator generator = new DepthFirstMazeGenerator();
        BreadthFirstPathFinder bfs = new BreadthFirstPathFinder();
        DepthFirstPathFinder dfs = new DepthFirstPathFinder();
        Random seed = new Random(2026);
        for (int trial = 0; trial < 50; trial++) {
            int w = 2 + seed.nextInt(15);
            int h = 2 + seed.nextInt(15);
            Maze maze = generator.generate(w, h, new Random(seed.nextLong()));
            check(maze.width() == w && maze.height() == h, "Неверные размеры");
            check(maze.internalPassageCount() == w * h - 1, "Идеальный лабиринт должен иметь n-1 проходов");
            Set<Position> reachable = new HashSet<>();
            ArrayDeque<Position> queue = new ArrayDeque<>();
            queue.add(new Position(0, 0));
            reachable.add(new Position(0, 0));
            while (!queue.isEmpty()) {
                Position current = queue.remove();
                for (Position next : maze.neighbors(current)) {
                    if (maze.contains(next) && reachable.add(next)) queue.add(next);
                }
            }
            check(reachable.size() == w * h, "Не все клетки доступны");
            List<Position> path = bfs.findPath(maze);
            check(!path.isEmpty() && path.get(0).equals(maze.entrance())
                    && path.get(path.size() - 1).equals(maze.exit()), "Ошибочные концы пути");
            for (int i = 1; i < path.size(); i++) {
                Position a = path.get(i - 1);
                Position b = path.get(i);
                boolean allowed = false;
                for (Direction direction : Direction.values()) {
                    if (a.move(direction).equals(b) && maze.canMove(a, direction)) allowed = true;
                }
                check(allowed, "Путь пересекает стену");
            }
            check(path.equals(dfs.findPath(maze)), "У идеального лабиринта маршрут должен быть единственным");
            String rendered = new MazeRenderer().render(maze, path, null);
            String[] lines = rendered.split("\\R");
            check(lines.length == 2 * h + 1, "Неверное число строк консольной сетки");
            for (String line : lines) check(line.length() == 2 * w + 1, "Нарушено выравнивание сетки");
            check(rendered.charAt(0) == '#', "Внешняя стена разрушена");
            check(maze.neighbors(maze.entrance()).size() == 1 &&
                    maze.neighbors(maze.exit()).size() == 1, "Внешние отверстия неверны");
        }
        Maze maze = generator.generate(2, 3, new Random(10));
        GameSession session = new GameSession(maze);
        check(session.player().equals(maze.entrance()) && session.steps() == 0, "Старт игры неверен");
        check(!session.move(Direction.UP).moved() && session.steps() == 0, "Неверный ход увеличил счётчик");
        check(new CommandRegistry().resolve("d").isPresent(), "Нижний регистр не распознан");
        check(new CommandRegistry().resolve("???").isEmpty(), "Неизвестная команда принята");
        List<Position> path = bfs.findPath(maze);
        for (int i = 1; i < path.size(); i++) {
            Position a = path.get(i - 1);
            Position b = path.get(i);
            for (Direction d : Direction.values()) {
                if (a.move(d).equals(b)) { check(session.move(d).moved(), "Ожидаемый переход заблокирован"); break; }
            }
        }
        check(session.status() == GameStatus.WON && session.steps() == path.size() - 1,
                "Победа или шаги зафиксированы неверно");
        check(!session.move(Direction.LEFT).moved(), "Ход после победы запрещён");
        GameSession replay = new GameSession(maze);
        check(replay.steps() == 0 && replay.player().equals(maze.entrance()), "Повторная попытка не сброшена");
        replay.quit();
        check(replay.status() == GameStatus.QUIT, "Команда выхода не действует");
        try {
            generator.generate(1, 3, new Random());
            check(false, "Размер 1 принят");
        } catch (IllegalArgumentException expected) { check(true, "Размер отклонён"); }
    }
}
