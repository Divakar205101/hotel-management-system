package com.divakarhotels.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.divakarhotels.domain.City;
import com.divakarhotels.domain.CityStatus;

public interface CityRepository extends JpaRepository<City, Long> {

    List<City> findByStatusAndCityNameContainingIgnoreCaseOrderByCityNameAsc(
            CityStatus status, String cityName);

    List<City> findByStatusOrderByCityNameAsc(CityStatus status);
}
