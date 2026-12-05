package onl.tesseract.core.persistence.hibernate;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

public class BDDManager {

    private static final Logger log = LoggerFactory.getLogger(BDDManager.class);

    private final BDDConnection bddConnection;

    public BDDManager(String host, int port, String username, String password, @Nullable String database) {
        this.bddConnection = new BDDConnection(new BDD(host, username, password, database, port));
    }

    public BDDConnection getBddConnection() {
        return bddConnection;
    }

    public void close() {
        try {
            bddConnection.close();
        } catch (SQLException throwables) {
            log.error("Failed to close database connection", throwables);
        }
    }
}
