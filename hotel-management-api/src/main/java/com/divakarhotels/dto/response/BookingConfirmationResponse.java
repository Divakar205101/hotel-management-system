package com.divakarhotels.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.divakarhotels.domain.BookingStatus;

public record BookingConfirmationResponse(
        Long bookingId,
        BookingStatus status,
        String hotelName,
        String roomType,
        LocalDate checkIn,
        LocalDate checkOut,
        Integer guests,
        BigDecimal totalAmount
) {
}
