package codes.qa.api.utils;

import codes.qa.api.clients.AuthClient;
import codes.qa.api.config.ConfigReader;

public class TokenManager {

    private static volatile String token;
    private static final ConfigReader config = ConfigReader.getInstance();
    private static final AuthClient authClient = new AuthClient();

    private TokenManager() {}

    public static synchronized String getToken() {
        if (token == null) {
            token = authClient.authenticate(config.getUsername(), config.getPassword())
                    .then()
                    .statusCode(200)
                    .extract()
                    .path("token");
        }
        return token;
    }

    /** Call to force re-authentication on the next getToken() call. */
    public static synchronized void invalidateToken() {
        token = null;
    }
}
