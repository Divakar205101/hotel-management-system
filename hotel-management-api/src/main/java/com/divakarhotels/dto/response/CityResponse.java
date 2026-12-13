package com.divakarhotels.dto.response;

public record CityResponse(
        Long cityId,
        String cityName,
        String state,
        String country) {
}
