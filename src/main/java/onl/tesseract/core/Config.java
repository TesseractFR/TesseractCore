package onl.tesseract.core;

import onl.tesseract.lib.exception.ConfigurationException;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.List;

public class Config {

    private static Config instance;

    private Location firstSpawnLocation;
    private String dbHost;
    private String dbDatabase;
    private String dbUsername;
    private String dbPassword;
    private int dbPort;
    private String serverName;
    private String languageRepoBaseUrl;
    private List<String> languageModule;

    private Config(Location firstSpawnLocation, String dbHost, String dbDatabase, String dbUsername,
                   String dbPassword, int dbPort, String serverName, String languageRepoBaseUrl,
                   List<String> languageModule) {
        this.firstSpawnLocation = firstSpawnLocation;
        this.dbHost = dbHost;
        this.dbDatabase = dbDatabase;
        this.dbUsername = dbUsername;
        this.dbPassword = dbPassword;
        this.dbPort = dbPort;
        this.serverName = serverName;
        this.languageRepoBaseUrl = languageRepoBaseUrl;
        this.languageModule = languageModule;
    }

    /**
     * @return The configuration, loaded from plugins/Tesseract/config.yml on first call
     */
    public static synchronized Config getInstance() {
        if (instance == null)
            instance = load();
        return instance;
    }

    /**
     * Same as {@link #getInstance()}. Kept so that Kotlin callers using {@code Config.invoke()} keep compiling.
     */
    public static Config invoke() {
        return getInstance();
    }

    /**
     * Compatibility shim for Java callers written against the former Kotlin companion object
     * ({@code Config.Companion.invoke()}).
     *
     * @deprecated use {@link Config#getInstance()}
     */
    @Deprecated
    public static final Companion Companion = new Companion();

    /**
     * @deprecated use the static methods of {@link Config}
     */
    @Deprecated
    public static final class Companion {
        private Companion() {
        }

        public Config invoke() {
            return Config.getInstance();
        }

        public Config load() {
            return Config.load();
        }

        public Config load(ConfigurationSection yaml) {
            return Config.load(yaml);
        }
    }

    public static Config load() {
        return load(YamlConfiguration.loadConfiguration(new File("plugins/Tesseract/config.yml")));
    }

    public static Config load(ConfigurationSection yaml) {
        String dbHost = require(yaml.getString("db_host"), "db_host");
        String dbDatabase = require(yaml.getString("db_database"), "db_database");
        String dbUsername = require(yaml.getString("db_username"), "db_username");
        String dbPassword = require(yaml.getString("db_password"), "db_password");
        int dbPort = yaml.getInt("db_port");
        Location firstSpawnLocation = require(yaml.getLocation("firstSpawnLocation"), "firstSpawnLocation");
        String serverName = require(yaml.getString("server_name"), "server_name");
        String languageRepoBaseUrl = require(yaml.getString("language_repo_base_url"), "language_repo_base_url");
        List<String> languageModule = yaml.getStringList("language_module");
        return new Config(firstSpawnLocation, dbHost, dbDatabase, dbUsername, dbPassword, dbPort, serverName,
                languageRepoBaseUrl, languageModule);
    }

    private static <T> T require(T value, String key) {
        if (value == null)
            throw new ConfigurationException("Missing config " + key);
        return value;
    }

    public Location getFirstSpawnLocation() {
        return firstSpawnLocation;
    }

    public void setFirstSpawnLocation(Location firstSpawnLocation) {
        this.firstSpawnLocation = firstSpawnLocation;
    }

    public String getDbHost() {
        return dbHost;
    }

    public void setDbHost(String dbHost) {
        this.dbHost = dbHost;
    }

    public String getDbDatabase() {
        return dbDatabase;
    }

    public void setDbDatabase(String dbDatabase) {
        this.dbDatabase = dbDatabase;
    }

    public String getDbUsername() {
        return dbUsername;
    }

    public void setDbUsername(String dbUsername) {
        this.dbUsername = dbUsername;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public void setDbPassword(String dbPassword) {
        this.dbPassword = dbPassword;
    }

    public int getDbPort() {
        return dbPort;
    }

    public void setDbPort(int dbPort) {
        this.dbPort = dbPort;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getLanguageRepoBaseUrl() {
        return languageRepoBaseUrl;
    }

    public void setLanguageRepoBaseUrl(String languageRepoBaseUrl) {
        this.languageRepoBaseUrl = languageRepoBaseUrl;
    }

    public List<String> getLanguageModule() {
        return languageModule;
    }

    public void setLanguageModule(List<String> languageModule) {
        this.languageModule = languageModule;
    }
}
