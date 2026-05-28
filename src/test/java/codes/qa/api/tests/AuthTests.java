package codes.qa.api.tests;

import codes.qa.api.base.BaseApiTest;
import codes.qa.api.clients.AuthClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Authentication Tests")
class AuthTests extends BaseApiTest {

    private final AuthClient authClient = new AuthClient();

    @Test
    @DisplayName("Valid credentials return 200 with non-empty token")
    @Description("POST /auth with admin/password123 should return HTTP 200 and a token string")
    void validCredentials_shouldReturn200WithToken() {
        Response response = authenticateWithValidCreds();

        assertThat(response.statusCode()).isEqualTo(200);
        String token = response.jsonPath().getString("token");
        assertThat(token)
                .as("Token should be present and non-empty")
                .isNotNull()
                .isNotBlank();
    }

    @Test
    @DisplayName("Invalid credentials return 200 with bad-credentials reason")
    @Description("Restful Booker returns 200 (not 401/403) for bad credentials — " +
                 "the body contains {reason: 'Bad credentials'}. This is intentional API behavior.")
    void invalidCredentials_shouldReturn200WithBadCredentialsReason() {
        // NOTE: The API does NOT return 401/403 for wrong credentials.
        // It returns 200 with {"reason":"Bad credentials"}.
        // This is a deliberate Winteringham design choice to demonstrate improper auth error handling.
        Response response = authClient.authenticate("wrong_user", "wrong_pass");

        assertThat(response.statusCode())
                .as("Even with bad credentials the API returns 200 (not 401)")
                .isEqualTo(200);

        String reason = response.jsonPath().getString("reason");
        assertThat(reason)
                .as("Bad credentials response should contain reason field")
                .isNotNull()
                .isEqualTo("Bad credentials");

        String token = response.jsonPath().getString("token");
        assertThat(token)
                .as("No token should be present for bad credentials")
                .isNull();
    }

    @Test
    @DisplayName("Missing credentials return 200 with bad-credentials reason")
    @Description("Empty username/password also triggers the Bad credentials reason response")
    void missingCredentials_shouldReturn200WithBadCredentialsReason() {
        // Same quirk as above: HTTP 200 with {"reason":"Bad credentials"} rather than 400
        Response response = authClient.authenticate("", "");

        assertThat(response.statusCode()).isEqualTo(200);

        String reason = response.jsonPath().getString("reason");
        assertThat(reason)
                .as("Missing credentials should return reason field")
                .isNotNull()
                .isNotBlank();
    }

    @Step("Authenticate with valid admin credentials")
    private Response authenticateWithValidCreds() {
        return authClient.authenticate(config.getUsername(), config.getPassword());
    }
}
