package ru.mirea.solopov.maze.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Scanner;
import ru.mirea.solopov.maze.command.CommandRegistry;
import ru.mirea.solopov.maze.command.GameCommand;
import ru.mirea.solopov.maze.game.GameSession;
import ru.mirea.solopov.maze.game.GameStatus;
import ru.mirea.solopov.maze.game.MoveResult;
import ru.mirea.solopov.maze.generation.MazeGenerator;
import ru.mirea.solopov.maze.model.Maze;
import ru.mirea.solopov.maze.model.Position;
import ru.mirea.solopov.maze.solver.PathFindingService;
import ru.mirea.solopov.maze.solver.DepthFirstPathFinder;
import ru.mirea.solopov.maze.solver.BreadthFirstPathFinder;

/** Консольное меню, разделённое с генератором, поиском и правилами игры. */
public final class ConsoleApplication {
    private final Scanner input;
    private final PrintStream output;
    private final MazeGenerator generator;
    private final PathFindingService solver;
    private final MazeRenderer renderer;
    private final CommandRegistry commands;
    private final Random random;
    private Maze currentMaze;
    private final int delay;

    public ConsoleApplication(InputStream input, PrintStream output, MazeGenerator generator,
                              PathFindingService solver, Random random) {
        this(input, output, generator, solver, random, 80);
    }

    public ConsoleApplication(InputStream input, PrintStream output, MazeGenerator generator,
                              PathFindingService solver, Random random, int delay) {
        this.delay = delay;
        this.input = new Scanner(Objects.requireNonNull(input), StandardCharsets.UTF_8);
        this.output = Objects.requireNonNull(output);
        this.generator = Objects.requireNonNull(generator);
        this.solver = Objects.requireNonNull(solver);
        this.random = Objects.requireNonNull(random);
        this.renderer = new MazeRenderer();
        this.commands = new CommandRegistry();
    }

    public void run() {
        output.println("=== Генератор лабиринтов и поиск пути ===");
        while (true) {
            output.println("\n1. Создать лабиринт\n2. Показать лабиринт\n3. Играть"
                    + "\n4. Показать решение\n5. Справка\n6. Завершить работу");
            output.print("Выберите пункт: ");
            if (!input.hasNextLine()) return;
            String command = input.nextLine().trim();
            switch (command) {
                case "1" -> create();
                case "2" -> show();
                case "3" -> play();
                case "4" -> solve();
                case "5" -> help();
                case "6" -> { output.println("До свидания!"); return; }
                default -> output.println("Неизвестная команда. Введите число от 1 до 6.");
            }
        }
    }

    private Integer readDimension(String prompt) {
        while (true) {
            output.print(prompt);
            if (!input.hasNextLine()) return null;
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value >= 2) return value;
                output.println("Размер должен быть не меньше 2. Повторите ввод.");
            } catch (NumberFormatException exception) {
                output.println("Нужно ввести целое число. Повторите ввод.");
            }
        }
    }

    private void create() {
        Integer width = readDimension("Ширина в клетках (от 2): ");
        if (width == null) return;
        Integer height = readDimension("Высота в клетках (от 2): ");
        if (height == null) return;
        try {
            Maze generated = generator.generate(width, height, random);
            currentMaze = generated;
            output.println("Создан лабиринт " + width + " x " + height + ".");
            output.print(renderer.render(currentMaze, null, null));
        } catch (IllegalArgumentException exception) {
            output.println("Не удалось создать лабиринт: " + exception.getMessage());
        }
    }

    private boolean requireMaze() {
        if (currentMaze == null) {
            output.println("Сначала создайте лабиринт через пункт 1.");
            return false;
        }
        return true;
    }

    private void show() {
        if (!requireMaze()) return;
        output.print(renderer.render(currentMaze, null, null));
    }

    private void solve() {
        if (!requireMaze()) return;
        while (true) {
            output.println("Выберите алгоритм поиска пути:\n1. DFS — поиск в глубину\n2. BFS — поиск в ширину");
            output.print("Ваш выбор: ");
            if (!input.hasNextLine()) return;
            String choice = input.nextLine().trim();
            if (choice.equals("1")) { solver.setAlgorithm(new DepthFirstPathFinder()); break; }
            if (choice.equals("2")) { solver.setAlgorithm(new BreadthFirstPathFinder()); break; }
            output.println("Введите 1 или 2.");
        }
        output.println("Алгоритм: " + solver.algorithmName());
        java.util.Set<Position> visited = new java.util.HashSet<>();
        List<Position> solution = solver.find(currentMaze, position -> {
            visited.add(position);
            // Для больших лабиринтов выводим только итог, чтобы не перегружать консоль.
            if ((long) currentMaze.width() * currentMaze.height() > 400) return;
            output.println("Шаг поиска: " + visited.size());
            output.print(renderer.render(currentMaze, null, position, visited));
            output.flush();
            if (delay > 0) {
                try { Thread.sleep(delay); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        });
        output.println("Посещено позиций: " + visited.size());
        if (solution.isEmpty()) { output.println("Путь не найден."); return; }
        output.println("Длина пути в перемещениях от отверстия входа до отверстия выхода: "
                + (solution.size() - 1));
        output.print(renderer.render(currentMaze, solution, null));
    }

    private void play() {
        if (!requireMaze()) return;
        GameSession session = new GameSession(currentMaze);
        output.println("Новая попытка. W — вверх, A — влево, S — вниз, D — вправо, Q — выход.");
        output.print(renderer.render(currentMaze, null, session.player()));
        while (session.status() == GameStatus.ACTIVE) {
            output.print("Ход: ");
            if (!input.hasNextLine()) return;
            String line = input.nextLine();
            GameCommand command = commands.resolve(line).orElse(null);
            if (command == null) {
                output.println("Неизвестная команда. Используйте W, A, S, D или Q.");
                continue;
            }
            MoveResult result = command.execute(session);
            output.println(result.message());
            if (session.status() != GameStatus.QUIT) {
                output.print(renderer.render(currentMaze, null, session.player()));
                output.println("Шагов: " + session.steps());
            }
        }
    }

    private void help() {
        output.println("1 — создать случайный идеальный лабиринт с указанными размерами (от 2x2).");
        output.println("2 — показать текущий лабиринт.");
        output.println("3 — играть: W/A/S/D + Enter; Q + Enter — в меню.");
        output.println("4 — выбрать DFS или BFS и показать этапы поиска и итоговый путь от S до E.");
        output.println("5 — эта справка; 6 — выход из приложения.");
        output.println("# — стена, пробел — проход, S — вход, E — выход, @ — игрок или текущая позиция поиска, . — посещённая клетка, * — решение.");
        output.println("Шаг учитывается только при разрешённом переходе; победа — при достижении E.");
    }
}
