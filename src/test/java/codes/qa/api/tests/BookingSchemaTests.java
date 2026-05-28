package codes.qa.api.tests;

import codes.qa.api.base.BaseApiTest;
import codes.qa.api.clients.AuthClient;
import codes.qa.api.clients.BookingClient;
import codes.qa.api.models.AuthRequest;
import codes.qa.api.utils.DataGenerator;
import codes.qa.api.utils.TokenManager;
import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

@DisplayName("Booking JSON Schema Tests")
class BookingSchemaTests extends BaseApiTest {

    private final BookingClient bookingClient = new BookingClient();
    private final AuthClient authClient = new AuthClient();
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
    @DisplayName("GET /booking/{id} response matches booking-response-schema.json")
    @Description("The flat booking object from GET /booking/{id} must conform to booking-response-schema.json — " +
                 "validates field names, types, and required properties (firstname, lastname, totalprice, " +
                 "depositpaid, bookingdates.checkin, bookingdates.checkout)")
    void getBookingById_responseShouldMatchSchema() {
        createdBookingId = bookingClient.createBooking(DataGenerator.validBooking())
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        bookingClient.getBookingById(createdBookingId)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking-response-schema.json"));
    }

    @Test
    @DisplayName("PUT /booking/{id} response matches booking-response-schema.json")
    @Description("Full update (PUT) response must also conform to the booking schema since it returns " +
                 "the same flat object shape as GET")
    void updateBooking_responseShouldMatchSchema() {
        createdBookingId = bookingClient.createBooking(DataGenerator.validBooking())
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        bookingClient.updateBooking(createdBookingId, DataGenerator.updatedBooking(), TokenManager.getToken())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking-response-schema.json"));
    }

    @Test
    @DisplayName("Auth bad-credentials response matches error-response-schema.json")
    @Description("POST /auth with invalid credentials returns {reason: 'Bad credentials'} — " +
                 "validates this error shape against error-response-schema.json. " +
                 "Note: status is 200 not 401 (deliberate API quirk).")
    void authBadCredentials_responseShouldMatchErrorSchema() {
        authClient.authenticate("invalid_user", "invalid_pass")
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/error-response-schema.json"));
    }

    @Test
    @DisplayName("PATCH /booking/{id} response matches booking-response-schema.json")
    @Description("Partial update (PATCH) response must also conform to the booking schema")
    void partialUpdateBooking_responseShouldMatchSchema() {
        createdBookingId = bookingClient.createBooking(DataGenerator.validBooking())
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        bookingClient.partialUpdateBooking(
                        createdBookingId,
                        java.util.Map.of("additionalneeds", "Lunch"),
                        TokenManager.getToken())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking-response-schema.json"));
    }
}
