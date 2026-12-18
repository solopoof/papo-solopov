package ru.mirea.solopov.maze.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Идеальный прямоугольный лабиринт: 4 направления проходов у каждой клетки. */
public final class Maze {
    private final int width;
    private final int height;
    private final boolean[][][] passages;
    private final Position entrance;
    private final Position exit;

    public Maze(int width, int height) {
        if (width < 2 || height < 2) {
            throw new IllegalArgumentException("Ширина и высота должны быть не меньше 2");
        }
        if ((long) width * height > 100_000) {
            throw new IllegalArgumentException("Учебная версия поддерживает не более 100 000 клеток");
        }
        this.width = width;
        this.height = height;
        this.passages = new boolean[height][width][4];
        this.entrance = new Position(-1, 0);
        this.exit = new Position(width, height - 1);
    }

    public int width() { return width; }
    public int height() { return height; }
    public Position entrance() { return entrance; }
    public Position exit() { return exit; }

    public boolean contains(Position position) {
        return position != null && position.x() >= 0 && position.x() < width
                && position.y() >= 0 && position.y() < height;
    }

    /** Открывает проход между соседними внутренними клетками симметрично. */
    public void carve(Position from, Direction direction) {
        Objects.requireNonNull(from);
        Objects.requireNonNull(direction);
        Position to = from.move(direction);
        if (!contains(from) || !contains(to)) {
            throw new IllegalArgumentException("Проход можно открыть только между соседними клетками");
        }
        passages[from.y()][from.x()][direction.ordinal()] = true;
        passages[to.y()][to.x()][direction.opposite().ordinal()] = true;
    }

    public boolean canMove(Position from, Direction direction) {
        if (from == null || direction == null) return false;
        if (from.equals(entrance)) return direction == Direction.RIGHT;
        if (from.equals(exit)) return direction == Direction.LEFT;
        if (!contains(from)) return false;
        Position to = from.move(direction);
        if (to.equals(entrance)) return from.x() == 0 && from.y() == 0 && direction == Direction.LEFT;
        if (to.equals(exit)) return from.x() == width - 1 && from.y() == height - 1
                && direction == Direction.RIGHT;
        return contains(to) && passages[from.y()][from.x()][direction.ordinal()];
    }

    public List<Position> neighbors(Position from) {
        List<Position> next = new ArrayList<>(4);
        for (Direction direction : Direction.values()) {
            if (canMove(from, direction)) next.add(from.move(direction));
        }
        return next;
    }

    public int internalPassageCount() {
        int count = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position position = new Position(x, y);
                if (canMove(position, Direction.RIGHT) && x < width - 1) count++;
                if (canMove(position, Direction.DOWN) && y < height - 1) count++;
            }
        }
        return count;
    }
}
