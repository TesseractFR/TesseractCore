package onl.tesseract.core.persistence.hibernate.vote.goal;

import onl.tesseract.core.persistence.hibernate.DaoUtils;
import onl.tesseract.core.vote.VoteGoalRepository;
import onl.tesseract.core.vote.goal.VoteGoal;
import org.jetbrains.annotations.Nullable;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;

public final class VoteGoalHibernateRepository implements VoteGoalRepository {

    public static final VoteGoalHibernateRepository INSTANCE = new VoteGoalHibernateRepository();

    private VoteGoalHibernateRepository() {
    }

    @Override
    public void create(VoteGoal goal) {
        DaoUtils.executeInsideTransaction(session -> session.persist(toEntity(goal)));
    }

    @Override
    public VoteGoal save(VoteGoal entity) {
        DaoUtils.executeInsideTransaction(session -> session.merge(toEntity(entity)));
        return entity;
    }

    @Override
    public Collection<VoteGoal> getCurrentGoals() {
        return queryGoals("FROM VoteGoalEntity e WHERE e.start <= NOW() AND e.end > NOW()");
    }

    @Override
    public Collection<VoteGoal> getAll() {
        return queryGoals("FROM VoteGoalEntity");
    }

    private static List<VoteGoal> queryGoals(String hql) {
        List<VoteGoal> result = DaoUtils.queryInsideTransaction(session ->
                session.createQuery(hql, VoteGoalEntity.class).getResultList().stream()
                        .map(VoteGoalEntity::toModel)
                        .toList());
        return result != null ? result : List.of();
    }

    @Override
    @Nullable
    public VoteGoal getById(Integer id) {
        return DaoUtils.queryInsideTransaction(session -> {
            VoteGoalEntity goal = session.find(VoteGoalEntity.class, id);
            return goal != null ? goal.toModel() : null;
        });
    }

    @Override
    public Integer idOf(VoteGoal entity) {
        return entity.id();
    }

    private static VoteGoalEntity toEntity(VoteGoal goal) {
        return new VoteGoalEntity(
                goal.id(),
                Timestamp.from(goal.start()),
                Timestamp.from(goal.end()),
                goal.requiredQuantity(),
                goal.reward().getType().getName(),
                goal.reward().serialize());
    }
}
