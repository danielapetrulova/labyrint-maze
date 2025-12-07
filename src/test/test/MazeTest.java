import sk.tuke.gamestudio.game.maze.Maze;
import sk.tuke.gamestudio.game.maze.TileType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedList;
import java.util.Queue;

class MazeTest {

    // 1.  Testuje neplatné hodnoty
    @Test
    void testInvalidMazeSize() {
        Maze maze = new Maze(0, 0);
        assertFalse(maze.isValid(), "Bludisko neexistuje!");
        System.out.println("✅ testInvalidMazeSize: OK!");
    }


     // 2  Testuje, či sa bludisko správne vygeneruje aj s cestami
    @Test
    void testMazeGeneration() {
        Maze maze = new Maze(11, 11);
        boolean hasPath = false;
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                if (maze.isPath(x, y)) {
                    hasPath = true;
                    break;
                }
            }
        }
        System.out.println("✅ testMazeGeneration: OK!");
    }

    //Testovanie či existuju prechodne testy
    @Test
    void testMazeHasPath() {
        Maze maze = new Maze(11, 11);
        assertTrue(maze.isValid(), "Bludisko sa nevytvorilo.");
        assertTrue(maze.hasValidPath(), "Test Failed: Bludisko neobsahuje žiadne priechodné cesty.");
        System.out.println("✅ testMazeHasPath: OK!");
    }





    //test 3 - existuje cieľ?
    @Test
    void testMazeHasEnd() {
        Maze maze = new Maze(11, 11);

        assertTrue(maze.isValid(), "❌ Bludisko by sa malo správne vytvoriť.");

        boolean foundEnd = false;
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                if (maze.getTile(x, y).getType() == TileType.END) {
                    foundEnd = true;
                    break;
                }
            }
        }

        assertTrue(foundEnd, "❌ Bludisko neobsahuje cieľ (E).");
        System.out.println("✅ testMazeHasEnd: OK!");
    }


    // 4. Existuje cesta k cielu?
    @Test
    void testPathExistsToEnd() {
        Maze maze = new Maze(11, 11);
        int endX = -1, endY = -1;
        boolean foundEnd = false;

        // Hľadáme cieľovú dlaždicu E
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                if (maze.getTile(x, y) != null && maze.getTile(x, y).getType() == TileType.END) {
                    endX = x;
                    endY = y;
                    foundEnd = true;
                    break;
                }
            }
        }


        assertTrue(foundEnd, "Bludisko nemá cieľ (E), test FAILED.");
        boolean pathExists = bfsPathExists(maze, endX, endY);

        if (!pathExists) {
            fail(" Test Failed");
        } else {
            System.out.println("✅ testPathExistsToEnd: OK!");
        }
    }



    private boolean bfsPathExists(Maze maze, int endX, int endY) {
        boolean[][] visited = new boolean[maze.getWidth()][maze.getHeight()];
        Queue<int[]> queue = new LinkedList<>();

        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                if (maze.getTile(x, y) != null && maze.getTile(x, y).getType() == TileType.PATH) {
                    queue.add(new int[]{x, y});
                    break;
                }
            }
        }

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int x = current[0], y = current[1];

            if (x == endX && y == endY) return true;
            if (visited[x][y] || !maze.isPath(x, y)) continue;

            visited[x][y] = true;

            queue.add(new int[]{x + 1, y});
            queue.add(new int[]{x - 1, y});
            queue.add(new int[]{x, y + 1});
            queue.add(new int[]{x, y - 1});
        }
        return false;
    }
}
