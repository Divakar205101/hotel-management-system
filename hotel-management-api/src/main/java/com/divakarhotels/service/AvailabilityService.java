package com.divakarhotels.service;

import java.time.LocalDate;
import java.util.List;

import com.divakarhotels.dto.response.AvailabilityResponse;

public interface AvailabilityService {

    List<AvailabilityResponse> findAvailability(
            Long hotelId,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guests,
            Integer rooms);
}
