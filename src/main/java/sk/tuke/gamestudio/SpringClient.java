package sk.tuke.gamestudio;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.web.client.RestTemplate;

import sk.tuke.gamestudio.game.console.ConsoleUI;
import sk.tuke.gamestudio.game.maze.Maze;
import sk.tuke.gamestudio.service.CommentService;
import sk.tuke.gamestudio.service.CommentServiceRestClient;
import sk.tuke.gamestudio.service.RatingService;
import sk.tuke.gamestudio.service.RatingServiceRestClient;
import sk.tuke.gamestudio.service.ScoreService;
import sk.tuke.gamestudio.service.ScoreServiceRestClient;

@SpringBootApplication
@ComponentScan(excludeFilters = @ComponentScan.Filter(
        type = FilterType.REGEX,
        pattern = "sk\\.tuke\\.gamestudio\\.server\\..*"))
public class SpringClient {

    public static void main(String[] args) {
        new SpringApplicationBuilder(SpringClient.class)
                .web(WebApplicationType.SERVLET)
                .run(args);
    }

    @Bean
    public CommandLineRunner runner(ConsoleUI consoleUI) {
        return args -> consoleUI.start();
    }

    @Bean
    public ConsoleUI consoleUI(Maze maze, ScoreService scoreService,
                               RatingService ratingService, CommentService commentService) {
        return new ConsoleUI(maze, scoreService, ratingService, commentService);
    }

    @Bean
    public Maze maze() {
        return new Maze(15, 10);
    }

    @Bean
    public ScoreService scoreService() {
        return new ScoreServiceRestClient();
    }

    @Bean
    public CommentService commentService() {
        return new CommentServiceRestClient();
    }

    @Bean
    public RatingService ratingService() {
        return new RatingServiceRestClient();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
