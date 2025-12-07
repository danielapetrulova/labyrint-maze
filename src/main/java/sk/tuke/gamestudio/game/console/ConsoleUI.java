package sk.tuke.gamestudio.game.console;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sk.tuke.gamestudio.entity.Score;
import sk.tuke.gamestudio.entity.Rating;
import sk.tuke.gamestudio.entity.Comment;
import sk.tuke.gamestudio.game.game.GameState;
import sk.tuke.gamestudio.game.game.Timer;
import sk.tuke.gamestudio.game.maze.Maze;
import sk.tuke.gamestudio.game.player.Direction;
import sk.tuke.gamestudio.game.player.Player;
import sk.tuke.gamestudio.service.ScoreService;
import sk.tuke.gamestudio.service.RatingService;
import sk.tuke.gamestudio.service.CommentService;

import java.util.Date;
import java.util.List;
import java.util.Scanner;

@Component
public class ConsoleUI {
    private Maze maze;
    private Player player;
    private GameState gameState;
    private final ScoreService scoreService;
    private final RatingService ratingService;
    private final CommentService commentService;
    private final Scanner scanner;
    private final Timer timer;

    @Autowired
    public ConsoleUI(Maze maze, ScoreService scoreService, RatingService ratingService, CommentService commentService) {
        this.maze = maze;
        this.player = new Player(maze);
        this.gameState = GameState.RUNNING;
        this.scoreService = scoreService;
        this.ratingService = ratingService;
        this.commentService = commentService;
        this.scanner = new Scanner(System.in);
        this.timer = new Timer();
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public void start() {
        boolean continueMenu = true;
        while (continueMenu) {
            System.out.println("🎮 Hlavné menu:");
            System.out.println("1. Začať hru");
            System.out.println("2. Pozrieť rebríček hráčov");
            System.out.println("3. Pozrieť komentáre");
            System.out.println("4. Priemerné hodnotenie");
            System.out.print("Tvoja voľba: ");

            int choice = -1;
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
            }

            switch (choice) {
                case 1:
                    startGame();
                    continueMenu = false;
                    break;
                case 2:
                    showLeaderboard();
                    break;
                case 3:
                    showComments();
                    break;
                case 4:
                    showAverageRating();
                    break;
                default:
                    System.out.println("Neplatná voľba. Ukončujem.");
                    System.exit(0);
            }
        }
    }

    public void startGame() {
        System.out.print("Zadaj tvoje meno: ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Neznámy hráč";
        }

        int level = 1;

        while (true) {
            int mazeWidth = 15 + (level - 1) * 5 + (int)(Math.random() * 6);
            int mazeHeight = 20 + (level - 1) * 5 + (int)(Math.random() * 6);
            int timeLimit = 60 + (level - 1) * 25;

            maze = new Maze(mazeWidth, mazeHeight);
            player = new Player(maze);
            gameState = GameState.RUNNING;
            timer.reset();
            timer.setTimeLimit(timeLimit);
            timer.start();

            System.out.println("\n🎯 LEVEL " + level + " ZAČÍNA!");
            playLevel(playerName);

            if (gameState == GameState.WON) {
                System.out.println("🎉 Gratulujem! Vyhral si level " + level + "!");
                level++;
                if (level > 10) {
                    System.out.println("🎉 Prešiel si všetky levely! Hra končí.");
                    break;
                }
            } else {
                break; // prehral alebo ukončil
            }
        }
    }

    private void playLevel(String playerName) {
        while (gameState == GameState.RUNNING) {
            System.out.println("⌛ Čas: " + timer.getElapsedTime() + " sekúnd");
            if (timer.isTimeUp()) {
                System.out.println("⏰ Čas vypršal! Hra skončila.");
                setGameState(GameState.LOST);
                endGame(playerName);
                break;
            }

            maze.printMaze(player.getX(), player.getY());
            System.out.println("Použi WASD na pohyb (Q pre ukončenie): ");
            String input = scanner.nextLine().toLowerCase().trim();

            if (input.isEmpty()) continue;
            char command = input.charAt(0);

            switch (command) {
                case 'w': if (player.move(Direction.UP, this)) player.incrementStepCount(); break;
                case 's': if (player.move(Direction.DOWN, this)) player.incrementStepCount(); break;
                case 'a': if (player.move(Direction.LEFT, this)) player.incrementStepCount(); break;
                case 'd': if (player.move(Direction.RIGHT, this)) player.incrementStepCount(); break;
                case 'q':
                    System.out.println("Game over!");
                    setGameState(GameState.LOST);
                    showPostGameMenu();
                    break;
                default:
                    System.out.println("Neplatný vstup! Použi W, A, S, D.");
            }

            if (gameState == GameState.WON) {
                endGame(playerName);
                break;
            }
        }
    }

