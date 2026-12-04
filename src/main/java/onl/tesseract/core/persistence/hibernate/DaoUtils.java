package onl.tesseract.core.persistence.hibernate;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Helpers to run Hibernate operations inside a session and a transaction.
 */
public final class DaoUtils {

    public static final Logger log = LoggerFactory.getLogger(DaoUtils.class);

    private DaoUtils() {
    }

    /**
     * Run the action inside a new session and transaction, then commit the transaction.
     * Any exception is logged and the transaction is rolled back.
     */
    public static void executeInsideTransaction(Consumer<Session> action) {
        Transaction transaction = null;
        try {
            try (Session session = HibernateUtil.INSTANCE.getSessionFactory().openSession()) {
                transaction = session.beginTransaction();
                action.accept(session);
                transaction.commit();
            }
        } catch (Exception e) {
            log.error("Error executing inside transaction", e);
            if (transaction != null)
                transaction.rollback();
        }
    }

    /**
     * Run the action inside a new session and transaction, commit the transaction, then return the result.
     * Any exception is logged, the transaction is rolled back and {@code null} is returned.
     *
     * @return The result of the action, or {@code null} if an exception occurred
     */
    @Nullable
    public static <T> T saveInsideTransaction(Function<Session, T> action) {
        Transaction transaction = null;
        try {
            try (Session session = HibernateUtil.INSTANCE.getSessionFactory().openSession()) {
                transaction = session.beginTransaction();
                T result = action.apply(session);
                transaction.commit();
                return result;
            }
        } catch (Exception e) {
            log.error("Error executing inside transaction", e);
            if (transaction != null && transaction.isActive())
                transaction.rollback();
        }
        return null;
    }

    /**
     * Run the action inside a new session and transaction and return its result.
     * <p>
     * The transaction is <b>not</b> committed: the session is closed as soon as the result is computed.
     * This reproduces exactly the behaviour of the former Kotlin implementation, where the value was
     * returned from inside the transaction block (non-local return), skipping the commit.
     * Any exception is logged, the transaction is rolled back and {@code null} is returned.
     *
     * @return The result of the action, or {@code null} if an exception occurred
     */
    @Nullable
    public static <T> T queryInsideTransaction(Function<Session, T> action) {
        Transaction transaction = null;
        try {
            try (Session session = HibernateUtil.INSTANCE.getSessionFactory().openSession()) {
                transaction = session.beginTransaction();
                return action.apply(session);
            }
        } catch (Exception e) {
            log.error("Error executing inside transaction", e);
            if (transaction != null)
                transaction.rollback();
        }
        return null;
    }

    public static <T> List<T> loadAll(Class<T> type, Session session) {
        CriteriaBuilder builder = session.getCriteriaBuilder();
        CriteriaQuery<T> criteria = builder.createQuery(type);
        criteria.from(type);
        return session.createQuery(criteria).getResultList();
    }
}
