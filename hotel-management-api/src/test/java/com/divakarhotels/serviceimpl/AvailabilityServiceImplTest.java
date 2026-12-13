package com.divakarhotels.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.domain.Hotel;
import com.divakarhotels.domain.Room;
import com.divakarhotels.domain.RoomStatus;
import com.divakarhotels.domain.RoomType;
import com.divakarhotels.dto.response.AvailabilityResponse;
import com.divakarhotels.repo.HotelRepository;
import com.divakarhotels.repo.RoomRepository;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceImplTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private AvailabilityServiceImpl availabilityService;

    @Test
    void availabilityUsesOnlyNonExpiredPaymentPendingHoldsAsBlockingStatus() {
        RoomType roomType = RoomType.builder()
                .roomTypeId(20L)
                .typeName("Standard")
                .maxOccupancy(2)
                .baseNightlyRate(new BigDecimal("100.00"))
                .build();
        Hotel hotel = Hotel.builder().hotelId(10L).hotelName("HotelMS").city("New York").country("USA")
                .roomTypes(List.of(roomType)).build();
        roomType.setHotel(hotel);
        when(hotelRepository.findById(10L)).thenReturn(java.util.Optional.of(hotel));
        when(roomRepository.findAvailableRooms(any(), any(), any(), any(), any(), eq(RoomStatus.AVAILABLE),
                eq(BookingStatus.CONFIRMED), eq(BookingStatus.HOLD), eq(BookingStatus.PAYMENT_PENDING)))
                .thenReturn(List.of(new Room()));

        List<AvailabilityResponse> results = availabilityService.findAvailability(
                10L, LocalDate.of(2026, 9, 10), LocalDate.of(2026, 9, 12), 2, 1);

        assertEquals(1, results.size());
        verify(roomRepository).findAvailableRooms(any(), any(), any(), any(), any(LocalDateTime.class),
                eq(RoomStatus.AVAILABLE), eq(BookingStatus.CONFIRMED), eq(BookingStatus.HOLD),
                eq(BookingStatus.PAYMENT_PENDING));
    }
}
