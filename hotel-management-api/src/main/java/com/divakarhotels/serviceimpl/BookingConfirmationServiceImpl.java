package com.divakarhotels.serviceimpl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.Booking;
import com.divakarhotels.domain.BookingRoom;
import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.domain.PaymentStatus;
import com.divakarhotels.dto.response.BookingConfirmationResponse;
import com.divakarhotels.exceptionhandler.BookingConfirmationException;
import com.divakarhotels.exceptionhandler.BookingNotFoundException;
import com.divakarhotels.repo.BookingRepository;
import com.divakarhotels.repo.BookingRoomRepository;
import com.divakarhotels.repo.PaymentRepository;
import com.divakarhotels.security.CustomUserDetails;
import com.divakarhotels.service.BookingConfirmationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingConfirmationServiceImpl implements BookingConfirmationService {

    private final BookingRepository bookingRepository;
    private final BookingRoomRepository bookingRoomRepository;
    private final PaymentRepository paymentRepository;

    @Override
    public BookingConfirmationResponse confirmBooking(Long bookingId, CustomUserDetails currentUser) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        verifyOwner(booking, currentUser);

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            requireSuccessfulPayment(booking);
            return toResponse(booking);
        }
        if (booking.getStatus() != BookingStatus.PAYMENT_PENDING) {
            throw new BookingConfirmationException("Booking is not ready for confirmation");
        }
        if (booking.getHoldExpiresAt() == null || !booking.getHoldExpiresAt().isAfter(LocalDateTime.now())) {
            throw new BookingConfirmationException("Booking hold has expired");
        }

        requireSuccessfulPayment(booking);
        bookingRoomRepository.findByBookingIdForUpdate(bookingId);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());
        booking.setHoldExpiresAt(null);
        return toResponse(bookingRepository.save(booking));
    }

    private void verifyOwner(Booking booking, CustomUserDetails currentUser) {
        if (currentUser == null || booking.getUser() == null
                || !booking.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new BookingConfirmationException("Booking does not belong to the current user");
        }
    }

    private void requireSuccessfulPayment(Booking booking) {
        if (paymentRepository.findByBookingBookingIdAndStatus(booking.getBookingId(), PaymentStatus.SUCCESS).isEmpty()) {
            throw new BookingConfirmationException("A successful payment is required");
        }
    }

    private BookingConfirmationResponse toResponse(Booking booking) {
        BookingRoom bookingRoom = booking.getBookingRooms().stream().findFirst().orElse(null);
        return new BookingConfirmationResponse(
                booking.getBookingId(),
                booking.getStatus(),
                bookingRoom == null ? null : bookingRoom.getRoom().getHotel().getHotelName(),
                bookingRoom == null ? null : bookingRoom.getRoom().getRoomType().getTypeName(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getGuestCount(),
                booking.getTotalAmount());
    }
}
