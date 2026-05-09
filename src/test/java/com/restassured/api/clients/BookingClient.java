package com.restassured.api.clients;

import com.restassured.api.base.RequestSpecFactory;
import com.restassured.api.models.Booking;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BookingClient {
    public Response healthCheck() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get("/ping")
                .then()
                .extract().response();
    }

    public Response getBookingIds() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get("/booking")
                .then()
                .extract().response();
    }

    public Response getBookingById(int bookingId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("bookingId", bookingId)
                .when()
                .get("/booking/{bookingId}")
                .then()
                .extract().response();
    }

    public Response createBooking(Booking booking) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(booking)
                .when()
                .post("/booking")
                .then()
                .extract().response();
    }

    public Response updateBooking(int bookingId, Booking booking, String token) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .cookie("token", token)
                .pathParam("bookingId", bookingId)
                .body(booking)
                .when()
                .put("/booking/{bookingId}")
                .then()
                .extract().response();
    }

    public Response partialUpdateBooking(int bookingId, Booking booking, String token) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .cookie("token", token)
                .pathParam("bookingId", bookingId)
                .body(booking)
                .when()
                .patch("/booking/{bookingId}")
                .then()
                .extract().response();
    }

    public Response deleteBooking(int bookingId, String token) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .cookie("token", token)
                .pathParam("bookingId", bookingId)
                .when()
                .delete("/booking/{bookingId}")
                .then()
                .extract().response();
    }
}
