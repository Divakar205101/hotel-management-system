package com.divakarhotels.dto.response;

import java.math.BigDecimal;

import com.divakarhotels.domain.PaymentStatus;

public record PaymentResponse(
        Long paymentId,
        String bookingId,
        BigDecimal amount,
        PaymentStatus paymentStatus,
        String message
) {
}
