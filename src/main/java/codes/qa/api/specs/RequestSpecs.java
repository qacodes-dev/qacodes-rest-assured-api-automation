package codes.qa.api.specs;

import codes.qa.api.config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RequestSpecs {

    private static final ConfigReader config = ConfigReader.getInstance();

    public static RequestSpecification baseSpec() {
        // Use explicit "application/json" string for Accept — NOT ContentType.JSON.
        // ContentType.JSON expands to "application/json, application/javascript, text/javascript, text/json"
        // and Restful Booker returns 418 when it sees those extra MIME types in Accept.
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(config.getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept("application/json")
                .addFilter(new AllureRestAssured());

        if (config.isLogRequests()) {
            builder.addFilter(new RequestLoggingFilter());
        }
        if (config.isLogResponses()) {
            builder.addFilter(new ResponseLoggingFilter());
        }

        return builder.build();
    }

    /**
     * Spec for write operations (PUT, PATCH, DELETE).
     * Restful Booker requires the token as a Cookie — Authorization: Bearer is rejected with 403.
     */
    public static RequestSpecification authenticatedSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(baseSpec())
                .addCookie("token", token)
                .build();
    }
}
