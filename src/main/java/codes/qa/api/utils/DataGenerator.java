package codes.qa.api.utils;

import codes.qa.api.models.BookingDates;
import codes.qa.api.models.BookingRequest;

import java.util.Random;
import java.util.UUID;

public class DataGenerator {

    private static final Random random = new Random();

    private DataGenerator() {}

    /** Unique booking with random name/price so parallel test runs don't collide on the shared API. */
    public static BookingRequest validBooking() {
        return BookingRequest.builder()
                .firstname("Test" + randomSuffix())
                .lastname("User" + randomSuffix())
                .totalprice(random.nextInt(450) + 50)
                .depositpaid(true)
                .bookingdates(new BookingDates("2025-06-01", "2025-06-07"))
                .additionalneeds("Breakfast")
                .build();
    }

    /** Booking with a different name to verify update operations changed the field. */
    public static BookingRequest updatedBooking() {
        return BookingRequest.builder()
                .firstname("Updated" + randomSuffix())
                .lastname("Guest" + randomSuffix())
                .totalprice(random.nextInt(450) + 50)
                .depositpaid(false)
                .bookingdates(new BookingDates("2025-09-10", "2025-09-15"))
                .additionalneeds("Dinner")
                .build();
    }

    /**
     * Booking payload missing firstname.
     * The API returns 500 Internal Server Error (not 400) when firstname is missing.
     * This documents a deliberate Restful Booker quirk: missing input validation causes a server crash.
     */
    public static BookingRequest bookingWithMissingFirstname() {
        return BookingRequest.builder()
                .lastname("NoFirstname" + randomSuffix())
                .totalprice(100)
                .depositpaid(true)
                .bookingdates(new BookingDates("2025-07-01", "2025-07-05"))
                .additionalneeds("None")
                .build();
    }

    /**
     * Booking with logically invalid dates (checkout before checkin).
     * The API does NOT reject this — it persists without date-range validation.
     */
    public static BookingRequest bookingWithInvalidDates() {
        return BookingRequest.builder()
                .firstname("Invalid" + randomSuffix())
                .lastname("Dates" + randomSuffix())
                .totalprice(200)
                .depositpaid(true)
                .bookingdates(new BookingDates("2025-12-31", "2025-01-01"))
                .additionalneeds("None")
                .build();
    }

    /** Booking with a very high price to exercise boundary values. */
    public static BookingRequest bookingWithHighPrice() {
        return BookingRequest.builder()
                .firstname("High" + randomSuffix())
                .lastname("Roller" + randomSuffix())
                .totalprice(99999)
                .depositpaid(true)
                .bookingdates(new BookingDates("2025-08-01", "2025-08-31"))
                .additionalneeds("Suite upgrade")
                .build();
    }

    private static String randomSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 6);
    }
}
