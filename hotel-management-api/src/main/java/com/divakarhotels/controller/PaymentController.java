package com.divakarhotels.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.divakarhotels.dto.request.PaymentRequest;
import com.divakarhotels.dto.response.PaymentResponse;
import com.divakarhotels.security.CustomUserDetails;
import com.divakarhotels.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/payments", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Payments", description = "Mock payment APIs")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Process a mock payment")
    public PaymentResponse processPayment(
            @Valid @RequestBody PaymentRequest request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails currentUser) {
        return paymentService.processPayment(request, currentUser);
    }
}
