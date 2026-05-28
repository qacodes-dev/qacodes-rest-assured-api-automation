package codes.qa.api.config;

public enum Environment {
    LOCAL("local"),
    DEV("dev"),
    STAGING("staging"),
    PROD("prod");

    private final String value;

    Environment(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Environment fromString(String value) {
        for (Environment env : values()) {
            if (env.value.equalsIgnoreCase(value)) {
                return env;
            }
        }
        return LOCAL;
    }
}
