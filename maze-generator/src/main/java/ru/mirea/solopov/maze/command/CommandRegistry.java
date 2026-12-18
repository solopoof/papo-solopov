package ru.mirea.solopov.maze.command;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import ru.mirea.solopov.maze.model.Direction;

/** Реестр команд: ввод консоли не зависит от логики игры. */
public final class CommandRegistry {
    private final Map<String, GameCommand> commands = Map.of(
            "W", new MoveCommand(Direction.UP),
            "A", new MoveCommand(Direction.LEFT),
            "S", new MoveCommand(Direction.DOWN),
            "D", new MoveCommand(Direction.RIGHT),
            "Q", new QuitCommand());

    public Optional<GameCommand> resolve(String input) {
        if (input == null) return Optional.empty();
        return Optional.ofNullable(commands.get(input.trim().toUpperCase(Locale.ROOT)));
    }
}
