package codes.qa.api.tests;

import codes.qa.api.base.BaseApiTest;
import codes.qa.api.clients.BookingClient;
import codes.qa.api.models.BookingRequest;
import codes.qa.api.models.BookingResponse;
import codes.qa.api.models.CreateBookingResponse;
import codes.qa.api.utils.DataGenerator;
import codes.qa.api.utils.TokenManager;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Booking CRUD Tests")
class BookingCrudTests extends BaseApiTest {

    private final BookingClient bookingClient = new BookingClient();
    private int createdBookingId = -1;

    @AfterEach
    void cleanup() {
        if (createdBookingId > 0) {
            try {
                bookingClient.deleteBooking(createdBookingId, TokenManager.getToken());
            } catch (Exception e) {
                System.out.println("[Cleanup] Could not delete booking " + createdBookingId + ": " + e.getMessage());
            }
            createdBookingId = -1;
        }
    }

    @Test
    @DisplayName("Create booking returns 200 with booking ID and echoed fields")
    @Description("POST /booking with a valid payload should return 200, assign a bookingid, " +
                 "and echo back all submitted fields nested under 'booking'")
    void createBooking_shouldReturn200WithBookingIdAndEchoedFields() {
        BookingRequest request = DataGenerator.validBooking();

        Response response = createBooking(request);

        assertThat(response.statusCode()).isEqualTo(200);

        CreateBookingResponse created = response.as(CreateBookingResponse.class);

        assertThat(created.getBookingid())
                .as("Booking ID should be a positive integer")
                .isGreaterThan(0);
        createdBookingId = created.getBookingid();

        BookingResponse booking = created.getBooking();
        assertThat(booking.getFirstname()).isEqualTo(request.getFirstname());
        assertThat(booking.getLastname()).isEqualTo(request.getLastname());
        assertThat(booking.getTotalprice()).isEqualTo(request.getTotalprice());
        assertThat(booking.isDepositpaid()).isEqualTo(request.isDepositpaid());
        assertThat(booking.getBookingdates().getCheckin()).isEqualTo(request.getBookingdates().getCheckin());
        assertThat(booking.getBookingdates().getCheckout()).isEqualTo(request.getBookingdates().getCheckout());
        assertThat(booking.getAdditionalneeds()).isEqualTo(request.getAdditionalneeds());
    }

    @Test
    @DisplayName("Get booking by ID returns 200 with flat booking object (no wrapper)")
    @Description("GET /booking/{id} returns the booking at top-level — no 'booking' key wrapper, no 'bookingid' in body. " +
                 "This differs from the create response shape.")
    void getBookingById_shouldReturn200WithFlatObject() {
        BookingRequest request = DataGenerator.validBooking();
        createdBookingId = createAndGetId(request);

        Response response = getBooking(createdBookingId);

        assertThat(response.statusCode()).isEqualTo(200);

        BookingResponse booking = response.as(BookingResponse.class);
        assertThat(booking.getFirstname()).isEqualTo(request.getFirstname());
        assertThat(booking.getLastname()).isEqualTo(request.getLastname());
        assertThat(booking.getTotalprice()).isEqualTo(request.getTotalprice());
        assertThat(booking.isDepositpaid()).isEqualTo(request.isDepositpaid());
        assertThat(booking.getBookingdates()).isNotNull();
        assertThat(booking.getBookingdates().getCheckin()).isEqualTo(request.getBookingdates().getCheckin());
        assertThat(booking.getBookingdates().getCheckout()).isEqualTo(request.getBookingdates().getCheckout());
    }

