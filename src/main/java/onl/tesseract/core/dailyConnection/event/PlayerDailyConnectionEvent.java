package onl.tesseract.core.dailyConnection.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public class PlayerDailyConnectionEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerID;
    private final LocalDateTime date;

    public PlayerDailyConnectionEvent(UUID playerID, LocalDateTime date) {
        this.playerID = playerID;
        this.date = date;
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
