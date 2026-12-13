package com.divakarhotels.repo;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.divakarhotels.domain.BookingRoom;
import com.divakarhotels.domain.BookingStatus;

import jakarta.persistence.LockModeType;

public interface BookingRoomRepository extends JpaRepository<BookingRoom, Long> {

  void deleteByBookingBookingId(Long bookingId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select bookingRoom from BookingRoom bookingRoom join fetch bookingRoom.room where bookingRoom.booking.bookingId = :bookingId")
  java.util.List<BookingRoom> findByBookingIdForUpdate(@Param("bookingId") Long bookingId);

    @Query("""
            select case when count(bookingRoom) > 0 then true else false end
            from BookingRoom bookingRoom
            join bookingRoom.booking booking
            where bookingRoom.room.roomId = :roomId
              and (
                  booking.status = :confirmedStatus
                  or (booking.status = :holdStatus and booking.holdExpiresAt > :now)
                  or (booking.status = :paymentPendingStatus and booking.holdExpiresAt > :now)
              )
              and bookingRoom.checkInDate < :requestedCheckOut
              and bookingRoom.checkOutDate > :requestedCheckIn
            """)
    boolean existsBlockingBooking(
            @Param("roomId") Long roomId,
            @Param("requestedCheckIn") LocalDate requestedCheckIn,
            @Param("requestedCheckOut") LocalDate requestedCheckOut,
            @Param("now") LocalDateTime now,
            @Param("confirmedStatus") BookingStatus confirmedStatus,
            @Param("holdStatus") BookingStatus holdStatus,
            @Param("paymentPendingStatus") BookingStatus paymentPendingStatus);
}
