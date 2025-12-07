package sk.tuke.gamestudio.game.maze;

import java.util.*;

public class Maze {

    private Tile[][] grid;
    private int width, height;

    // Konstruktor pre inicializáciu bludiska s požiadavkou na šírku a výšku
    public Maze(int width, int height) {
        if (width < 10 || height < 10) {
            System.out.println("Chyba: Bludisko musí mať minimálne rozmery 10x10.");
            this.grid = null;
            return;
        }

        this.width = width;
        this.height = height;
        this.grid = new Tile[width][height];

        generate();
        placeEnd();
        ensureBottomWall();
    }


    public boolean isValid() {
        return grid != null;
    }


    private void generate() {
        if (!isValid()) return;
        Random rand = new Random();


        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                grid[i][j] = new Tile(TileType.WALL);
            }
        }

        int startX = rand.nextInt(width - 2) + 1;
        int startY = rand.nextInt(height - 2) + 1;
        generatePath(startX, startY, rand);

        if (width % 2 == 0) {
            addExtraPaths();
        }
        if (height % 2 == 0) {
            addExtraPaths();
        }
    }


    private void generatePath(int x, int y, Random rand) {
        if (!isValid()) return;
        grid[x][y] = new Tile(TileType.PATH);

        List<int[]> directions = Arrays.asList(
                new int[]{0, -2}, new int[]{0, 2}, new int[]{-2, 0}, new int[]{2, 0}
        );
        Collections.shuffle(directions, rand);

        for (int[] dir : directions) {
            int newX = x + dir[0];
            int newY = y + dir[1];

            // Overenie, či je cesta platná
            if (newX > 0 && newX < width - 1 && newY > 0 && newY < height - 1 && grid[newX][newY].getType() == TileType.WALL) {
                grid[x + dir[0] / 2][y + dir[1] / 2] = new Tile(TileType.PATH);
                generatePath(newX, newY, rand);
            }
        }
    }

    // Pridanie extra ciest
    private void addExtraPaths() {
        if (!isValid()) return;
        Random rand = new Random();
        for (int i = 1; i < width - 1; i += 2) {
            for (int j = 1; j < height - 1; j += 2) {
                if (rand.nextInt(100) < 50) {
                    grid[i][j] = new Tile(TileType.PATH);
                }
            }
        }
    }

    // Miesto konca bludiska
    private void placeEnd() {
        if (!isValid()) return;
        Random rand = new Random();
        List<int[]> pathTiles = new ArrayList<>();

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (grid[i][j].getType() == TileType.PATH) {
                    pathTiles.add(new int[]{i, j});
                }
            }
        }

        if (!pathTiles.isEmpty()) {
            int[] end = pathTiles.get(rand.nextInt(pathTiles.size()));
            grid[end[0]][end[1]] = new Tile(TileType.END);
        }
    }

    // Zabezpečenie spodnej steny
    private void ensureBottomWall() {
        if (!isValid()) return;
        for (int x = 0; x < width; x++) {
            grid[x][height - 1] = new Tile(TileType.WALL);
        }
    }

    // Vytlačenie bludiska
    public void printMaze(int playerX, int playerY) {
        if (!isValid()) {
            System.out.println("Bludisko nebolo vytvorené.");
            return;
        }

        // Vytlačenie bludiska na obrazovku
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (x == playerX && y == playerY) {
                    System.out.print("P ");
                } else if (grid[x][y].getType() == TileType.END) {
                    System.out.print("E ");
                } else {
                    System.out.print(grid[x][y].isWall() ? "# " : "  ");
                }
            }
            System.out.println();
        }
    }

    // Overenie, či je daná bunka cesta
    public boolean isPath(int x, int y) {
        if (!isValid()) return false;
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        return grid[x][y].getType() == TileType.PATH;
    }

    // Getter pre šírku
    public int getWidth() {
        return width;
    }

    // Getter pre výšku
    public int getHeight() {
        return height;
    }

    // Nastavenie typu bunky v daných súradniciach
    public void setTile(int x, int y, TileType type) {
        if (!isValid()) return;
        if (x >= 0 && x < width && y >= 0 && y < height) {
            grid[x][y] = new Tile(type);
        }
    }

    // Získanie bunky na daných súradniciach
    public Tile getTile(int x, int y) {
        if (!isValid()) return null;
        return grid[x][y];
    }

    // Kontrola, či existuje platná cesta
    public boolean hasValidPath() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (grid[x][y].getType() == TileType.PATH) {
                    return true;
                }
            }
        }
        return false;
    }
}
