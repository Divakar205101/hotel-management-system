package com.divakarhotels.service;

import com.divakarhotels.dto.response.BookingConfirmationResponse;
import com.divakarhotels.security.CustomUserDetails;

public interface BookingConfirmationService {

    BookingConfirmationResponse confirmBooking(Long bookingId, CustomUserDetails currentUser);
}
