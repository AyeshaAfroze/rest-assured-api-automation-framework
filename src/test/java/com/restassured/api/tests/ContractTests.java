package com.restassured.api.tests;

import com.restassured.api.clients.BookingClient;
import io.qameta.allure.*;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("API Automation")
@Feature("Contract Testing")
class ContractTests {
    private final BookingClient bookingClient = new BookingClient();

    @Test
    @Tag("regression")
    @Story("Booking response contract")
    @Severity(SeverityLevel.NORMAL)
    void shouldValidateBookingResponseSchema() {
        int bookingId = bookingClient.getBookingIds()
                .then().statusCode(200)
                .extract().jsonPath().getInt("[0].bookingid");

        bookingClient.getBookingById(bookingId)
                .then()
                .statusCode(200)
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
    }
}
