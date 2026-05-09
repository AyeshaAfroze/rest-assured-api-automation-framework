package com.restassured.api.clients;

import com.restassured.api.base.RequestSpecFactory;
import com.restassured.api.models.AuthRequest;
import com.restassured.api.models.AuthResponse;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthClient {
    public Response createToken(AuthRequest authRequest) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(authRequest)
                .when()
                .post("/auth")
                .then()
                .extract().response();
    }

    public String getAdminToken(String username, String password) {
        return createToken(new AuthRequest(username, password))
                .then()
                .statusCode(200)
                .extract().as(AuthResponse.class)
                .token();
    }
}
