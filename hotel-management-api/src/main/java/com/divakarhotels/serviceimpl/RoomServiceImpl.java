package com.divakarhotels.serviceimpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.RoomType;
import com.divakarhotels.dto.response.RoomDetailsResponse;
import com.divakarhotels.exceptionhandler.RoomTypeNotFoundException;
import com.divakarhotels.repo.RoomTypeRepository;
import com.divakarhotels.service.RoomService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private final RoomTypeRepository roomTypeRepository;

    @Override
    public RoomDetailsResponse getRoomTypeDetails(Long roomTypeId) {
        if (roomTypeId == null || roomTypeId <= 0) {
            throw new RoomTypeNotFoundException(roomTypeId);
        }

        RoomType roomType = roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new RoomTypeNotFoundException(roomTypeId));

        return new RoomDetailsResponse(
                roomType.getHotel().getHotelId(),
                roomType.getHotel().getHotelName(),
                roomType.getHotel().getCity() + ", " + roomType.getHotel().getCountry(),
                roomType.getRoomTypeId(),
                roomType.getTypeName(),
                roomType.getDescription(),
                List.of(),
                List.of(),
                roomType.getMaxOccupancy(),
                roomType.getBaseNightlyRate());
    }
}
