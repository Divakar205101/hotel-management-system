package com.divakarhotels.serviceimpl;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.domain.Hotel;
import com.divakarhotels.domain.HotelStatus;
import com.divakarhotels.domain.Room;
import com.divakarhotels.domain.RoomStatus;
import com.divakarhotels.domain.RoomType;
import com.divakarhotels.dto.response.AvailabilityResponse;
import com.divakarhotels.exceptionhandler.AvailabilityRequestException;
import com.divakarhotels.exceptionhandler.HotelNotFoundException;
import com.divakarhotels.repo.HotelRepository;
import com.divakarhotels.repo.RoomRepository;
import com.divakarhotels.service.AvailabilityService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AvailabilityServiceImpl implements AvailabilityService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final Clock clock = Clock.systemUTC();

    @Override
    public List<AvailabilityResponse> findAvailability(
            Long hotelId,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guests,
            Integer rooms) {
        validateRequest(hotelId, checkIn, checkOut, guests, rooms);

        Hotel hotel = hotelRepository.findById(hotelId)
                .filter(value -> value.getStatus() == HotelStatus.ACTIVE)
                .orElseThrow(() -> new HotelNotFoundException(hotelId));

        long numberOfNights = ChronoUnit.DAYS.between(checkIn, checkOut);
        LocalDateTime now = LocalDateTime.now(clock);

        return hotel.getRoomTypes().stream()
                .filter(roomType -> roomType.getMaxOccupancy() * rooms >= guests)
                .map(roomType -> toAvailability(hotel, roomType, checkIn, checkOut, rooms, numberOfNights, now))
                .filter(response -> response.availableRooms() >= rooms)
                .toList();
    }

    private AvailabilityResponse toAvailability(
            Hotel hotel,
            RoomType roomType,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer rooms,
            long numberOfNights,
            LocalDateTime now) {
        List<Room> availableRooms = roomRepository.findAvailableRooms(
                hotel.getHotelId(), roomType.getRoomTypeId(), checkIn, checkOut, now,
                RoomStatus.AVAILABLE, BookingStatus.CONFIRMED, BookingStatus.HOLD, BookingStatus.PAYMENT_PENDING);
        BigDecimal pricePerNight = roomType.getBaseNightlyRate().multiply(BigDecimal.valueOf(rooms));

        return new AvailabilityResponse(
                hotel.getHotelId(),
                hotel.getHotelName(),
                hotel.getCity() + ", " + hotel.getCountry(),
                roomType.getRoomTypeId(),
                roomType.getTypeName(),
                roomType.getMaxOccupancy(),
                availableRooms.size(),
                pricePerNight,
                numberOfNights,
                pricePerNight.multiply(BigDecimal.valueOf(numberOfNights)));
    }

    private void validateRequest(Long hotelId, LocalDate checkIn, LocalDate checkOut, Integer guests, Integer rooms) {
        if (hotelId == null || hotelId <= 0) {
            throw new AvailabilityRequestException("hotelId must be a positive number");
        }
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new AvailabilityRequestException("checkOut must be after checkIn");
        }
        if (guests == null || guests <= 0) {
            throw new AvailabilityRequestException("guests must be greater than zero");
        }
        if (rooms == null || rooms <= 0) {
            throw new AvailabilityRequestException("rooms must be greater than zero");
        }
    }
}
