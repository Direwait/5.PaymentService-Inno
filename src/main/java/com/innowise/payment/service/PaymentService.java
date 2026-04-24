package com.innowise.payment.service;

import com.innowise.payment.dao.enums.Status;
import com.innowise.payment.service.dto.PaymentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface PaymentService {

    PaymentDto createPayment(PaymentDto paymentDto);

    Page<PaymentDto> getPaymentsByUserIdOrIdOrderIdOrStatus(
            String userId,
            String orderId,
            Status status,
            Pageable pageable
    );

    BigDecimal totalSumCurrentUserWithDateRange(
            String userId,
            Instant startDate,
            Instant endDate
    );

    BigDecimal totalSumFromAllUsersWithDateRange(
            Instant startDate,
            Instant endDate
    );
}
