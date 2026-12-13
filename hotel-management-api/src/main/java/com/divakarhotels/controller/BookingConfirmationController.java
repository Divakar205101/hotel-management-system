package com.divakarhotels.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.divakarhotels.dto.response.BookingConfirmationResponse;
import com.divakarhotels.security.CustomUserDetails;
import com.divakarhotels.service.BookingConfirmationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/bookings")
public class BookingConfirmationController {

    private final BookingConfirmationService bookingConfirmationService;

    @PostMapping("/{bookingId}/confirm")
    public BookingConfirmationResponse confirmBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return bookingConfirmationService.confirmBooking(bookingId, currentUser);
    }
}
