package com.divakarhotels.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.divakarhotels.domain.Booking;
import com.divakarhotels.domain.BookingStatus;
import com.divakarhotels.domain.Payment;
import com.divakarhotels.domain.PaymentStatus;
import com.divakarhotels.domain.User;
import com.divakarhotels.dto.request.PaymentRequest;
import com.divakarhotels.dto.response.PaymentResponse;
import com.divakarhotels.exceptionhandler.DuplicatePaymentException;
import com.divakarhotels.exceptionhandler.PaymentProcessingException;
import com.divakarhotels.repo.BookingRepository;
import com.divakarhotels.repo.PaymentRepository;
import com.divakarhotels.security.CustomUserDetails;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private CustomUserDetails currentUser;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Booking booking;
    private User user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(paymentService, "mockResult", "SUCCESS");
        user = User.builder().build();
        user.setUserId(7L);
        booking = Booking.builder()
                .bookingId(10L)
                .bookingReference("BK100245")
                .user(user)
                .status(BookingStatus.PAYMENT_PENDING)
                .totalAmount(new BigDecimal("225.00"))
                .holdExpiresAt(LocalDateTime.now().plusMinutes(10))
                .build();
        when(currentUser.getUserId()).thenReturn(7L);
        when(bookingRepository.findByBookingReferenceForUpdate("BK100245")).thenReturn(Optional.of(booking));
        when(paymentRepository.findFirstByBookingBookingIdOrderByCreatedAtDesc(10L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setPaymentId(20L);
            return payment;
        });
    }

    @Test
    void successfulPaymentConfirmsBooking() {
        PaymentResponse response = paymentService.processPayment(
                new PaymentRequest("BK100245", com.divakarhotels.domain.PaymentMethod.CARD), currentUser);

        assertEquals(PaymentStatus.SUCCESS, response.paymentStatus());
        assertEquals(new BigDecimal("225.00"), response.amount());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        verify(paymentRepository).save(any(Payment.class));
        verify(bookingRepository).save(booking);
    }

    @Test
    void failedPaymentDoesNotConfirmBooking() {
        ReflectionTestUtils.setField(paymentService, "mockResult", "FAILED");

        PaymentResponse response = paymentService.processPayment(
                new PaymentRequest("BK100245", com.divakarhotels.domain.PaymentMethod.CARD), currentUser);

        assertEquals(PaymentStatus.FAILED, response.paymentStatus());
        assertEquals(BookingStatus.PAYMENT_PENDING, booking.getStatus());
        verify(paymentRepository).save(any(Payment.class));
        verify(bookingRepository, never()).save(booking);
    }

    @Test
    void expiredBookingIsRejected() {
        booking.setHoldExpiresAt(LocalDateTime.now().minusSeconds(1));

        assertThrows(PaymentProcessingException.class, () -> paymentService.processPayment(
                new PaymentRequest("BK100245", com.divakarhotels.domain.PaymentMethod.CARD), currentUser));

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void duplicatePaymentIsRejected() {
        when(paymentRepository.findFirstByBookingBookingIdOrderByCreatedAtDesc(10L))
                .thenReturn(Optional.of(Payment.builder().status(PaymentStatus.SUCCESS).build()));

        assertThrows(DuplicatePaymentException.class, () -> paymentService.processPayment(
                new PaymentRequest("BK100245", com.divakarhotels.domain.PaymentMethod.CARD), currentUser));

        verify(paymentRepository, never()).save(any(Payment.class));
    }
}
