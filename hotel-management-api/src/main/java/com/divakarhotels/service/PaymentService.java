package com.divakarhotels.service;

import com.divakarhotels.dto.request.PaymentRequest;
import com.divakarhotels.dto.response.PaymentResponse;
import com.divakarhotels.security.CustomUserDetails;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface PaymentService {

    PaymentResponse processPayment(@Valid @NotNull PaymentRequest request, CustomUserDetails currentUser);
}
