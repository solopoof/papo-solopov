package ru.mirea.solopov.maze;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.mirea.solopov.maze.model.*;
import ru.mirea.solopov.maze.generation.*;
import ru.mirea.solopov.maze.solver.*;
import ru.mirea.solopov.maze.ui.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class AlgorithmTest {
    @ParameterizedTest @ValueSource(ints={2,3,4,5,6,7,8})
    void generation(int n) {
        Maze m = new DepthFirstMazeGenerator().generate(n,n+1,new Random(n));
        assertEquals(n,m.width()); assertEquals(n+1,m.height());
        assertEquals(n*(n+1)-1,m.internalPassageCount());
    }
    @ParameterizedTest @ValueSource(ints={0,1,2,3,4,5,6})
    void bfs(int seed) { verify(new BreadthFirstPathFinder(),seed); }
    @ParameterizedTest @ValueSource(ints={0,1,2,3,4,5,6})
    void dfs(int seed) { verify(new DepthFirstPathFinder(),seed); }
    private void verify(PathFinder finder,int seed) {
        Maze m = new DepthFirstMazeGenerator().generate(4,5,new Random(seed));
        List<Position> visits = new ArrayList<>();
        PathFindingService service = new PathFindingService(finder);
        List<Position> path = service.find(m,visits::add);
        assertEquals(m.entrance(),visits.get(0));
        assertEquals(m.exit(),visits.get(visits.size()-1));
        assertEquals(visits.size(),new HashSet<>(visits).size());
        assertEquals(service.find(m),path);
        assertEquals(finder.name(),service.algorithmName());
        assertEquals(m.entrance(),path.get(0)); assertEquals(m.exit(),path.get(path.size()-1));
        for(int i=1;i<path.size();i++) assertTrue(m.neighbors(path.get(i-1)).contains(path.get(i)));
        String frame = new MazeRenderer().render(m,null,new Position(1,0),Set.of(new Position(0,0)));
        assertTrue(frame.contains(".")); assertTrue(frame.contains("@"));
        assertTrue(new MazeRenderer().render(m,path,null).contains("*"));
    }
}
