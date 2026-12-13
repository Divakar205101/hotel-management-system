package com.divakarhotels.serviceimpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.Booking;
import com.divakarhotels.domain.BookingRoom;
import com.divakarhotels.dto.response.BookingHoldResponse;
import com.divakarhotels.exceptionhandler.BookingNotFoundException;
import com.divakarhotels.repo.BookingRepository;
import com.divakarhotels.service.BookingHoldService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingHoldServiceImpl implements BookingHoldService {

    private final BookingRepository bookingRepository;

    @Override
    public BookingHoldResponse getBookingHold(Long bookingId) {
        if (bookingId == null || bookingId <= 0) {
            throw new BookingNotFoundException(bookingId);
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        BookingRoom bookingRoom = booking.getBookingRooms().stream().findFirst().orElse(null);
        BigDecimal pricePerNight = bookingRoom == null ? booking.getTotalAmount()
                : bookingRoom.getNightlyRate();

        return new BookingHoldResponse(
                booking.getBookingId(),
                bookingRoom == null ? null : bookingRoom.getRoom().getHotel().getHotelName(),
                bookingRoom == null ? null : bookingRoom.getRoom().getHotel().getCity() + ", "
                        + bookingRoom.getRoom().getHotel().getCountry(),
                bookingRoom == null ? null : bookingRoom.getRoom().getRoomType().getTypeName(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getGuestCount(),
                ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate()),
                pricePerNight,
                booking.getTotalAmount(),
                booking.getHoldExpiresAt(),
                booking.getStatus());
    }
}
