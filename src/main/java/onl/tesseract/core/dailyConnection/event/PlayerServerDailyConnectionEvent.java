package onl.tesseract.core.dailyConnection.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public class PlayerServerDailyConnectionEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerID;
    private final LocalDateTime date;
    private final String server;

    public PlayerServerDailyConnectionEvent(UUID playerID, LocalDateTime date, String server) {
        this.playerID = playerID;
        this.date = date;
        this.server = server;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getServer() {
        return server;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