    private void endGame(String playerName) {
        int score = 0;
        if (gameState == GameState.WON) {
            score = calculateScore(player.getStepCount(), player.getElapsedTime());
        }
        System.out.println("Tvoje skóre: " + score + " bodov");

        Score newScore = new Score(playerName, "Labyrint", score, new Date());
        scoreService.addScore(newScore);

        System.out.print("\n⭐ Ako sa ti páčila hra? (1-5): ");
        int ratingValue = -1;
        while (true) {
            try {
                ratingValue = Integer.parseInt(scanner.nextLine());
                if (ratingValue < 1 || ratingValue > 5) throw new NumberFormatException();
                break;
            } catch (NumberFormatException e) {
                System.out.print("⚠️ Zadaj číslo od 1 do 5: ");
            }
        }

        Rating rating = new Rating("Labyrint", playerName, ratingValue, new Date());
        ratingService.setRating(rating);

        System.out.print("\n📝 Zanechaj komentár (max. 250 znakov, zadaj 'x' pre preskočenie): ");
        String commentText = scanner.nextLine().trim();
        if (!commentText.equalsIgnoreCase("x")) {
            if (commentText.length() > 250) {
                System.out.println("⚠️ Komentár je príliš dlhý. Max. počet znakov je 250.");
                commentText = commentText.substring(0, 250);
            }
            Comment comment = new Comment("Labyrint", playerName, commentText, new Date());
            commentService.addComment(comment);
        }

        // Call the post-game menu to show options like retry, leaderboard, etc.
        showPostGameMenu();
    }

    private void showPostGameMenu() {
        boolean continueMenu = true;
        while (continueMenu) {
            System.out.println("\nVyber si jednu z možností:");
            System.out.println("1. Opakovať hru");
            System.out.println("2. Pozrieť rebríček hráčov");
            System.out.println("3. Pozrieť komentáre");
            System.out.println("4. Priemerné skóre hry");
            System.out.println("5. Ukončiť hru");
            System.out.print("Tvoja voľba: ");

            int choice;
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();
            } else {
                choice = 5;
                scanner.nextLine();
            }

            switch (choice) {
                case 1:
                    resetGame();
                    continueMenu = false;
                    break;
                case 2:
                    showLeaderboard();
                    break;
                case 3:
                    showComments();
                    break;
                case 4:
                    showAverageScore();
                    break;
                case 5:
                    System.out.println("Hra sa ukončila. Ďakujeme!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Neplatná voľba. Hra končí.");
                    continueMenu = false;
                    break;
            }
        }
    }

    private void resetGame() {
        maze = new Maze(maze.getWidth(), maze.getHeight());
        player = new Player(maze);
        gameState = GameState.RUNNING;
        start();
    }

    private void showLeaderboard() {
        System.out.println("\n🌟 Rebríček najlepších hráčov pre všetky hry:");

        List<Score> scores = scoreService.getTopScores();

        if (scores.isEmpty()) {
            System.out.println("Žiadne skóre v databáze.");
            return;
        }

        System.out.printf("%-4s %-15s %-15s %-10s\n", "Poradie", "Hra", "Hráč", "Skóre");
        System.out.println("---------------------------------------------");

        int rank = 1;
        for (Score score : scores) {
            String playerName = score.getPlayer();
            String gameName = score.getGame();
            int scorePoints = score.getPoints();

            System.out.printf("%-4d %-15s %-15s %-10d\n", rank++, playerName, gameName, scorePoints);
        }
    }


    private void showComments() {
        System.out.println("\n📝 Komentáre:");
        int commentNumber = 1;
        for (Comment comment : commentService.getComments("Labyrint")) {
            System.out.println(commentNumber++ + ". " + comment.getComment());
        }
    }


    private void showAverageRating() {
        double avg = ratingService.getAverageRating("MazeGame");
        System.out.printf("⭐ Priemerné hodnotenie: %.2f/5%n", avg);
    }

    private void showAverageScore() {
        int avgRating = ratingService.getAverageRating("Labyrint");
        System.out.println("\n📊 Priemerné skóre hry: " + avgRating + "⭐");
    }

    private int calculateScore(int stepCount, long elapsedTime) {
        if (stepCount <= 0 || elapsedTime <= 0) {
            return 0;
        }

        double score = ((double) stepCount / elapsedTime) * 1000;
        return (int) Math.max(0, score);
    }

}
