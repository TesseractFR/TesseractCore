package onl.tesseract.core.persistence.hibernate;

import onl.tesseract.core.Config;
import onl.tesseract.core.persistence.hibernate.achievement.AchievementEntity;
import onl.tesseract.core.persistence.hibernate.achievement.PlayerAchievementsEntity;
import onl.tesseract.core.persistence.hibernate.boutique.TPlayerInfo;
import onl.tesseract.core.persistence.hibernate.dailyConnection.PlayerConnectionDatesEntity;
import onl.tesseract.core.persistence.hibernate.title.TitleEntity;
import onl.tesseract.core.persistence.hibernate.vote.PlayerVoteEntity;
import onl.tesseract.core.persistence.hibernate.vote.PlayerVotePointsEntity;
import onl.tesseract.core.persistence.hibernate.vote.VoteSiteEntity;
import onl.tesseract.core.persistence.hibernate.vote.goal.VoteGoalEntity;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

/**
 * Holds the Hibernate {@link SessionFactory}, built when this class is first used.
 */
public final class HibernateUtil {

    public static final HibernateUtil INSTANCE = new HibernateUtil();

    private final SessionFactory sessionFactory;

    private HibernateUtil() {
        this.sessionFactory = buildSessionFactory();
    }

    public SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = setConfiguration(Config.getInstance());

            // Enregistrer les classes d'entité
            configuration.addAnnotatedClass(TPlayerInfo.class);
            configuration.addAnnotatedClass(AchievementEntity.class);
            configuration.addAnnotatedClass(PlayerAchievementsEntity.class);
            configuration.addAnnotatedClass(PlayerConnectionDatesEntity.class);
            configuration.addAnnotatedClass(TitleEntity.class);
            configuration.addAnnotatedClass(VoteSiteEntity.class);
            configuration.addAnnotatedClass(PlayerVoteEntity.class);
            configuration.addAnnotatedClass(PlayerVotePointsEntity.class);
            configuration.addAnnotatedClass(VoteGoalEntity.class);
            ServiceRegistry serviceRegistry =
                    new StandardServiceRegistryBuilder().applySettings(configuration.getProperties()).build();
            return configuration.buildSessionFactory(serviceRegistry);
        } catch (Exception ex) {
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public Configuration setConfiguration(Config config) {
        Configuration configuration = new Configuration();
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_DRIVER, "com.mysql.cj.jdbc.Driver");
        configuration.setProperty(AvailableSettings.DIALECT, "org.hibernate.dialect.MySQLDialect");
        configuration.setProperty(
                AvailableSettings.JAKARTA_JDBC_URL,
                "jdbc:mysql://" + config.getDbHost() + ":" + config.getDbPort() + "/" + config.getDbDatabase());
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_USER, config.getDbUsername());
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_PASSWORD, config.getDbPassword());

        // Enable Hibernate's automatic session context management
        configuration.setProperty(AvailableSettings.CURRENT_SESSION_CONTEXT_CLASS, "thread");

        // Echo all executed SQL to stdout
        configuration.setProperty(AvailableSettings.SHOW_SQL, "false");
        configuration.setProperty(AvailableSettings.FORMAT_SQL, "true");

        configuration.setProperty(AvailableSettings.HBM2DDL_AUTO, "update");
        return configuration;
    }
}
