package onl.tesseract.core.achievement;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.chat.ChatFormats;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;

public class AchievementService {

    private final AchievementRepository repository;

    public AchievementService(AchievementRepository repository) {
        this.repository = repository;
    }

    @Nullable
    public Achievement getByName(String name) {
        return repository.getByName(name);
    }

    public Collection<Achievement> getPlayerAchievements(UUID playerUUID) {
        return repository.getAchievements(playerUUID);
    }

    public boolean hasAchievement(UUID playerUUID, Achievement achievement) {
        return getPlayerAchievements(playerUUID).contains(achievement);
    }

    public void addAchievement(UUID playerUUID, Achievement achievement) {
        addAchievement(playerUUID, achievement, true);
    }

    public void addAchievement(UUID playerUUID, Achievement achievement, boolean announce) {
        if (hasAchievement(playerUUID, achievement))
            return;

        repository.addAchievementToPlayer(playerUUID, achievement);
        Player player = Bukkit.getPlayer(playerUUID);
        if (player == null)
            return;
        player.sendMessage(ChatFormats.HAUT_FAIT.append(Component.text("Vous avez obtenu le haut-fait ")));
        player.sendMessage(achievementComponent(achievement));

        if (announce) {
            Bukkit.getOnlinePlayers().stream()
                    .filter(other -> !other.getUniqueId().equals(playerUUID))
                    .forEach(other -> {
                        other.sendMessage(ChatFormats.HAUT_FAIT.append(
                                Component.text(player.getName() + " a obtenu le haut-fait ")));
                        other.sendMessage(achievementComponent(achievement));
                    });
        }
    }

    private static Component achievementComponent(Achievement achievement) {
        return Component.empty()
                .append(Component.text("      « ").color(NamedTextColor.AQUA))
                .append(Component.text(achievement.getDisplayName()).color(NamedTextColor.AQUA))
                .hoverEvent(HoverEvent.showText(Component.text(achievement.getCondition()).color(NamedTextColor.AQUA)))
                .append(Component.text(" » ").color(NamedTextColor.AQUA));
    }
}
