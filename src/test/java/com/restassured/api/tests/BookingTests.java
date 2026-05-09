package com.restassured.api.tests;

import com.restassured.api.base.TestConfig;
import com.restassured.api.clients.AuthClient;
import com.restassured.api.clients.BookingClient;
import com.restassured.api.models.Booking;
import com.restassured.api.models.CreateBookingResponse;
import com.restassured.api.utils.BookingMapper;
import com.restassured.api.utils.ExcelReader;
import io.qameta.allure.*;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("API Automation")
@Feature("Booking CRUD")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BookingTests {
    private final BookingClient bookingClient = new BookingClient();
    private static String token;

    @BeforeAll
    static void setupToken() {
        token = new AuthClient().getAdminToken(
                TestConfig.adminUsername(),
                TestConfig.adminPassword()
        );
    }

    static Stream<Map<String, String>> bookingData() {
        return ExcelReader.readSheet("data/booking-test-data.xlsx", "Bookings").stream();
    }

    @Test
    @Order(1)
    @Tag("smoke")
    @Story("API health check")
    @Severity(SeverityLevel.CRITICAL)
    void shouldReturnCreatedForPingEndpoint() {
        bookingClient.healthCheck().then().statusCode(201);
    }

    @Test
    @Order(2)
    @Tag("smoke")
    @Story("Get all booking IDs")
    @Severity(SeverityLevel.CRITICAL)
    void shouldReturnBookingIds() {
        var response = bookingClient.getBookingIds();

        response.then().statusCode(200);
        assertThat(response.jsonPath().getList("bookingid"), is(not(empty())));
    }

    @ParameterizedTest(name = "Create and validate booking from Excel row: {0}")
    @MethodSource("bookingData")
    @Order(3)
    @Tag("regression")
    @Story("Create booking with Excel data")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateBookingUsingExcelData(Map<String, String> row) {
        Booking booking = BookingMapper.fromExcelRow(row);

        var createResponse = bookingClient.createBooking(booking);
        createResponse.then().statusCode(200);

        CreateBookingResponse created = createResponse.as(CreateBookingResponse.class);
        assertThat(created.bookingId(), greaterThan(0));
        assertThat(created.booking().firstname(), equalTo(booking.firstname()));
        assertThat(created.booking().lastname(), equalTo(booking.lastname()));

        var getResponse = bookingClient.getBookingById(created.bookingId());
        getResponse.then()
                .statusCode(200)
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
        assertThat(getResponse.as(Booking.class).firstname(), equalTo(booking.firstname()));

        bookingClient.deleteBooking(created.bookingId(), token).then().statusCode(anyOf(is(200), is(201)));
    }

    @Test
    @Order(4)
    @Tag("regression")
    @Story("Update booking end-to-end")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateUpdatePatchAndDeleteBooking() {
        Booking originalBooking = new Booking(
                "", "Tester", 350, true,
                new com.restassured.api.models.BookingDates("2026-07-01", "2026-07-05"),
                "Breakfast"
        );
        int bookingId = bookingClient.createBooking(originalBooking)
                .then().statusCode(200)
                .extract().as(CreateBookingResponse.class)
                .bookingId();

        Booking updatedBooking = new Booking(
                "Senior", "SQA", 500, false,
                new com.restassured.api.models.BookingDates("2026-08-01", "2026-08-10"),
                "Late checkout"
        );
        var updateResponse = bookingClient.updateBooking(bookingId, updatedBooking, token);
        updateResponse.then().statusCode(200);
        assertThat(updateResponse.as(Booking.class).firstname(), equalTo("Senior"));
        assertThat(updateResponse.as(Booking.class).additionalneeds(), equalTo("Late checkout"));

        Booking patchPayload = new Booking("Lead", null, null, null, null, null);
        var patchResponse = bookingClient.partialUpdateBooking(bookingId, patchPayload, token);
        patchResponse.then().statusCode(200);
        assertThat(patchResponse.as(Booking.class).firstname(), equalTo("Lead"));

        bookingClient.deleteBooking(bookingId, token).then().statusCode(anyOf(is(200), is(201)));
        bookingClient.getBookingById(bookingId).then().statusCode(404);
    }

    @Test
    @Order(5)
    @Tag("regression")
    @Story("Authorization validation")
    @Severity(SeverityLevel.NORMAL)
    void shouldNotDeleteBookingWithoutToken() {
        Booking booking = new Booking(
                "NoToken", "Delete", 200, true,
                new com.restassured.api.models.BookingDates("2026-09-01", "2026-09-03"),
                "None"
        );
        int bookingId = bookingClient.createBooking(booking)
                .then().statusCode(200)
                .extract().as(CreateBookingResponse.class)
                .bookingId();

        bookingClient.deleteBooking(bookingId, "invalid-token").then().statusCode(403);
        bookingClient.deleteBooking(bookingId, token).then().statusCode(anyOf(is(200), is(201)));
    }
}
