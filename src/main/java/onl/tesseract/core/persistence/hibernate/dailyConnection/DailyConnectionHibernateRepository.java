package onl.tesseract.core.persistence.hibernate.dailyConnection;

import onl.tesseract.core.dailyConnection.DailyConnectionRepository;
import onl.tesseract.core.dailyConnection.PlayerConnectionDates;
import onl.tesseract.core.persistence.hibernate.DaoUtils;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class DailyConnectionHibernateRepository implements DailyConnectionRepository {

    public static final DailyConnectionHibernateRepository INSTANCE = new DailyConnectionHibernateRepository();

    private DailyConnectionHibernateRepository() {
    }

    @Override
    public Collection<PlayerConnectionDates> getPlayerDates(UUID id) {
        List<PlayerConnectionDates> result = DaoUtils.queryInsideTransaction(session -> {
            var query = session.createQuery(
                    "FROM PlayerConnectionDatesEntity e WHERE e.id.playerID = :player",
                    PlayerConnectionDatesEntity.class);
            query.setParameter("player", id);
            return query.getResultList().stream().map(DailyConnectionHibernateRepository::toModel).toList();
        });
        return result != null ? result : List.of();
    }

    @Override
    public void save(PlayerConnectionDates dates) {
        DaoUtils.executeInsideTransaction(session -> session.merge(toEntity(dates)));
    }

    /**
     * Note: the arguments are passed as (lastConnection, firstConnection) to an entity constructor declared as
     * (firstConnection, lastConnection). This mirrors the former Kotlin implementation exactly.
     */
    public static PlayerConnectionDatesEntity toEntity(PlayerConnectionDates dates) {
        return new PlayerConnectionDatesEntity(
                new PlayerConnectionDatesEntity.CompositeId(dates.getPlayerID(), dates.getServer()),
                dates.getLastConnection(),
                dates.getFirstConnection());
    }

    public static PlayerConnectionDates toModel(PlayerConnectionDatesEntity entity) {
        return new PlayerConnectionDates(
                entity.getId().playerID(),
                entity.getId().server(),
                entity.getLastConnection(),
                entity.getFirstConnection());
    }
}
