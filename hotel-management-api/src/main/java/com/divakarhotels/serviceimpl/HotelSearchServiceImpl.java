package com.divakarhotels.serviceimpl;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.domain.CityStatus;
import com.divakarhotels.domain.Hotel;
import com.divakarhotels.domain.HotelStatus;
import com.divakarhotels.domain.Room;
import com.divakarhotels.domain.RoomStatus;
import com.divakarhotels.domain.RoomType;
import com.divakarhotels.dto.response.HotelSearchResponse;
import com.divakarhotels.exceptionhandler.AvailabilityRequestException;
import com.divakarhotels.exceptionhandler.CityNotFoundException;
import com.divakarhotels.repo.CityRepository;
import com.divakarhotels.repo.HotelRepository;
import com.divakarhotels.repo.RoomRepository;
import com.divakarhotels.service.HotelSearchService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HotelSearchServiceImpl implements HotelSearchService {

    private final CityRepository cityRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final Clock clock = Clock.systemUTC();

    @Override
    public List<HotelSearchResponse> search(
            Long cityId,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guests,
            Integer rooms) {
        validateRequest(cityId, checkIn, checkOut, guests, rooms);

        cityRepository.findById(cityId)
                .filter(city -> city.getStatus() == CityStatus.ACTIVE)
                .orElseThrow(() -> new CityNotFoundException(cityId));

        LocalDateTime now = LocalDateTime.now(clock);
        return hotelRepository.findByCityDetailsCityIdAndStatusAndCityDetailsStatus(
                        cityId, HotelStatus.ACTIVE, CityStatus.ACTIVE)
                .stream()
            .map(hotel -> toHotelResponse(hotel, checkIn, checkOut, guests, rooms, now))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    private HotelSearchResponse toHotelResponse(
            Hotel hotel,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guests,
            Integer rooms,
            LocalDateTime now) {
        BigDecimal lowestPrice = null;
        Long lowestPriceRoomTypeId = null;

        for (RoomType roomType : hotel.getRoomTypes()) {
            if (roomType.getMaxOccupancy() * rooms < guests) {
                continue;
            }
            List<Room> availableRooms = roomRepository.findAvailableRooms(
                    hotel.getHotelId(), roomType.getRoomTypeId(), checkIn, checkOut, now,
                    RoomStatus.AVAILABLE, BookingStatus.CONFIRMED, BookingStatus.HOLD,
                    BookingStatus.PAYMENT_PENDING);
            if (availableRooms.size() >= rooms) {
                BigDecimal price = roomType.getBaseNightlyRate().multiply(BigDecimal.valueOf(rooms));
                if (lowestPrice == null || price.compareTo(lowestPrice) < 0) {
                    lowestPrice = price;
                    lowestPriceRoomTypeId = roomType.getRoomTypeId();
                }
            }
        }

        if (lowestPrice == null) {
            return null;
        }

        var city = hotel.getCityDetails();
        return new HotelSearchResponse(
                hotel.getHotelId(),
                hotel.getHotelName(),
                city.getCityId(),
                city.getCityName(),
                city.getState(),
                city.getCountry(),
                hotel.getAddressLine1(),
                lowestPrice,
                lowestPriceRoomTypeId);
    }

    private void validateRequest(Long cityId, LocalDate checkIn, LocalDate checkOut, Integer guests, Integer rooms) {
        if (cityId == null || cityId <= 0) {
            throw new AvailabilityRequestException("cityId must be a positive number");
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
