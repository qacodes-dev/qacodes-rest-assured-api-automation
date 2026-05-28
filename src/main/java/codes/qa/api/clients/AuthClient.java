package codes.qa.api.clients;

import codes.qa.api.models.AuthRequest;
import codes.qa.api.specs.RequestSpecs;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthClient {

    public Response authenticate(String username, String password) {
        return given()
                .spec(RequestSpecs.baseSpec())
                .body(new AuthRequest(username, password))
                .when()
                .post("/auth");
    }
}
