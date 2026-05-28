package codes.qa.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();
    private static volatile ConfigReader instance;

    static {
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                properties.load(is);
            } else {
                System.err.println("config.properties not found on classpath — using defaults");
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load config.properties: " + e.getMessage());
        }
    }

    private ConfigReader() {}

    public static ConfigReader getInstance() {
        if (instance == null) {
            synchronized (ConfigReader.class) {
                if (instance == null) {
                    instance = new ConfigReader();
                }
            }
        }
        return instance;
    }

    public String getBaseUrl() {
        // ENV var > system property > config file
        String env = System.getenv("QA_API_BASE_URL");
        if (env != null && !env.isBlank()) return env;
        String sys = System.getProperty("base.url");
        if (sys != null && !sys.isBlank()) return sys;
        return properties.getProperty("base.url", "https://restful-booker.herokuapp.com");
    }

    public String getUsername() {
        String env = System.getenv("QA_API_USERNAME");
        if (env != null && !env.isBlank()) return env;
        return properties.getProperty("username", "admin");
    }

    public String getPassword() {
        String env = System.getenv("QA_API_PASSWORD");
        if (env != null && !env.isBlank()) return env;
        return properties.getProperty("password", "password123");
    }

    public int getTimeoutSeconds() {
        String env = System.getenv("QA_API_TIMEOUT_SECONDS");
        if (env != null && !env.isBlank()) return Integer.parseInt(env.trim());
        return Integer.parseInt(properties.getProperty("api.timeout.seconds", "15"));
    }

    public boolean isLogRequests() {
        return Boolean.parseBoolean(properties.getProperty("log.requests", "true"));
    }

    public boolean isLogResponses() {
        return Boolean.parseBoolean(properties.getProperty("log.responses", "true"));
    }

    public String getEnvironment() {
        return properties.getProperty("environment", "local");
    }
}
