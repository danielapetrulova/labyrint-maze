package sk.tuke.gamestudio.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import sk.tuke.gamestudio.entity.Rating;

import java.util.Date;

@Service
@Transactional
public class RatingServiceJPA implements RatingService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void setRating(Rating rating) throws RatingException {
        try {
            Rating existing = getRatingEntity(rating.getGame(), rating.getPlayer());
            if (existing != null) {
                existing.setRating(rating.getRating());
                existing.setRatedOn(new Date());
                entityManager.merge(existing);
            } else {
                rating.setRatedOn(new Date());
                entityManager.persist(rating);
            }
        } catch (Exception e) {
            throw new RatingException("Chyba pri ukladaní hodnotenia.", e);
        }
    }

    @Override
    public int getAverageRating(String game) throws RatingException {
        try {
            Double avg = entityManager
                    .createNamedQuery("Rating.getAverageRating", Double.class)
                    .setParameter("game", game)
                    .getSingleResult();

            return (avg != null) ? (int) Math.round(avg) : 0;
        } catch (Exception e) {
            throw new RatingException("Chyba pri získavaní priemerného hodnotenia.", e);
        }
    }

    @Override
    public int getRating(String game, String player) throws RatingException {
        try {
            Integer rating = entityManager
                    .createNamedQuery("Rating.getRating", Integer.class)
                    .setParameter("game", game)
                    .setParameter("player", player)
                    .getSingleResult();

            return (rating != null) ? rating : 0;  // Handle null case and return 0 if no rating found
        } catch (NoResultException e) {  // Handle NoResultException correctly
            return 0;  // Return default value if no result is found
        } catch (Exception e) {
            throw new RatingException("Chyba pri získavaní hodnotenia hráča.", e);
        }
    }

    @Override
    public void reset() throws RatingException {
        try {
            entityManager.createNamedQuery("Rating.resetRatings").executeUpdate();
        } catch (Exception e) {
            throw new RatingException("Chyba pri resetovaní hodnotení.", e);
        }
    }

    private Rating getRatingEntity(String game, String player) {
        try {
            return entityManager
                    .createQuery("SELECT r FROM Rating r WHERE r.game = :game AND r.player = :player", Rating.class)
                    .setParameter("game", game)
                    .setParameter("player", player)
                    .getSingleResult();
        } catch (NoResultException e) {  // Handle NoResultException correctly
            return null;  // Return null if no rating entity is found
        }
    }
}
