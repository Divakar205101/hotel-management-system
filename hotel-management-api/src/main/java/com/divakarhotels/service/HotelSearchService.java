package com.divakarhotels.service;

import java.time.LocalDate;
import java.util.List;

import com.divakarhotels.dto.response.HotelSearchResponse;

public interface HotelSearchService {

    List<HotelSearchResponse> search(
            Long cityId,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guests,
            Integer rooms);
}
