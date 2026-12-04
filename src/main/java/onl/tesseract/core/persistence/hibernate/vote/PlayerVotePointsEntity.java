package onl.tesseract.core.persistence.hibernate.vote;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import onl.tesseract.core.vote.PlayerVotePoints;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.util.UUID;

@Entity
@Table(name = "t_vote_points")
public class PlayerVotePointsEntity {

    @Id
    @Column(name = "player_uuid", columnDefinition = "VARCHAR(36)", unique = true, nullable = false)
    @JdbcTypeCode(Types.VARCHAR)
    private UUID playerID;

    private int amount;

    protected PlayerVotePointsEntity() {
        // Required by JPA
    }

    public PlayerVotePointsEntity(UUID playerID) {
        this(playerID, 0);
    }

    public PlayerVotePointsEntity(UUID playerID, int amount) {
        this.playerID = playerID;
        this.amount = amount;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public PlayerVotePoints toModel() {
        return new PlayerVotePoints(playerID, amount);
    }

    public static PlayerVotePointsEntity fromModel(PlayerVotePoints model) {
        return new PlayerVotePointsEntity(model.getPlayerID(), model.getPoints());
    }
}
