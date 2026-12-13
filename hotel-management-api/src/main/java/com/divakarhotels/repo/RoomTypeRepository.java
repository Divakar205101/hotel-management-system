package com.divakarhotels.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.divakarhotels.domain.RoomType;

public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {

    List<RoomType> findByHotelHotelId(Long hotelId);
}
