package com.divakarhotels.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.divakarhotels.domain.BookingStatus;

public record BookingHoldResponse(
        Long bookingId,
        String hotelName,
        String location,
        String roomType,
        LocalDate checkIn,
        LocalDate checkOut,
        Integer guests,
        Long numberOfNights,
        BigDecimal pricePerNight,
        BigDecimal totalAmount,
        LocalDateTime expiresAt,
        BookingStatus status
) {
}
