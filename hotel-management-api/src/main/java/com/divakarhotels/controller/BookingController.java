package com.divakarhotels.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.divakarhotels.dto.response.BookingHoldResponse;
import com.divakarhotels.service.BookingHoldService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/bookings", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Bookings", description = "Booking hold APIs")
public class BookingController {

    private final BookingHoldService bookingHoldService;

    @GetMapping("/{bookingId}/hold")
    @Operation(summary = "Get a booking hold")
    public BookingHoldResponse getBookingHold(@PathVariable Long bookingId) {
        return bookingHoldService.getBookingHold(bookingId);
    }
}
