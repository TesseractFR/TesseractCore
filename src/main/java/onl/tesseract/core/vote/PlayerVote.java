package onl.tesseract.core.vote;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class PlayerVote {

    private final UUID playerID;
    private final Instant date;
    private final String serviceName;

    public PlayerVote(UUID playerID, Instant date, String serviceName) {
        this.playerID = Objects.requireNonNull(playerID, "playerID");
        this.date = Objects.requireNonNull(date, "date");
        this.serviceName = Objects.requireNonNull(serviceName, "serviceName");
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public Instant getDate() {
        return date;
    }

    public String getServiceName() {
        return serviceName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof PlayerVote that))
            return false;
        return playerID.equals(that.playerID) && date.equals(that.date) && serviceName.equals(that.serviceName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerID, date, serviceName);
    }

    @Override
    public String toString() {
        return "PlayerVote(playerID=" + playerID + ", date=" + date + ", serviceName=" + serviceName + ")";
    }
}