    @Test
    @DisplayName("Get all bookings returns 200 with list of booking IDs")
    @Description("GET /booking returns an array of {bookingid} objects. We create our own booking " +
                 "and verify it appears in the list — no assumption about a fixed ID.")
    void getAllBookings_shouldReturn200WithBookingIds() {
        BookingRequest request = DataGenerator.validBooking();
        createdBookingId = createAndGetId(request);
        final int idToFind = createdBookingId;

        Response response = bookingClient.getBookingIds();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("bookingid", Integer.class))
                .as("Freshly created booking ID should appear in the list")
                .contains(idToFind);
    }

    @Test
    @DisplayName("Full update (PUT) with cookie auth returns 200 with updated fields")
    @Description("PUT /booking/{id} requires Cookie: token=<token>. Returns 200 with the updated flat booking object.")
    void updateBooking_withCookieAuth_shouldReturn200WithUpdatedFields() {
        BookingRequest original = DataGenerator.validBooking();
        createdBookingId = createAndGetId(original);

        BookingRequest updated = DataGenerator.updatedBooking();
        Response response = updateBooking(createdBookingId, updated);

        assertThat(response.statusCode()).isEqualTo(200);

        BookingResponse result = response.as(BookingResponse.class);
        assertThat(result.getFirstname()).isEqualTo(updated.getFirstname());
        assertThat(result.getLastname()).isEqualTo(updated.getLastname());
        assertThat(result.getTotalprice()).isEqualTo(updated.getTotalprice());
        assertThat(result.isDepositpaid()).isEqualTo(updated.isDepositpaid());
        assertThat(result.getAdditionalneeds()).isEqualTo(updated.getAdditionalneeds());
    }

    @Test
    @DisplayName("Partial update (PATCH) with cookie auth returns 200")
    @Description("PATCH /booking/{id} with cookie auth updates only the supplied fields and returns 200")
    void partialUpdateBooking_withCookieAuth_shouldReturn200() {
        BookingRequest original = DataGenerator.validBooking();
        createdBookingId = createAndGetId(original);

        String newFirstname = "Patched_" + original.getFirstname();
        Map<String, Object> patch = Map.of("firstname", newFirstname);

        Response response = partialUpdateBooking(createdBookingId, patch);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("firstname"))
                .as("Patched firstname should be reflected in response")
                .isEqualTo(newFirstname);
        assertThat(response.jsonPath().getString("lastname"))
                .as("Unpatched lastname should remain unchanged")
                .isEqualTo(original.getLastname());
    }

    @Test
    @DisplayName("Delete booking returns 201 (not 200/204)")
    @Description("DELETE /booking/{id} returns 201 Created — this is the actual API behavior, not a typo. " +
                 "Assert 201 specifically.")
    void deleteBooking_shouldReturn201() {
        createdBookingId = createAndGetId(DataGenerator.validBooking());
        int idToDelete = createdBookingId;

        Response response = deleteBooking(idToDelete);

        assertThat(response.statusCode())
                .as("DELETE returns 201 — the Restful Booker API uses 201 for delete, not 200 or 204")
                .isEqualTo(201);

        // No longer need cleanup since we just deleted it
        createdBookingId = -1;
    }

    @Test
    @DisplayName("Get deleted booking returns 404")
    @Description("After deleting a booking, GET /booking/{id} should return 404")
    void getAfterDelete_shouldReturn404() {
        createdBookingId = createAndGetId(DataGenerator.validBooking());
        int deletedId = createdBookingId;

        bookingClient.deleteBooking(deletedId, TokenManager.getToken());
        createdBookingId = -1;

        Response response = getBooking(deletedId);

        // Restful Booker returns 404 for a deleted booking
        assertThat(response.statusCode())
                .as("Deleted booking should no longer be retrievable")
                .isEqualTo(404);
    }

    // --- Step helpers ---

    @Step("Create a new booking")
    private Response createBooking(BookingRequest request) {
        return bookingClient.createBooking(request);
    }

    @Step("Create booking and return its ID")
    private int createAndGetId(BookingRequest request) {
        return bookingClient.createBooking(request)
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");
    }

    @Step("Get booking by ID: {id}")
    private Response getBooking(int id) {
        return bookingClient.getBookingById(id);
    }

    @Step("Update booking {id} with new data")
    private Response updateBooking(int id, BookingRequest updated) {
        return bookingClient.updateBooking(id, updated, TokenManager.getToken());
    }

    @Step("Partial update booking {id}")
    private Response partialUpdateBooking(int id, Map<String, Object> patch) {
        return bookingClient.partialUpdateBooking(id, patch, TokenManager.getToken());
    }

    @Step("Delete booking {id}")
    private Response deleteBooking(int id) {
        return bookingClient.deleteBooking(id, TokenManager.getToken());
    }
}
