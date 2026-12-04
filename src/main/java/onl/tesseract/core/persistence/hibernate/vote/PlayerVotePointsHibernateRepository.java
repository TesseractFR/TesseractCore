package onl.tesseract.core.persistence.hibernate.vote;

import onl.tesseract.core.persistence.hibernate.DaoUtils;
import onl.tesseract.core.vote.PlayerVotePoints;
import onl.tesseract.core.vote.PlayerVotePointsRepository;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class PlayerVotePointsHibernateRepository implements PlayerVotePointsRepository {

    public static final PlayerVotePointsHibernateRepository INSTANCE = new PlayerVotePointsHibernateRepository();

    private PlayerVotePointsHibernateRepository() {
    }

    @Override
    public void removePoints(UUID playerID, int amount) {
        DaoUtils.executeInsideTransaction(session -> {
            PlayerVotePointsEntity entity = session.find(PlayerVotePointsEntity.class, playerID);
            if (entity == null)
                return;
            entity.setAmount(entity.getAmount() - amount);
            session.merge(entity);
        });
    }

    @Override
    public PlayerVotePoints save(PlayerVotePoints entity) {
        PlayerVotePoints saved = DaoUtils.queryInsideTransaction(
                session -> session.merge(PlayerVotePointsEntity.fromModel(entity)).toModel());
        if (saved == null)
            throw new AssertionError();
        return saved;
    }

    @Override
    @Nullable
    public PlayerVotePoints getById(UUID id) {
        return DaoUtils.queryInsideTransaction(session -> {
            PlayerVotePointsEntity entity = session.find(PlayerVotePointsEntity.class, id);
            return entity != null ? entity.toModel() : null;
        });
    }

    @Override
    public UUID idOf(PlayerVotePoints entity) {
        return entity.getPlayerID();
    }
}
