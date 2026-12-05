package onl.tesseract.core.vote;

import java.util.Objects;
import java.util.UUID;

public final class PlayerVotePoints {

    private final UUID playerID;
    private final int points;

    public PlayerVotePoints(UUID playerID, int points) {
        this.playerID = Objects.requireNonNull(playerID, "playerID");
        this.points = points;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public int getPoints() {
        return points;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof PlayerVotePoints that))
            return false;
        return points == that.points && playerID.equals(that.playerID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerID, points);
    }

    @Override
    public String toString() {
        return "PlayerVotePoints(playerID=" + playerID + ", points=" + points + ")";
    }
}
