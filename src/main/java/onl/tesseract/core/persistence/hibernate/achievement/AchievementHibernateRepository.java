package onl.tesseract.core.persistence.hibernate.achievement;

import onl.tesseract.core.achievement.Achievement;
import onl.tesseract.core.achievement.AchievementRepository;
import onl.tesseract.core.persistence.hibernate.DaoUtils;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class AchievementHibernateRepository implements AchievementRepository {

    public static final AchievementHibernateRepository INSTANCE = new AchievementHibernateRepository();

    private AchievementHibernateRepository() {
    }

    @Override
    @Nullable
    public Achievement getById(Integer id) {
        return DaoUtils.queryInsideTransaction(session -> {
            AchievementEntity entity = session.get(AchievementEntity.class, id);
            return entity != null ? entity.toModel() : null;
        });
    }

    @Override
    @Nullable
    public Achievement getByName(String name) {
        return DaoUtils.queryInsideTransaction(session -> {
            var query = session.createQuery("FROM AchievementEntity WHERE name = :name", AchievementEntity.class);
            query.setParameter("name", name);
            return Objects.requireNonNull(query.uniqueResult()).toModel();
        });
    }

    @Override
    public Achievement save(Achievement entity) {
        DaoUtils.executeInsideTransaction(session -> session.merge(AchievementEntity.fromModel(entity)));
        return entity;
    }

    @Override
    public List<Achievement> getAll() {
        List<Achievement> result = DaoUtils.queryInsideTransaction(session -> {
            var query = session.createQuery("SELECT AchievementEntity a FROM AchievementEntity ",
                    AchievementEntity.class);
            return query.getResultList().stream().map(AchievementEntity::toModel).toList();
        });
        return result != null ? result : List.of();
    }

    @Override
    public Collection<Achievement> getAchievements(UUID player) {
        List<Achievement> result = DaoUtils.queryInsideTransaction(session -> {
            var query = session.createQuery(
                    "SELECT AchievementEntity FROM PlayerAchievementsEntity p JOIN AchievementEntity a ON p.achievementID = a.id AND p.player = :player",
                    AchievementEntity.class);
            query.setParameter("player", player);
            return query.getResultList().stream().map(AchievementEntity::toModel).toList();
        });
        return result != null ? result : List.of();
    }

    @Override
    public void addAchievementToPlayer(UUID player, Achievement achievement) {
        DaoUtils.executeInsideTransaction(session -> session.merge(new PlayerAchievementsEntity(player, achievement.getId())));
    }

    @Override
    public Integer idOf(Achievement entity) {
        return entity.getId();
    }
}
