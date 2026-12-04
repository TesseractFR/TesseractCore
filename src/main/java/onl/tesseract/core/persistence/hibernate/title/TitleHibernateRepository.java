package onl.tesseract.core.persistence.hibernate.title;

import onl.tesseract.core.persistence.hibernate.DaoUtils;
import onl.tesseract.core.title.Title;
import onl.tesseract.core.title.TitleRepository;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class TitleHibernateRepository implements TitleRepository {

    public static final TitleHibernateRepository INSTANCE = new TitleHibernateRepository();

    private TitleHibernateRepository() {
    }

    @Override
    public Title save(Title entity) {
        Title saved = DaoUtils.queryInsideTransaction(
                session -> session.merge(TitleEntity.fromModel(entity)).toModel());
        if (saved == null)
            throw new AssertionError();
        return saved;
    }

    @Override
    @Nullable
    public Title getById(String id) {
        return DaoUtils.queryInsideTransaction(
                session -> Objects.requireNonNull(session.get(TitleEntity.class, id)).toModel());
    }

    @Override
    public String idOf(Title entity) {
        return entity.getId();
    }
}
