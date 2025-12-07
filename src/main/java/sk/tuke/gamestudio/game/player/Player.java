package sk.tuke.gamestudio.game.player;

import sk.tuke.gamestudio.game.game.GameState;
import sk.tuke.gamestudio.game.game.Timer;
import sk.tuke.gamestudio.game.maze.Maze;
import sk.tuke.gamestudio.game.maze.TileType;
import sk.tuke.gamestudio.game.console.ConsoleUI;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Player {
    private int x, y;
    private Maze maze;
    private GameState gameState;
    private Timer timer;
    private int stepCount;

    public void incrementStepCount() {
        this.stepCount++;
    }


    public Player(Maze maze) {
        this.maze = maze;
        this.gameState = GameState.RUNNING;
        this.timer = new Timer();
        this.stepCount = 0;
        spawnRandomly();
        timer.start();
    }

    private void spawnRandomly() {
        List<int[]> pathTiles = new ArrayList<>();
        Random rand = new Random();

        for (int i = 0; i < maze.getWidth(); i++) {
            for (int j = 0; j < maze.getHeight(); j++) {
                if (maze.getTile(i, j).getType() == TileType.PATH) {
                    pathTiles.add(new int[]{i, j});
                }
            }
        }

        if (!pathTiles.isEmpty()) {
            int[] spawn = pathTiles.get(rand.nextInt(pathTiles.size()));
            this.x = spawn[0];
            this.y = spawn[1];
        } else {
            System.out.println("Chyba: Nie sú dostupné žiadne cesty pre hráča!");
        }
    }

    public boolean move(Direction direction, ConsoleUI game) {
        int newX = x, newY = y;

        switch (direction) {
            case UP:    newY--; break;
            case DOWN:  newY++; break;
            case LEFT:  newX--; break;
            case RIGHT: newX++; break;
        }

        if (maze.isPath(newX, newY)) {
            x = newX;
            y = newY;
            stepCount++;
            return true;
        } else if (maze.getTile(newX, newY).getType() == TileType.END) {
            x = newX;
            y = newY;
            timer.stop();
            game.setGameState(GameState.WON);
            printTimeTaken();
            return true;
        } else {
            System.out.println("Pohyb nemožný!");
            return false;
        }
    }

    public void quitGame(ConsoleUI game) {
        timer.stop();
        game.setGameState(GameState.LOST);
        printTimeTaken();
    }
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }


    public void printTimeTaken() {
        System.out.println("⌛ Čas na dokončenie: " + timer.getElapsedTime() + " sekúnd.");
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }

    public long getElapsedTime() {
        return timer.getElapsedTime();
    }

    public int getStepCount() {
        return stepCount;
    }


}
