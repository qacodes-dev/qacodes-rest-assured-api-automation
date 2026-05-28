package codes.qa.api.clients;

import codes.qa.api.models.BookingRequest;
import codes.qa.api.specs.RequestSpecs;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingClient {

    public Response createBooking(BookingRequest booking) {
        return given()
                .spec(RequestSpecs.baseSpec())
                .body(booking)
                .when()
                .post("/booking");
    }

    public Response getBookingById(int id) {
        return given()
                .spec(RequestSpecs.baseSpec())
                .when()
                .get("/booking/{id}", id);
    }

    public Response getBookingIds() {
        return given()
                .spec(RequestSpecs.baseSpec())
                .when()
                .get("/booking");
    }

    public Response updateBooking(int id, BookingRequest booking, String token) {
        return given()
                .spec(RequestSpecs.authenticatedSpec(token))
                .body(booking)
                .when()
                .put("/booking/{id}", id);
    }

    public Response partialUpdateBooking(int id, Map<String, Object> updates, String token) {
        return given()
                .spec(RequestSpecs.authenticatedSpec(token))
                .body(updates)
                .when()
                .patch("/booking/{id}", id);
    }

    public Response deleteBooking(int id, String token) {
        return given()
                .spec(RequestSpecs.authenticatedSpec(token))
                .when()
                .delete("/booking/{id}", id);
    }
}
