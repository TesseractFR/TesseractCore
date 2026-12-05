package onl.tesseract.core.dailyConnection;

import java.util.Collection;
import java.util.UUID;

public interface DailyConnectionRepository {

    Collection<PlayerConnectionDates> getPlayerDates(UUID id);

    void save(PlayerConnectionDates dates);
}
