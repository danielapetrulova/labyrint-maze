package sk.tuke.gamestudio.service;

import org.springframework.stereotype.Service;
import sk.tuke.gamestudio.entity.Score;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;

@Service
@Transactional
public class ScoreServiceJPA implements ScoreService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void addScore(Score score) throws ScoreException {
        try {
            entityManager.persist(score);
        } catch (Exception e) {
            throw new ScoreException("Problem inserting score", e);
        }
    }

    @Override
    public List<Score> getTopScores() throws ScoreException {
        try {
            return entityManager
                    .createQuery("SELECT s FROM Score s ORDER BY s.points DESC", Score.class)
                    .setMaxResults(10)
                    .getResultList();
        } catch (Exception e) {
            throw new ScoreException("Problem selecting score", e);
        }
    }

    @Override
    public void reset() throws ScoreException {
        try {
            entityManager.createNamedQuery("Score.resetScores").executeUpdate();
        } catch (Exception e) {
            throw new ScoreException("Problem deleting score", e);
        }
    }

    @Override
    public List<Score> getScoresForPlayer(String player, String game) {
        return entityManager
                .createQuery("SELECT s FROM Score s WHERE s.player = :player AND s.game = :game ORDER BY s.playedOn DESC", Score.class)
                .setParameter("player", player)
                .setParameter("game", game)
                .getResultList();
    }
}
