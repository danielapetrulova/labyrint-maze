package sk.tuke.gamestudio.service;

import sk.tuke.gamestudio.entity.Score;
import java.util.List;

public interface ScoreService {
    void addScore(Score score) throws ScoreException;
    List<Score> getTopScores() throws ScoreException;  // Bez parametra
    void reset() throws ScoreException;
    List<Score> getScoresForPlayer(String player, String game);

}
