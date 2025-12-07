package sk.tuke.gamestudio.game.maze.webui;

import sk.tuke.gamestudio.entity.Comment;
import sk.tuke.gamestudio.entity.Score;
import sk.tuke.gamestudio.entity.User;
import sk.tuke.gamestudio.game.game.GameState;
import sk.tuke.gamestudio.game.game.Timer;
import sk.tuke.gamestudio.game.maze.Maze;
import sk.tuke.gamestudio.game.maze.TileType;
import sk.tuke.gamestudio.game.player.Direction;
import sk.tuke.gamestudio.game.player.Player;
import sk.tuke.gamestudio.service.CommentService;
import sk.tuke.gamestudio.service.RatingService;
import sk.tuke.gamestudio.service.ScoreService;

import java.util.*;
import java.util.stream.Collectors;

public class MazeWebUI {
    private Maze maze;
    private Player player;
    private Timer timer;
    private GameState gameState = GameState.RUNNING;

    private boolean gameStarted = false;
    private String playerName = null;
    private int level = 1;

    private final ScoreService scoreService;
    private final RatingService ratingService;
    private final CommentService commentService;

    private List<Score> leaderboard;
    private List<Comment> comments;
    private double averageRating;
    private List<Score> myGames = new ArrayList<>();


    private String infoToShow = null;
    private boolean showLoseDialog = false;
    private boolean showRatingForm = false;
    private boolean scoreAlreadySaved = false;

    private int lastScore = 0;
    private int totalScore = 0;

    private User loggedUser;


    public MazeWebUI(ScoreService scoreService, RatingService ratingService, CommentService commentService) {
        this.scoreService = scoreService;
        this.ratingService = ratingService;
        this.commentService = commentService;
        this.infoToShow = "intro";
    }

    public String getPlayerName() {
        return (loggedUser != null) ? loggedUser.getUsername() : playerName;
    }

    public void setLoggedUser(User user) {
        this.loggedUser = user;
    }


