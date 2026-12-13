package com.divakarhotels.serviceimpl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.Booking;
import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.domain.Payment;
import com.divakarhotels.domain.PaymentStatus;
import com.divakarhotels.dto.request.PaymentRequest;
import com.divakarhotels.dto.response.PaymentResponse;
import com.divakarhotels.exceptionhandler.BookingNotFoundException;
import com.divakarhotels.exceptionhandler.DuplicatePaymentException;
import com.divakarhotels.exceptionhandler.PaymentProcessingException;
import com.divakarhotels.repo.BookingRepository;
import com.divakarhotels.repo.PaymentRepository;
import com.divakarhotels.security.CustomUserDetails;
import com.divakarhotels.service.PaymentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    @Value("${application.payment.mock-result:SUCCESS}")
    private String mockResult;

    @Override
    public PaymentResponse processPayment(PaymentRequest request, CustomUserDetails currentUser) {
        Booking booking = findBooking(request.bookingId());
        if (currentUser == null || booking.getUser() == null
                || !booking.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new PaymentProcessingException("Booking does not belong to the current user");
        }

        Payment previousPayment = paymentRepository.findFirstByBookingBookingIdOrderByCreatedAtDesc(booking.getBookingId())
                .orElse(null);
        if (previousPayment != null) {
            throw new DuplicatePaymentException(booking.getBookingReference());
        }

        if (booking.getStatus() != BookingStatus.PAYMENT_PENDING) {
            throw new PaymentProcessingException("Booking is not awaiting payment");
        }
        if (booking.getHoldExpiresAt() == null || !booking.getHoldExpiresAt().isAfter(LocalDateTime.now())) {
            throw new PaymentProcessingException("Booking hold has expired");
        }

        boolean successful = "SUCCESS".equalsIgnoreCase(mockResult);
        PaymentStatus paymentStatus = successful ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        Payment payment = Payment.builder()
                .booking(booking)
                .amount(booking.getTotalAmount())
                .status(paymentStatus)
                .providerReference("MOCK-" + paymentStatus.name())
                .paidAt(successful ? LocalDateTime.now() : null)
                .build();
        Payment savedPayment = paymentRepository.save(payment);

        if (successful) {
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setConfirmedAt(LocalDateTime.now());
            booking.setHoldExpiresAt(null);
            bookingRepository.save(booking);
        }

        return new PaymentResponse(
                savedPayment.getPaymentId(),
                booking.getBookingReference(),
                savedPayment.getAmount(),
                paymentStatus,
                successful ? "Mock payment successful" : "Mock payment failed");
    }

    private Booking findBooking(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new BookingNotFoundException(null);
        }
        try {
            return bookingRepository.findByIdForUpdate(Long.valueOf(bookingId))
                    .orElseThrow(() -> new BookingNotFoundException(Long.valueOf(bookingId)));
        } catch (NumberFormatException exception) {
            return bookingRepository.findByBookingReferenceForUpdate(bookingId)
                    .orElseThrow(() -> new PaymentProcessingException("Booking not found"));
        }
    }
}
