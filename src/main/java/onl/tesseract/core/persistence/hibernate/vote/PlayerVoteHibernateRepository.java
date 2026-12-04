package onl.tesseract.core.persistence.hibernate.vote;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import onl.tesseract.core.persistence.hibernate.DaoUtils;
import onl.tesseract.core.vote.PlayerVote;
import onl.tesseract.core.vote.PlayerVoteRepository;
import onl.tesseract.core.vote.TopVoter;
import org.jetbrains.annotations.Nullable;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class PlayerVoteHibernateRepository implements PlayerVoteRepository {

    public static final PlayerVoteHibernateRepository INSTANCE = new PlayerVoteHibernateRepository();

    private PlayerVoteHibernateRepository() {
    }

    @Override
    @Nullable
    public PlayerVote getLastVote(UUID playerID, String site) {
        return DaoUtils.queryInsideTransaction(session -> {
            var query = session.createQuery(
                    "FROM PlayerVoteEntity p WHERE p.playerID = :playerID ORDER BY date DESC LIMIT 1",
                    PlayerVoteEntity.class);
            query.setParameter("playerID", playerID);
            PlayerVoteEntity vote = query.uniqueResult();
            return vote != null ? vote.toModel() : null;
        });
    }

    @Override
    public List<TopVoter> getTopVotes(int monthDelta) {
        Calendar start = Calendar.getInstance();
        start.set(start.get(Calendar.YEAR), start.get(Calendar.MONTH) - monthDelta, 0, 0, 0, 0);
        Calendar end = Calendar.getInstance();
        end.set(end.get(Calendar.YEAR), end.get(Calendar.MONTH) - monthDelta + 1, 0, 0, 0, 0);

        List<TopVoter> result = DaoUtils.queryInsideTransaction(session -> {
            var query = session.createQuery(
                    "SELECT p.playerID, count(*) FROM PlayerVoteEntity p WHERE p.date BETWEEN :start AND :endd GROUP BY p.playerID ORDER BY count(*) DESC LIMIT 10",
                    Object[].class);
            query.setParameter("start", Timestamp.from(start.toInstant()));
            query.setParameter("endd", Timestamp.from(end.toInstant()));
            return query.getResultList().stream()
                    // count(*) is returned as a Long by Hibernate
                    .map(row -> new TopVoter((UUID) row[0], ((Number) row[1]).intValue()))
                    .toList();
        });
        return result != null ? result : List.of();
    }

    @Override
    public int countVotesBetween(Instant start, Instant end) {
        Integer result = DaoUtils.queryInsideTransaction(session -> {
            var query = session.createQuery(
                    "SELECT count(*) FROM PlayerVoteEntity vote WHERE vote.date BETWEEN :start AND :end",
                    int.class);
            query.setParameter("start", Timestamp.from(start));
            query.setParameter("end", Timestamp.from(end));
            return query.uniqueResult();
        });
        return result != null ? result : 0;
    }

    @Override
    public Collection<PlayerVote> getVotesBetween(Instant start, Instant end) {
        List<PlayerVote> result = DaoUtils.queryInsideTransaction(session -> {
            var query = session.createQuery(
                    "FROM PlayerVoteEntity vote WHERE vote.date BETWEEN :start AND :end",
                    PlayerVoteEntity.class);
            query.setParameter("start", Timestamp.from(start));
            query.setParameter("end", Timestamp.from(end));
            return query.getResultList().stream().map(PlayerVoteEntity::toModel).toList();
        });
        return result != null ? result : List.of();
    }

    @Override
    public long getPlayerVoteCount(@Nullable UUID playerID, @Nullable Instant since, @Nullable String serviceName) {
        Long result = DaoUtils.queryInsideTransaction(session -> {
            CriteriaBuilder builder = session.getCriteriaBuilder();
            CriteriaQuery<Long> query = builder.createQuery(long.class);

            Root<PlayerVoteEntity> root = query.from(PlayerVoteEntity.class);
            query.select(builder.count(root));
            List<Predicate> predicates = new ArrayList<>();
            if (playerID != null)
                predicates.add(builder.equal(root.<UUID>get("playerID"), playerID));
            if (since != null)
                predicates.add(builder.between(root.<Timestamp>get("date"), Timestamp.from(since),
                        Timestamp.from(Instant.now())));
            if (serviceName != null)
                predicates.add(builder.equal(root.<String>get("site").<String>get("serviceName"), serviceName));
            query.where(predicates.toArray(new Predicate[0]));

            return session.createQuery(query).getSingleResult();
        });
        return result != null ? result : 0L;
    }
}
