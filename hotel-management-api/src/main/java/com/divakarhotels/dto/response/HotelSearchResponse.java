package com.divakarhotels.dto.response;

import java.math.BigDecimal;

public record HotelSearchResponse(
        Long hotelId,
        String hotelName,
        Long cityId,
        String cityName,
        String state,
        String country,
        String address,
        BigDecimal pricePerNight,
        Long representativeRoomTypeId) {
}
