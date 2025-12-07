package sk.tuke.gamestudio.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;
import sk.tuke.gamestudio.entity.Score;

import java.util.Arrays;
import java.util.List;

public class ScoreServiceRestClient implements ScoreService {

    private static final String URL = "http://localhost:8080/api/score";

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public void addScore(Score score) {
        restTemplate.postForEntity(URL, score, Score.class);
    }

    @Override
    public List<Score> getTopScores() {
        return Arrays.asList(restTemplate.getForEntity(URL + "/" + "Labyrint", Score[].class).getBody());
    }

    @Override
    public List<Score> getScoresForPlayer(String player, String game) {
        return Arrays.asList(
                restTemplate.getForEntity(URL + "/player/" + player + "/game/" + game, Score[].class).getBody()
        );
    }

    @Override
    public void reset() {
        throw new UnsupportedOperationException("Not supported via web service");
    }
}
