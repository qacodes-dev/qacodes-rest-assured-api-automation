package codes.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response shape from POST /booking: { "bookingid": int, "booking": { ...flat booking... } }.
 * Intentionally separate from BookingResponse because the API wraps the object on create
 * but returns the flat object on GET/PUT/PATCH.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateBookingResponse {

    private int bookingid;
    private BookingResponse booking;

    public CreateBookingResponse() {}

    public int getBookingid() { return bookingid; }
    public void setBookingid(int bookingid) { this.bookingid = bookingid; }

    public BookingResponse getBooking() { return booking; }
    public void setBooking(BookingResponse booking) { this.booking = booking; }

    @Override
    public String toString() {
        return "CreateBookingResponse{bookingid=" + bookingid + ", booking=" + booking + "}";
    }
}
