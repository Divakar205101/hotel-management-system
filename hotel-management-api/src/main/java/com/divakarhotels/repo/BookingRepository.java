package com.divakarhotels.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.divakarhotels.domain.Booking;
import com.divakarhotels.domain.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select booking from Booking booking where booking.bookingId = :bookingId")
    Optional<Booking> findByIdForUpdate(@Param("bookingId") Long bookingId);

    Optional<Booking> findByBookingReference(String bookingReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select booking from Booking booking where booking.bookingReference = :bookingReference")
    Optional<Booking> findByBookingReferenceForUpdate(@Param("bookingReference") String bookingReference);

    List<Booking> findByUser_IdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByStatus(BookingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select booking from Booking booking where booking.status = :status and booking.holdExpiresAt < :now")
    List<Booking> findExpiredPaymentPendingForUpdate(
            @Param("status") BookingStatus status,
            @Param("now") LocalDateTime now);
}
