package onl.tesseract.core.persistence.hibernate.vote;

import onl.tesseract.core.persistence.hibernate.DaoUtils;
import onl.tesseract.core.vote.VoteSite;
import onl.tesseract.core.vote.VoteSiteRepository;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class VoteSiteHibernateRepository implements VoteSiteRepository {

    public static final VoteSiteHibernateRepository INSTANCE = new VoteSiteHibernateRepository();

    private VoteSiteHibernateRepository() {
    }

    @Override
    public List<VoteSite> getAll() {
        List<VoteSite> result = DaoUtils.queryInsideTransaction(session ->
                session.createQuery("FROM VoteSiteEntity", VoteSiteEntity.class).getResultList().stream()
                        .map(VoteSiteEntity::toModel)
                        .toList());
        return result != null ? result : List.of();
    }

    @Override
    @Nullable
    public VoteSite getById(String id) {
        return DaoUtils.queryInsideTransaction(session -> {
            VoteSiteEntity entity = session.find(VoteSiteEntity.class, id);
            return entity != null ? entity.toModel() : null;
        });
    }

    @Override
    public String idOf(VoteSite entity) {
        return entity.getServiceName();
    }
}
