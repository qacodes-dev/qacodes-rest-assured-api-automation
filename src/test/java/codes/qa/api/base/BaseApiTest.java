package codes.qa.api.base;

import codes.qa.api.config.ConfigReader;
import codes.qa.api.utils.TokenManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

public abstract class BaseApiTest {

    protected static final ConfigReader config = ConfigReader.getInstance();

    private static volatile boolean initialized = false;

    @BeforeAll
    static void setUpSuite() {
        if (!initialized) {
            synchronized (BaseApiTest.class) {
                if (!initialized) {
                    RestAssured.baseURI = config.getBaseUrl();
                    configureTimeouts();
                    waitForApiColdStart();
                    TokenManager.getToken();
                    initialized = true;
                }
            }
        }
    }

    private static void configureTimeouts() {
        int timeoutMs = config.getTimeoutSeconds() * 1000;
        RestAssured.config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)
                        .setParam("http.socket.timeout", timeoutMs));
    }

    /**
     * Polls GET /ping until the API returns 201, up to 10 attempts with 3s between attempts.
     * Restful Booker runs on Heroku and can cold-start — this gate prevents the most common CI flake.
     * NOTE: GET /ping → 201 Created is intentional API behavior, not a mistake.
     */
    private static void waitForApiColdStart() {
        final int maxAttempts = 10;
        final int delayMs = 3000;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                int status = given()
                        .baseUri(config.getBaseUrl())
                        .filter(new AllureRestAssured())
                        .when()
                        .get("/ping")
                        .getStatusCode();

                if (status == 201) {
                    System.out.println("[BaseApiTest] API health check passed on attempt " + attempt);
                    return;
                }
                System.out.println("[BaseApiTest] /ping returned " + status + " on attempt " + attempt + ", retrying...");
            } catch (Exception e) {
                System.out.println("[BaseApiTest] /ping failed on attempt " + attempt + ": " + e.getMessage());
            }

            if (attempt < maxAttempts) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted while waiting for API cold start", ie);
                }
            }
        }

        throw new RuntimeException(
                "API at " + config.getBaseUrl() + " did not return 201 on GET /ping after "
                + maxAttempts + " attempts (" + (maxAttempts * delayMs / 1000) + "s). Aborting tests.");
    }
}
