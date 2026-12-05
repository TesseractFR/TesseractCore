package onl.tesseract.core.achievement;

import onl.tesseract.lib.repository.Repository;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AchievementRepository extends Repository<Achievement, Integer> {

    @Nullable
    Achievement getByName(String name);

    List<Achievement> getAll();

    Collection<Achievement> getAchievements(UUID player);

    void addAchievementToPlayer(UUID player, Achievement achievement);
}
