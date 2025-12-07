package sk.tuke.gamestudio.entity;


import jakarta.persistence.*;


import java.io.Serializable;
import java.util.Date;
@Entity
@NamedQueries({
        @NamedQuery(name = "Rating.getAverageRating",
                query = "SELECT AVG(r.rating) FROM Rating r WHERE r.game = :game"),
        @NamedQuery(name = "Rating.getRating",
                query = "SELECT r FROM Rating r WHERE r.game = :game AND r.player = :player"),
        @NamedQuery(name = "Rating.resetRatings",
                query = "DELETE FROM Rating")
})
public class Rating implements Serializable {

    @Id
    @GeneratedValue
    private int ident;

    private String player;
    private String game;
    private int rating;

    @Column(nullable = true)  // Táto zmena umožní null hodnoty
    private Date ratedOn;

    // Bezparametrický konštruktor pre JPA
    public Rating() {
    }

    // Pôvodný konštruktor
    public Rating(String game, String player, int rating, Date ratedOn) {
        this.player = player;
        this.game = game;
        setRating(rating);
        this.ratedOn = ratedOn;
    }

    public int getIdent() {
        return ident;
    }

    public void setIdent(int ident) {
        this.ident = ident;
    }

    public String getGame() {
        return game;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Hodnotenie musí byť medzi 1 a 5 hviezdičkami.");
        }
        this.rating = rating;
    }

    public Date getRatedOn() {
        return ratedOn;
    }

    public void setRatedOn(Date ratedOn) {
        this.ratedOn = ratedOn;
    }

    public String getStars() {
        return "★".repeat(rating) + "☆".repeat(5 - rating);
    }

    @Override
    public String toString() {
        return "Rating{" +
                "ident=" + ident +
                ", game='" + game + '\'' +
                ", player='" + player + '\'' +
                ", rating=" + getStars() +
                ", ratedOn=" + ratedOn +
                '}';
    }
}
