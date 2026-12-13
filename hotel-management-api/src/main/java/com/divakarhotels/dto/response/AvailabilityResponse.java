package com.divakarhotels.dto.response;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AvailabilityResponse", description = "Available rooms for a requested stay.")
public record AvailabilityResponse(
        Long hotelId,
        String hotelName,
        String location,
        Long roomTypeId,
        String roomType,
        Integer maxGuests,
        Integer availableRooms,
        BigDecimal pricePerNight,
        Long numberOfNights,
        BigDecimal totalPrice
) {
}
