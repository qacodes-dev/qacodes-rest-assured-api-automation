package codes.qa.api.specs;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.lessThan;

public class ResponseSpecs {

    private static final long DEFAULT_RESPONSE_TIME_MS = 10_000L;

    public static ResponseSpecification jsonContentType() {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .build();
    }

    public static ResponseSpecification withinResponseTime() {
        return new ResponseSpecBuilder()
                .expectResponseTime(lessThan(DEFAULT_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .build();
    }

    public static ResponseSpecification withinResponseTime(long maxMs) {
        return new ResponseSpecBuilder()
                .expectResponseTime(lessThan(maxMs), TimeUnit.MILLISECONDS)
                .build();
    }
}
