package ru.mirea.solopov.maze;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import ru.mirea.solopov.maze.generation.*;
import ru.mirea.solopov.maze.solver.*;
import ru.mirea.solopov.maze.ui.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
class ConsoleIntegrationTest {
    private String run(String commands,PathFinder finder) {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        new ConsoleApplication(new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)),
            new PrintStream(bytes,true,StandardCharsets.UTF_8),new DepthFirstMazeGenerator(),
            new PathFindingService(finder),new Random(5),0).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }
    @ParameterizedTest @ValueSource(strings={"BFS","DFS"})
    void createAndSolve(String name) {
        String out=run("1\n3\n3\n4\n"+(name.equals("BFS")?"2":"1")+"\n6\n",name.equals("BFS")?new BreadthFirstPathFinder():new DepthFirstPathFinder());
        assertTrue(out.contains("Алгоритм: "+name)); assertTrue(out.contains("Шаг поиска:"));
        assertTrue(out.contains("Длина пути")); assertTrue(out.contains("*"));
    }
    @Test void switchAlgorithms(){String out=run("1\n2\n2\n4\n9\n1\n4\n2\n6\n",new BreadthFirstPathFinder()); assertTrue(out.contains("Введите 1 или 2.")); assertTrue(out.contains("Алгоритм: DFS")); assertTrue(out.contains("Алгоритм: BFS")); assertTrue(out.contains("До свидания!"));}
    @Test void invalidInput(){assertTrue(run("1\nx\n1\n2\n2\n6\n",new BreadthFirstPathFinder()).contains("Создан лабиринт 2 x 2"));}
    @Test void noMaze(){assertTrue(run("4\n6\n",new BreadthFirstPathFinder()).contains("Сначала создайте"));}
    @Test void playAndQuit(){assertTrue(run("1\n2\n2\n3\nD\nQ\n6\n",new BreadthFirstPathFinder()).contains("Шагов: 1"));}
    @Test void regenerate(){assertTrue(run("1\n2\n2\n1\n3\n4\n6\n",new BreadthFirstPathFinder()).contains("Создан лабиринт 3 x 4"));}
}
