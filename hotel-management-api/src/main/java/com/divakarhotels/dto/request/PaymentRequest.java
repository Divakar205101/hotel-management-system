package com.divakarhotels.dto.request;

import com.divakarhotels.domain.PaymentMethod;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
        @NotBlank(message = "Booking id is required")
        String bookingId,
        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod
) {
}
