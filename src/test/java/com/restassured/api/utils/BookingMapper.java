package com.restassured.api.utils;

import com.restassured.api.models.Booking;
import com.restassured.api.models.BookingDates;

import java.util.Map;

public final class BookingMapper {
    private BookingMapper() {}

    public static Booking fromExcelRow(Map<String, String> row) {
        return new Booking(
                row.get("firstname"),
                row.get("lastname"),
                Integer.parseInt(row.get("totalprice")),
                Boolean.parseBoolean(row.get("depositpaid")),
                new BookingDates(row.get("checkin"), row.get("checkout")),
                row.get("additionalneeds")
        );
    }
}
