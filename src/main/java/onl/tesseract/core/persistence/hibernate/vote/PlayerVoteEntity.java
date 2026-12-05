package onl.tesseract.core.persistence.hibernate.vote;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import onl.tesseract.core.vote.PlayerVote;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Timestamp;
import java.sql.Types;
import java.util.UUID;

@Entity
@Table(name = "t_vote")
public class PlayerVoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "player_uuid", updatable = false, nullable = false, columnDefinition = "VARCHAR(36)")
    @JdbcTypeCode(Types.VARCHAR)
    private UUID playerID;

    @Column(name = "`date`", nullable = false)
    private Timestamp date;

    @ManyToOne(targetEntity = VoteSiteEntity.class, fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "service_name")
    private VoteSiteEntity site;

    protected PlayerVoteEntity() {
        // Required by JPA
    }

    public PlayerVoteEntity(int id, UUID playerID, Timestamp date, VoteSiteEntity site) {
        this.id = id;
        this.playerID = playerID;
        this.date = date;
        this.site = site;
    }

    public int getId() {
        return id;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public Timestamp getDate() {
        return date;
    }

    public VoteSiteEntity getSite() {
        return site;
    }

    public PlayerVote toModel() {
        return new PlayerVote(playerID, date.toInstant(), site.getServiceName());
    }
}
