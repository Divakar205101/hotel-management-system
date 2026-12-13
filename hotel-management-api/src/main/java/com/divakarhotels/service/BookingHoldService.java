package com.divakarhotels.service;

import com.divakarhotels.dto.response.BookingHoldResponse;

public interface BookingHoldService {

    BookingHoldResponse getBookingHold(Long bookingId);
}