    public void processCommand(String command, String value) {
        if (command == null) return;

        switch (command) {
            case "submitName" -> {
                if (value != null && !value.trim().isEmpty()) {
                    playerName = value.trim();
                    infoToShow = null;
                    newGame();
                }
                return;
            }
            case "start" -> {
                infoToShow = "instructions";
                return;
            }
            case "continueToName" -> {
                infoToShow = "askname";
                return;
            }

            case "next" -> {
                if (gameState == GameState.WON) {
                    level++;
                    newGame();
                }
                return;
            }
            case "leaderboard" -> {
                List<Score> allScores = scoreService.getTopScores();

                if (loggedUser != null) {
                    String currentUsername = loggedUser.getUsername();

                    // Spočítať skóre len pre prihláseného hráča
                    int totalPoints = allScores.stream()
                            .filter(score -> score.getPlayer().equals(currentUsername))
                            .mapToInt(Score::getPoints)
                            .sum();

                    // Odstrániť všetky pôvodné záznamy daného hráča
                    allScores.removeIf(score -> score.getPlayer().equals(currentUsername));

                    // Pridať nový súhrnný záznam
                    allScores.add(new Score("Labyrint", currentUsername, totalPoints, new Date()));
                }

                // Zoradiť všetky skóre zostupne
                leaderboard = allScores.stream()
                        .sorted(Comparator.comparingInt(Score::getPoints).reversed())
                        .collect(Collectors.toList());

                infoToShow = "leaderboard";
                return;
            }

            case "comments" -> {
                comments = commentService.getComments("Labyrint");
                infoToShow = "comments";
                return;
            }
            case "rating" -> {
                averageRating = ratingService.getAverageRating("Labyrint");
                infoToShow = "rating";
                return;
            }
            case "menu" -> {
                infoToShow = null;
                gameState = GameState.RUNNING;
                showLoseDialog = false;
                showRatingForm = false;
                gameStarted = false;
                scoreAlreadySaved = false;
                level = 1;
                lastScore = 0;
                totalScore = 0;
                refreshData();
                return;
            }

            case "playAsGuest" -> {
                infoToShow = null;
                gameStarted = false;
                scoreAlreadySaved = false;
                playerName = null;
                loggedUser = null;
                refreshData();
                return;
            }
            case "retry" -> {
                gameState = GameState.RUNNING;
                gameStarted = false;
                showLoseDialog = false;
                showRatingForm = false;
                level = 1;
                lastScore = 0;
                newGame();
                return;
            }
            case "submitScore" -> {
                showRatingForm = true;
                return;
            }
            case "backToIntro" -> {
                infoToShow = "intro";
                return;
            }
            case "mygames" -> {
                if (loggedUser != null) {
                    String currentUser = loggedUser.getUsername();
                    List<Score> myScores = scoreService.getTopScores().stream()
                            .filter(score -> score.getPlayer().equals(currentUser))
                            .sorted(Comparator.comparing(Score::getPlayedOn).reversed())
                            .collect(Collectors.toList());
                    this.myGames = myScores;
                    infoToShow = "mygames";
                } else {
                    infoToShow = "menu";
                }
                return;
            }
        }

        if (!gameStarted || gameState != GameState.RUNNING) return;

        Direction dir = switch (command) {
            case "up" -> Direction.UP;
            case "down" -> Direction.DOWN;
            case "left" -> Direction.LEFT;
            case "right" -> Direction.RIGHT;
            case "quit" -> {
                gameState = GameState.LOST;
                showLoseDialog = true;
                if (!scoreAlreadySaved && playerName != null) {
                    scoreService.addScore(new Score(playerName, "Labyrint", totalScore, new Date()));
                    scoreAlreadySaved = true;
                }
                yield null;
            }


            default -> null;
        };

        if (dir != null) {
            int newX = player.getX();
            int newY = player.getY();
            switch (dir) {
                case UP -> newY--;
                case DOWN -> newY++;
                case LEFT -> newX--;
                case RIGHT -> newX++;
            }

            if (maze.getTile(newX, newY) != null && maze.getTile(newX, newY).getType() == TileType.END) {
                player.setPosition(newX, newY);
                gameState = GameState.WON;
                timer.stop();
                lastScore = calculateScore(player.getStepCount(), timer.getElapsedTime());
                totalScore += lastScore;

                if (level == 10) {
                    showRatingForm = true;
                    if (!scoreAlreadySaved && playerName != null) {
                        scoreService.addScore(new Score(playerName, "Labyrint", totalScore, new Date()));
                        scoreAlreadySaved = true;
                    }
                }
                showRatingForm = level == 10;
                scoreAlreadySaved = true;
            } else if (maze.isPath(newX, newY)) {
                player.incrementStepCount();
                player.setPosition(newX, newY);
            }
        }

        if (timer.isTimeUp()) {
            gameState = GameState.LOST;
            showLoseDialog = true;
            if (!scoreAlreadySaved && playerName != null) {
                scoreService.addScore(new Score(playerName, "Labyrint", totalScore, new Date()));
                scoreAlreadySaved = true;
            }
        }

    }

    public void newGame() {
        int mazeWidth = 20 + (level - 1) * 2 + (int)(Math.random() * 6);
        int mazeHeight = 10 + (level - 1) * 2 + (int)(Math.random() * 6);
        int timeLimit = 20 + (level - 1) * 10;


        this.maze = new Maze(mazeWidth, mazeHeight);
        this.player = new Player(maze);
        this.timer = new Timer();
        this.timer.setTimeLimit(timeLimit);
        this.timer.start();
        this.gameState = GameState.RUNNING;
        this.gameStarted = true;
        this.showRatingForm = false;
        this.scoreAlreadySaved = false;
    }

