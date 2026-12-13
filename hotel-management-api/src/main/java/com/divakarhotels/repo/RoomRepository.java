package com.divakarhotels.repo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.domain.Room;
import com.divakarhotels.domain.RoomStatus;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotelHotelIdAndRoomTypeRoomTypeIdAndStatus(
            Long hotelId, Long roomTypeId, RoomStatus status);

    @Query("""
            select room
            from Room room
            where room.hotel.hotelId = :hotelId
              and room.roomType.roomTypeId = :roomTypeId
              and room.status = :availableStatus
              and not exists (
                  select bookingRoom.bookingRoomId
                  from BookingRoom bookingRoom
                  join bookingRoom.booking booking
                  where bookingRoom.room = room
                    and (
                        booking.status = :confirmedStatus
                        or (booking.status = :holdStatus and booking.holdExpiresAt > :now)
                        or (booking.status = :paymentPendingStatus and booking.holdExpiresAt > :now)
                    )
                    and bookingRoom.checkInDate < :requestedCheckOut
                    and bookingRoom.checkOutDate > :requestedCheckIn
              )
            order by room.roomNumber
            """)
    List<Room> findAvailableRooms(
            @Param("hotelId") Long hotelId,
            @Param("roomTypeId") Long roomTypeId,
            @Param("requestedCheckIn") LocalDate requestedCheckIn,
            @Param("requestedCheckOut") LocalDate requestedCheckOut,
            @Param("now") LocalDateTime now,
            @Param("availableStatus") RoomStatus availableStatus,
            @Param("confirmedStatus") BookingStatus confirmedStatus,
            @Param("holdStatus") BookingStatus holdStatus,
            @Param("paymentPendingStatus") BookingStatus paymentPendingStatus);
}
