package onl.tesseract.core.dailyConnection;

import onl.tesseract.core.dailyConnection.event.PlayerDailyConnectionEvent;
import onl.tesseract.core.dailyConnection.event.PlayerFirstConnectionEvent;
import onl.tesseract.core.dailyConnection.event.PlayerServerDailyConnectionEvent;
import onl.tesseract.core.dailyConnection.event.PlayerServerFirstConnectionEvent;
import onl.tesseract.lib.event.EventService;
import onl.tesseract.lib.service.ServiceContainer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service used to track a player's first and last connection to a server
 */
public class DailyConnectionService implements Listener {

    public static final String GLOBAL_SERVEUR = "Global";

    /**
     * Name of the current server
     */
    private final String server;
    private final DailyConnectionRepository repository;

    public DailyConnectionService(String server, DailyConnectionRepository repository) {
        this.server = server;
        this.repository = repository;
    }

    /**
     * @return Name of the current server
     */
    public String getServer() {
        return server;
    }

    /**
     * Check if a player has joined the server today
     *
     * @param playerID Player
     * @param server   Name of the server to check, or {@link #GLOBAL_SERVEUR} to check globally across servers
     */
    public boolean hasPlayedToday(UUID playerID, String server) {
        LocalDateTime lastConnection = getLastConnectionDate(playerID, server);
        if (lastConnection == null)
            return false;
        LocalDateTime now = LocalDateTime.now();
        return now.getYear() == lastConnection.getYear() && now.getDayOfYear() == lastConnection.getDayOfYear();
    }

    /**
     * @param playerID Player
     * @param server   Name of the server to check, or {@link #GLOBAL_SERVEUR} to check globally across servers
     * @return Date of last join, or null if the player never joined the server
     */
    @Nullable
    public LocalDateTime getLastConnectionDate(UUID playerID, String server) {
        PlayerConnectionDates dates = getDatesForServer(playerID, server);
        return dates != null ? dates.getLastConnection() : null;
    }

    /**
     * @param playerID Player
     * @param server   Name of the server to check, or {@link #GLOBAL_SERVEUR} to check globally across servers
     * @return Date of first join on the server, or null if the player never joined the server
     */
    @Nullable
    public LocalDateTime getFirstConnectionDate(UUID playerID, String server) {
        PlayerConnectionDates dates = getDatesForServer(playerID, server);
        return dates != null ? dates.getFirstConnection() : null;
    }

    @Nullable
    private PlayerConnectionDates getDatesForServer(UUID playerID, String server) {
        return repository.getPlayerDates(playerID).stream()
                .filter(dates -> dates.getServer().equals(server))
                .findFirst()
                .orElse(null);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        EventService eventService = ServiceContainer.get(EventService.class);
        LocalDateTime now = LocalDateTime.now();
        UUID playerID = event.getPlayer().getUniqueId();

        if (getFirstConnectionDate(playerID, GLOBAL_SERVEUR) == null)
            eventService.callEvent(new PlayerFirstConnectionEvent(playerID, now));
        if (getFirstConnectionDate(playerID, server) == null)
            eventService.callEvent(new PlayerServerFirstConnectionEvent(playerID, now, server));
        if (!hasPlayedToday(playerID, GLOBAL_SERVEUR))
            eventService.callEvent(new PlayerDailyConnectionEvent(playerID, now));
        if (!hasPlayedToday(playerID, server))
            eventService.callEvent(new PlayerServerDailyConnectionEvent(playerID, now, server));

        PlayerConnectionDates serverDate = getDatesForServer(playerID, server);
        if (serverDate == null)
            serverDate = new PlayerConnectionDates(playerID, server, now, now);
        PlayerConnectionDates globalDate = getDatesForServer(playerID, GLOBAL_SERVEUR);
        if (globalDate == null)
            globalDate = new PlayerConnectionDates(playerID, GLOBAL_SERVEUR, now, now);

        serverDate.setLastConnection(now);
        globalDate.setLastConnection(now);
        repository.save(serverDate);
        repository.save(globalDate);
    }
}
