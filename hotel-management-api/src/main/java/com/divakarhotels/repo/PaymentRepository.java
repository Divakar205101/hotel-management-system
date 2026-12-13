package com.divakarhotels.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.divakarhotels.domain.Payment;
import com.divakarhotels.domain.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBookingBookingId(Long bookingId);

    List<Payment> findByBookingBookingIdAndStatus(Long bookingId, PaymentStatus status);

    Optional<Payment> findFirstByBookingBookingIdOrderByCreatedAtDesc(Long bookingId);
}
