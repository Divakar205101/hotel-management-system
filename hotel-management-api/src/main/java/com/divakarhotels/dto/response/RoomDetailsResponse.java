package com.divakarhotels.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record RoomDetailsResponse(
        Long hotelId,
        String hotelName,
        String location,
        Long roomTypeId,
        String roomType,
        String description,
        List<String> imageUrls,
        List<String> amenities,
        Integer maxGuests,
        BigDecimal pricePerNight
) {
}
