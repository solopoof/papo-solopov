package ru.mirea.solopov.maze;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.mirea.solopov.maze.model.*;
import ru.mirea.solopov.maze.game.*;
import ru.mirea.solopov.maze.command.*;
import ru.mirea.solopov.maze.generation.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class ModelAndGameTest {
    @ParameterizedTest @ValueSource(ints={0,1,2,3,4,5,6})
    void model(int n) {
        Maze m=new Maze(n+2,n+3); Position a=new Position(n,0); Position b=a.move(Direction.RIGHT);
        assertEquals(n+2,m.width()); assertEquals(n+3,m.height());
        assertEquals(new Position(-1,0),m.entrance()); assertEquals(new Position(n+2,n+2),m.exit());
        assertTrue(m.contains(a)); assertFalse(m.contains(m.entrance()));
        assertFalse(m.canMove(a,Direction.RIGHT)); m.carve(a,Direction.RIGHT);
        assertTrue(m.canMove(a,Direction.RIGHT)); assertTrue(m.canMove(b,Direction.LEFT));
        assertTrue(m.neighbors(a).contains(b)); assertEquals(1,m.internalPassageCount());
        for(Direction d:Direction.values()) { assertEquals(a,a.move(d).move(d.opposite())); assertEquals(d,d.opposite().opposite()); }
    }
    @ParameterizedTest @ValueSource(ints={0,1,2,3,4,5,6})
    void game(int n) {
        Maze m=new DepthFirstMazeGenerator().generate(n+2,3,new Random(n)); GameSession g=new GameSession(m);
        assertSame(m,g.maze()); assertEquals(GameStatus.ACTIVE,g.status()); assertEquals(m.entrance(),g.player());
        assertFalse(g.move(Direction.UP).moved()); assertEquals(0,g.steps());
        MoveResult r=new MoveCommand(Direction.RIGHT).execute(g); assertTrue(r.moved()); assertFalse(r.message().isEmpty());
        assertEquals(1,g.steps()); assertEquals(new Position(0,0),g.player());
        assertFalse(new QuitCommand().execute(g).moved()); assertEquals(GameStatus.QUIT,g.status());
        g.quit(); assertFalse(g.move(Direction.LEFT).moved()); assertEquals(1,g.steps());
    }
    @ParameterizedTest @ValueSource(strings={"w","A"," s ","D","q","invalid",""})
    void commands(String input) { assertEquals(!input.isBlank()&&!input.equals("invalid"),new CommandRegistry().resolve(input).isPresent()); }
    @ParameterizedTest @ValueSource(ints={-3,-2,-1,0,1,400,100001})
    void invalidDimensions(int n) { assertThrows(IllegalArgumentException.class,()->new Maze(n,400)); }
}
