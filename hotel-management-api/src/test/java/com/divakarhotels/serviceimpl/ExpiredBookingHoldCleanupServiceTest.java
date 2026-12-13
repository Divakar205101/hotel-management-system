package com.divakarhotels.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.divakarhotels.domain.Booking;
import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.repo.BookingRepository;
import com.divakarhotels.repo.BookingRoomRepository;

@ExtendWith(MockitoExtension.class)
class ExpiredBookingHoldCleanupServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private BookingRoomRepository bookingRoomRepository;

    @InjectMocks
    private ExpiredBookingHoldCleanupService cleanupService;

    private Booking booking;

    @BeforeEach
    void setUp() {
        booking = Booking.builder()
                .bookingId(10L)
                .status(BookingStatus.PAYMENT_PENDING)
                .holdExpiresAt(LocalDateTime.now().minusMinutes(1))
                .build();
    }

    @Test
    void activeHoldIsNotReturnedForCleanup() {
        when(bookingRepository.findExpiredPaymentPendingForUpdate(any(), any())).thenReturn(List.of());

        assertEquals(0, cleanupService.expireBookingHolds());
        verify(bookingRoomRepository, never()).deleteByBookingBookingId(any());
    }

    @Test
    void expiredHoldIsMarkedExpiredAndInventoryReleased() {
        when(bookingRepository.findExpiredPaymentPendingForUpdate(any(), any())).thenReturn(List.of(booking));

        assertEquals(1, cleanupService.expireBookingHolds());

        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
        verify(bookingRoomRepository).deleteByBookingBookingId(10L);
        verify(bookingRepository).save(booking);
    }

    @Test
    void runningCleanupTwiceDoesNotReleaseInventoryTwice() {
        when(bookingRepository.findExpiredPaymentPendingForUpdate(any(), any()))
                .thenReturn(List.of(booking), List.of());

        cleanupService.expireBookingHolds();
        cleanupService.expireBookingHolds();

        verify(bookingRoomRepository).deleteByBookingBookingId(10L);
    }
}
