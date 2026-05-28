package codes.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Flat booking object returned by GET /booking/{id}, PUT /booking/{id}, PATCH /booking/{id}.
 * Note: this shape has NO bookingid wrapper — it differs from CreateBookingResponse.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingResponse {

    private String firstname;
    private String lastname;
    private int totalprice;
    private boolean depositpaid;
    private BookingDates bookingdates;
    private String additionalneeds;

    public BookingResponse() {}

    public String getFirstname() { return firstname; }
    public void setFirstname(String firstname) { this.firstname = firstname; }

    public String getLastname() { return lastname; }
    public void setLastname(String lastname) { this.lastname = lastname; }

    public int getTotalprice() { return totalprice; }
    public void setTotalprice(int totalprice) { this.totalprice = totalprice; }

    public boolean isDepositpaid() { return depositpaid; }
    public void setDepositpaid(boolean depositpaid) { this.depositpaid = depositpaid; }

    public BookingDates getBookingdates() { return bookingdates; }
    public void setBookingdates(BookingDates bookingdates) { this.bookingdates = bookingdates; }

    public String getAdditionalneeds() { return additionalneeds; }
    public void setAdditionalneeds(String additionalneeds) { this.additionalneeds = additionalneeds; }

    @Override
    public String toString() {
        return "BookingResponse{firstname='" + firstname + "', lastname='" + lastname +
               "', totalprice=" + totalprice + ", depositpaid=" + depositpaid + "}";
    }
}
