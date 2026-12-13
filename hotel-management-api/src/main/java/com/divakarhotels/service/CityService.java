package com.divakarhotels.service;

import java.util.List;

import com.divakarhotels.dto.response.CityResponse;

public interface CityService {

    List<CityResponse> findActiveCities(String search);
}
