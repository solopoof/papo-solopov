package ru.mirea.solopov.maze.model;

/** Координаты логической клетки; специальные позиции отмечают внешние вход и выход. */
public record Position(int x, int y) {
    public Position move(Direction direction) {
        return new Position(x + direction.dx(), y + direction.dy());
    }
}
