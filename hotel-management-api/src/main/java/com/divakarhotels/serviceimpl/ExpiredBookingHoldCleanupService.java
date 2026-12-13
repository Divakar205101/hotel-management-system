package com.divakarhotels.serviceimpl;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.Booking;
import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.repo.BookingRepository;
import com.divakarhotels.repo.BookingRoomRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExpiredBookingHoldCleanupService {

    private final BookingRepository bookingRepository;
    private final BookingRoomRepository bookingRoomRepository;
    private final Clock clock = Clock.systemUTC();

    @Scheduled(fixedDelayString = "${application.booking-hold.cleanup-ms:60000}")
    @Transactional
    public int expireBookingHolds() {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Booking> expiredBookings = bookingRepository.findExpiredPaymentPendingForUpdate(
                BookingStatus.PAYMENT_PENDING, now);

        for (Booking booking : expiredBookings) {
            bookingRoomRepository.deleteByBookingBookingId(booking.getBookingId());
            booking.getBookingRooms().clear();
            booking.setStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);
        }
        return expiredBookings.size();
    }
}
