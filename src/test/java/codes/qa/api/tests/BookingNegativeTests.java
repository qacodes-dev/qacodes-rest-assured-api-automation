package codes.qa.api.tests;

import codes.qa.api.base.BaseApiTest;
import codes.qa.api.clients.BookingClient;
import codes.qa.api.models.BookingRequest;
import codes.qa.api.specs.RequestSpecs;
import codes.qa.api.utils.DataGenerator;
import codes.qa.api.utils.TokenManager;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Booking Negative Tests")
class BookingNegativeTests extends BaseApiTest {

    private final BookingClient bookingClient = new BookingClient();
    private int createdBookingId = -1;

    @AfterEach
    void cleanup() {
        if (createdBookingId > 0) {
            try {
                bookingClient.deleteBooking(createdBookingId, TokenManager.getToken());
            } catch (Exception ignored) {}
            createdBookingId = -1;
        }
    }

    @Test
    @DisplayName("Create booking with missing firstname — API returns 500 (server error)")
    @Description("Restful Booker crashes with a 500 Internal Server Error when firstname is omitted. " +
                 "A proper API should return 400 Bad Request with a validation message. " +
                 "This is a deliberate Winteringham bug demonstrating missing input validation.")
    void createBooking_missingFirstname_shouldReturn500() {
        // API QUIRK: Missing firstname causes a 500 Internal Server Error instead of 400 Bad Request.
        // The server-side code fails trying to process a null firstname rather than validating up front.
        // Documented to show the absence of proper input validation.
        BookingRequest request = DataGenerator.bookingWithMissingFirstname();
        Response response = bookingClient.createBooking(request);

        assertThat(response.statusCode())
                .as("API crashes with 500 on missing firstname instead of returning 400 (known quirk)")
                .isEqualTo(500);
    }

    @Test
    @DisplayName("Create booking with invalid dates — API accepts without validation")
    @Description("Checkout date before checkin is accepted by Restful Booker without validation (returns 200). " +
                 "Documents the absence of date-range validation.")
    void createBooking_invalidDates_shouldReturn200WithoutValidation() {
        // API QUIRK: checkout (2025-01-01) is before checkin (2025-12-31) — logically invalid.
        // The API persists this without any date-range check and returns 200.
        BookingRequest request = DataGenerator.bookingWithInvalidDates();
        Response response = bookingClient.createBooking(request);

        assertThat(response.statusCode())
                .as("API does not validate date range — returns 200 for logically invalid dates (known quirk)")
                .isEqualTo(200);

        createdBookingId = response.jsonPath().getInt("bookingid");
        assertThat(createdBookingId).isGreaterThan(0);
    }

    @Test
    @DisplayName("Update booking without auth token returns 403")
    @Description("PUT /booking/{id} without a Cookie token header should be rejected with 403 Forbidden")
    void updateBooking_withoutAuth_shouldReturn403() {
        createdBookingId = createBookingAndGetId();

        // No cookie — use baseSpec only
        Response response = given()
                .spec(RequestSpecs.baseSpec())
                .body(DataGenerator.updatedBooking())
                .when()
                .put("/booking/{id}", createdBookingId);

        assertThat(response.statusCode())
                .as("Update without auth token should return 403")
                .isEqualTo(403);
    }

    @Test
    @DisplayName("Delete booking without auth token returns 403")
    @Description("DELETE /booking/{id} without a Cookie token header should be rejected with 403 Forbidden")
    void deleteBooking_withoutAuth_shouldReturn403() {
        createdBookingId = createBookingAndGetId();

        Response response = given()
                .spec(RequestSpecs.baseSpec())
                .when()
                .delete("/booking/{id}", createdBookingId);

        assertThat(response.statusCode())
                .as("Delete without auth token should return 403")
                .isEqualTo(403);
    }

    @Test
    @DisplayName("Update booking with Bearer token header returns 403 (must use Cookie)")
    @Description("Restful Booker ONLY accepts the token as a Cookie (Cookie: token=<value>). " +
                 "Sending it as Authorization: Bearer <token> is rejected with 403. " +
                 "This demonstrates the cookie-auth requirement and is a common gotcha.")
    void updateBooking_withBearerTokenHeader_shouldReturn403() {
        createdBookingId = createBookingAndGetId();
        String token = TokenManager.getToken();

        // GOTCHA: Using standard Bearer auth header instead of the required cookie — WILL 403
        Response response = given()
                .spec(RequestSpecs.baseSpec())
                .header("Authorization", "Bearer " + token)
                .body(DataGenerator.updatedBooking())
                .when()
                .put("/booking/{id}", createdBookingId);

        assertThat(response.statusCode())
                .as("Bearer header auth is NOT supported — API requires Cookie: token=<value>. " +
                    "Authorization: Bearer returns 403.")
                .isEqualTo(403);
    }

    @Test
    @DisplayName("Partial update without auth token returns 403")
    @Description("PATCH /booking/{id} without Cookie token should return 403")
    void partialUpdateBooking_withoutAuth_shouldReturn403() {
        createdBookingId = createBookingAndGetId();

        Response response = given()
                .spec(RequestSpecs.baseSpec())
                .body(Map.of("firstname", "NoAuth"))
                .when()
                .patch("/booking/{id}", createdBookingId);

        assertThat(response.statusCode())
                .as("Partial update without auth should return 403")
                .isEqualTo(403);
    }

    @Test
    @DisplayName("Get booking with non-existing ID returns 404")
    @Description("GET /booking/{id} for an ID that doesn't exist should return 404")
    void getBooking_nonExistingId_shouldReturn404() {
        // Use a very large ID that is highly unlikely to exist on the shared API
        int nonExistingId = Integer.MAX_VALUE;

        Response response = bookingClient.getBookingById(nonExistingId);

        assertThat(response.statusCode())
                .as("Non-existing booking ID should return 404")
                .isEqualTo(404);
    }

    @Test
    @DisplayName("Get booking with invalid (string) ID format returns 404")
    @Description("Providing a non-numeric path segment returns 404 from Restful Booker")
    void getBooking_invalidIdFormat_shouldReturn404() {
        Response response = given()
                .spec(RequestSpecs.baseSpec())
                .when()
                .get("/booking/not-a-number");

        // Restful Booker returns 404 for non-numeric path segments
        assertThat(response.statusCode())
                .as("Invalid (non-numeric) booking ID should return 404")
                .isEqualTo(404);
    }

    private int createBookingAndGetId() {
        return bookingClient.createBooking(DataGenerator.validBooking())
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");
    }
}