    public String renderAsHtml() {
        StringBuilder sb = new StringBuilder();

        if ("intro".equals(infoToShow)) {
            sb.append("<link rel='stylesheet' href='/css/maze-style.css'>");
            sb.append("<div class='game-window'>");

            // animovaný hlavný nadpis
            sb.append("<div class='intro-box' id='intro'>");
            sb.append("<pre class='ascii'>");
            sb.append("██╗      █████╗ ██████╗ ██╗   ██╗██████╗ ██╗███╗   ██╗████████╗    ███╗   ███╗ █████╗ ███████╗███████╗\n");
            sb.append("██║     ██╔══██╗██╔══██╗╚██╗ ██╔╝██╔══██╗██║████╗  ██║╚══██╔══╝    ████╗ ████║██╔══██╗╚══███╔╝██╔════╝\n");
            sb.append("██║     ███████║██████╔╝ ╚████╔╝ ██████╔╝██║██╔██╗ ██║   ██║       ██╔████╔██║███████║  ███╔╝ █████╗  \n");
            sb.append("██║     ██╔══██║██╔══██╗  ╚██╔╝  ██╔══██╗██║██║╚██╗██║   ██║       ██║╚██╔╝██║██╔══██║ ███╔╝  ██╔══╝  \n");
            sb.append("███████╗██║  ██║██████╔╝   ██║   ██║  ██║██║██║ ╚████║   ██║       ██║ ╚═╝ ██║██║  ██║███████╗███████╗\n");
            sb.append("╚══════╝╚═╝  ╚═╝╚═════╝    ╚═╝   ╚═╝  ╚═╝╚═╝╚═╝  ╚═══╝   ╚═╝       ╚═╝     ╚═╝╚═╝  ╚═╝╚══════╝╚══════╝\n");
            sb.append("</pre>");
            sb.append("</div>");

            // druhý (statický) nadpis + tlačidlá, najprv skryté
            sb.append("<div id='afterIntro' style='display:none;'>");
            sb.append("<pre class='ascii-login'>");
            sb.append(" __    ___ ____ _  _____ ____  ________   ___  ___ ___ ____ ____\n");
            sb.append(" ||   // \\\\|| ))\\\\//|| \\\\||||\\ ||| || |   ||\\\\//||// \\\\  //||   \n");
            sb.append(" ||   ||=||||=)  )/ ||_//||||\\\\||  ||     || \\\\ ||||=|| // ||== \n");
            sb.append(" ||__||| ||||_))//  || \\\\|||| \\||  ||     ||    |||| ||//__||___\n");
            sb.append("</pre>");
            sb.append("<div class='login-options'>");
            sb.append("<a href='/login' class='menu-button'>🔐 Prihlásiť sa</a>");
            sb.append("<a href='/maze?command=menu' class='menu-button'>\uD83C\uDFAE Hrať bez prihlásenia</a>\n");
            sb.append("</div></div>");

            // skript prepne z animácie na tlačidlá
            sb.append("<script>");
            sb.append("setTimeout(() => {");
            sb.append("  document.getElementById('intro').style.display = 'none';");
            sb.append("  document.getElementById('afterIntro').style.display = 'block';");
            sb.append("}, 5000);");
            sb.append("</script>");

            sb.append("</div>");
            return sb.toString();
        }

        sb.append("<link rel='stylesheet' href='/css/maze-style.css'>");
        sb.append("<div class='game-window'>");

        if ("instructions".equals(infoToShow)) {
            sb.append("<div class='menu-box'>");
            sb.append("<h2>🕹️ Ako hrať – Inštrukcie</h2>");
            sb.append("<p>Nájdi červenú vlajku – to je tvoj cieľ. Labyrint má viacero úrovní, ktoré sa postupne sťažujú.</p>");
            sb.append("<p>Na prvý level máš 20 sekúnd. S každým ďalším levelom získaš +10 sekúnd navyše.<br>Po uplynutí času prehrávaš a hra sa pre teba končí.</p>");
            sb.append("<p>Tvoja poloha v bludisku sa generuje náhodne. Nájdi cestu k vlajke a postúpiš do ďalšej úrovne.</p>");
            sb.append("<p>Hra má 10 levelov, každý je náročnejší než ten predchádzajúci.</p>");
            sb.append("<p>Hru ovládaš šípkami na klávesnici.</p>");
            sb.append("<p><strong>Veľa šťastia!</strong></p>");
            sb.append("<a class='menu-button' href='/maze?command=continueToName'>Pokračovať</a>");
            sb.append("</div></div>");
            return sb.toString();
        }

        if ("mygames".equals(infoToShow) && myGames != null) {
            sb.append("<div class='menu-box'>");
            sb.append("<h3> Moje hry</h3>");
            if (myGames.isEmpty()) {
                sb.append("<p>Nemáš zatiaľ žiadne záznamy.</p>");
            } else {
                sb.append("<table>");
                sb.append("<tr><th>📅 Dátum</th><th>🏆 Skóre</th></tr>");
                for (Score score : myGames) {
                    sb.append("<tr>")
                            .append("<td>").append(score.getPlayedOn()).append("</td>")
                            .append("<td>").append(score.getPoints()).append("</td>")
                            .append("</tr>");
                }
                sb.append("</table>");
            }
            sb.append("<div class='bottom-center'><a class='menu-button' href='/maze?command=menu'>🔙 Späť do menu</a></div>");
            sb.append("</div></div>");
            return sb.toString();
        }

        if ("askname".equals(infoToShow)) {
            if (loggedUser != null) {
                processCommand("submitName", loggedUser.getUsername());
                return renderAsHtml();
            }

            sb.append("<div class='menu-box'>");
            sb.append("<h2>Zadaj meno hráča:</h2>");
            sb.append("<form method='get' action='/maze'>");
            sb.append("<input type='hidden' name='command' value='submitName'/>");
            sb.append("<input type='text' name='value' required/>");
            sb.append("<button type='submit' class='menu-button'>Začať hru</button>");
            sb.append("</form></div></div>");
            return sb.toString();
        }

        if (infoToShow != null) {
            sb.append("<div class='menu-box'>");
            if ("leaderboard".equals(infoToShow) && leaderboard != null) {
                sb.append("<h3>🌟 Rebríček najlepších hráčov pre všetky hry</h3>");
                if (leaderboard.isEmpty()) {
                    sb.append("<p>Žiadne skóre v databáze.</p>");
                } else {
                    sb.append("<table>");
                    sb.append("<tr><th>Poradie</th><th>Hrač</th><th>Hra</th><th>Skóre</th></tr>");
                    int rank = 1;
                    for (Score score : leaderboard) {
                        sb.append("<tr>")
                                .append("<td>").append(rank++).append("</td>")
                                .append("<td>").append(score.getGame()).append("</td>")
                                .append("<td>").append(score.getPlayer()).append("</td>")
                                .append("<td>").append(score.getPoints()).append("</td>")
                                .append("</tr>");
                    }
                    sb.append("</table>");
                }
            }
            if ("comments".equals(infoToShow) && comments != null) {
                sb.append("<h3>💬 Komentáre</h3>");
                if (comments.isEmpty()) {
                    sb.append("<p>Žiadne komentáre zatiaľ neboli pridané.</p>");
                } else {
                    sb.append("<table>");
                    sb.append("<tr><th>Hráč</th><th>Komentár</th></tr>");
                    for (Comment comment : comments) {
                        sb.append("<tr>")
                                .append("<td>").append(comment.getPlayer()).append("</td>")
                                .append("<td>").append(comment.getComment()).append("</td>")
                                .append("</tr>");
                    }
                    sb.append("</table>");
                }
            }
            if ("rating".equals(infoToShow)) {
                sb.append("<h3>⭐ Priemerné hodnotenie: ").append(String.format("%.2f", averageRating)).append("/5</h3>");
            }
            sb.append("<div class='bottom-center'><a class='menu-button' href='/maze?command=menu'>🔙 Späť do menu</a></div>");
            sb.append("</div></div>");
            return sb.toString();
        }

        if (!gameStarted) {
            sb.append("<div class='menu-box'>");
            sb.append("<h1>Labyrint Maze</h1>");

            if (loggedUser != null) {
                sb.append("<p>👤 Prihlásený ako: ").append(loggedUser.getUsername()).append("</p>");
                sb.append("<a class='menu-button' href='/maze?command=start'>START</a>");
                sb.append("<a class='menu-button' href='/maze?command=leaderboard'>Leaderboard</a>");
                sb.append("<a class='menu-button' href='/maze?command=comments'>Komentáre</a>");
                sb.append("<a class='menu-button' href='/maze?command=rating'>Hodnotenie</a>");
                sb.append("<a class='menu-button' href='/maze?command=mygames'> Moje hry</a>");

                sb.append("<a class='menu-button' href='/logout'> Odhlásiť sa</a>");
            } else {
                sb.append("<a class='menu-button' href='/maze?command=start'>START</a>");
                sb.append("<a class='menu-button' href='/maze?command=leaderboard'>Leaderboard</a>");
                sb.append("<a class='menu-button' href='/maze?command=comments'>Komentáre</a>");
                sb.append("<a class='menu-button' href='/maze?command=rating'>Hodnotenie</a>");
                sb.append("<a class='menu-button' href='/maze?command=backToIntro'>🔙 Späť</a>");
            }

            sb.append("</div></div>");
            return sb.toString();
        }

        if (gameState == GameState.WON) {
            if (showRatingForm) {
                sb.append("<div class='info-box'><h2>🎉 Gratulujem! Dokončil si všetky levely!</h2>");
                sb.append("<p>Tvoje skóre je: ").append(totalScore).append(" bodov</p>");
                sb.append("<form method='post' action='/maze/postgame'>");
                sb.append("<label for='rating'>⭐ Hodnotenie (1-5):</label>");
                sb.append("<input type='number' id='rating' name='rating' min='1' max='5' required/><br/>");
                sb.append("<label for='comment'>💬 Komentár:</label><br/>");
                sb.append("<textarea id='comment' name='comment' maxlength='250'></textarea><br/>");
                sb.append("<button type='submit'>Odoslať</button>");
                sb.append("</form></div></div>");
            } else {
                sb.append("<script>setTimeout(() => window.location.href='/maze?command=next', 3000);</script>");
                sb.append("<div class='info-box'><h2>🎉 Vyhral si level ").append(level).append("!</h2>");
            }
            return sb.toString();
        }

        if (gameState == GameState.LOST) {
            sb.append("<div class='info-box'>");

            if (showRatingForm) {
                sb.append("<h2>💀 Prehral si!</h2>");
                sb.append("<p>Tvoje skóre je: ").append(totalScore).append(" bodov</p>");
                sb.append("<form method='post' action='/maze/postgame'>");
                sb.append("<label for='rating'>⭐ Hodnotenie (1-5):</label>");
                sb.append("<input type='number' id='rating' name='rating' min='1' max='5' required/><br/>");
                sb.append("<label for='comment'>💬 Komentár:</label><br/>");
                sb.append("<textarea id='comment' name='comment' maxlength='250'></textarea><br/>");
                sb.append("<button type='submit'>Odoslať</button>");
                sb.append("</form>");
            } else {
                sb.append("<h2>💀 Prehral si!</h2>");
                sb.append("<p>Tvoje skóre je: ").append(totalScore).append(" bodov</p>");
                sb.append("<div class='bottom-center'>");
                sb.append("<a class='menu-button' href='/maze?command=submitScore'>💾 Hodnotiť & komentovať</a>");
                sb.append("<a class='menu-button' href='/maze?command=retry'>🔁 Opakovať hru</a>");
                sb.append("</div>");
            }
            sb.append("</div></div>");
            return sb.toString();
        }

        sb.append("<div class='hud'>");
        sb.append("<span id='timer'>").append(getTimeText()).append("</span>");
        sb.append("<span>🎯 Skóre: ").append(totalScore).append("</span>");
        sb.append("<span>🧭 Level: ").append(level).append("</span>");
        sb.append("</div>");

        sb.append("<div class='maze-grid'><pre>");
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                if (x == player.getX() && y == player.getY()) {
                    sb.append("🟢");
                } else if (maze.getTile(x, y).getType() == TileType.END) {
                    sb.append("🚩");
                } else {
                    sb.append(maze.getTile(x, y).isWall() ? "⬛" : "⬜");
                }
            }
            sb.append("<br/>");
        }
        sb.append("</pre></div>");

        sb.append("<div class='bottom-center'>");
        sb.append("<a class='menu-button' href='/maze?command=menu'>🔙 Späť do menu</a>");
        sb.append("<a class='menu-button' href='/maze?command=quit'>❌ Ukončiť hru</a>");
        sb.append("</div></div>");

        return sb.toString();
    }

    private int calculateScore(int stepCount, long elapsedTime) {
        if (stepCount <= 0 || elapsedTime <= 0) return 0;
        double score = ((double) stepCount / elapsedTime) * 1000;
        return (int) Math.max(0, score);
    }


    public void setInfoToShow(String infoToShow) {
        this.infoToShow = infoToShow;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }


    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public void setLeaderboard(List<Score> leaderboard) {
        this.leaderboard = leaderboard;
    }

    public String renderTimeOnly() {
        return "⏱ Čas: " + timer.getElapsedTime() + " sekúnd";
    }

    public void refreshData() {
        leaderboard = scoreService.getTopScores();
        averageRating = ratingService.getAverageRating("Labyrint");
        comments = commentService.getComments("Labyrint");
    }

    public String getTimeText() {
        if (timer == null) return "⏱ Čas: 0 sekúnd";
        return "⏱ Čas: " + timer.getElapsedTime() + " sekúnd";
    }
}

