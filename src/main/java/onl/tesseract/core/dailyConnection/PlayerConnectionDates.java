package onl.tesseract.core.dailyConnection;

import java.time.LocalDateTime;
import java.util.UUID;

public class PlayerConnectionDates {

    private final UUID playerID;
    private final String server;
    private LocalDateTime lastConnection;
    private LocalDateTime firstConnection;

    public PlayerConnectionDates(UUID playerID, String server, LocalDateTime lastConnection,
                                 LocalDateTime firstConnection) {
        this.playerID = playerID;
        this.server = server;
        this.lastConnection = lastConnection;
        this.firstConnection = firstConnection;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public String getServer() {
        return server;
    }

    public LocalDateTime getLastConnection() {
        return lastConnection;
    }

    public void setLastConnection(LocalDateTime lastConnection) {
        this.lastConnection = lastConnection;
    }

    public LocalDateTime getFirstConnection() {
        return firstConnection;
    }

    public void setFirstConnection(LocalDateTime firstConnection) {
        this.firstConnection = firstConnection;
    }
}
