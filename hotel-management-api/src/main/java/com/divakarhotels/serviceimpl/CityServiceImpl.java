package com.divakarhotels.serviceimpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.City;
import com.divakarhotels.domain.CityStatus;
import com.divakarhotels.dto.response.CityResponse;
import com.divakarhotels.repo.CityRepository;
import com.divakarhotels.service.CityService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;

    @Override
    public List<CityResponse> findActiveCities(String search) {
        List<City> cities = search == null || search.isBlank()
                ? cityRepository.findByStatusOrderByCityNameAsc(CityStatus.ACTIVE)
                : cityRepository.findByStatusAndCityNameContainingIgnoreCaseOrderByCityNameAsc(
                        CityStatus.ACTIVE, search.trim());

        return cities.stream()
                .map(city -> new CityResponse(city.getCityId(), city.getCityName(), city.getState(), city.getCountry()))
                .toList();
    }
}
