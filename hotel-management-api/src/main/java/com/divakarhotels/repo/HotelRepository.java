package com.divakarhotels.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import com.divakarhotels.domain.CityStatus;
import com.divakarhotels.domain.Hotel;
import com.divakarhotels.domain.HotelStatus;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    Optional<Hotel> findByHotelCode(String hotelCode);

    List<Hotel> findByCityDetailsCityIdAndStatusAndCityDetailsStatus(
            Long cityId, HotelStatus hotelStatus, CityStatus cityStatus);
}
