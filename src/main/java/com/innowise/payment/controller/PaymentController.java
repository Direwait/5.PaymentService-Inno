package com.innowise.payment.controller;


import com.innowise.payment.dao.enums.Status;
import com.innowise.payment.service.dto.PaymentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import java.math.BigDecimal;
import java.time.Instant;

public interface PaymentController {

    //todo ready
    ResponseEntity<PaymentDto> createPayment(PaymentDto paymentDto);

    //todo ready
    ResponseEntity<Page<PaymentDto>> getPaymentByUserIdOrOrderIdOrStatus(
            String userId,
            String orderId,
            Status status,
            Pageable pageable
    );

    //todo ready
    ResponseEntity<BigDecimal> totalSumCurrentUserWithDateRange(
            String userId,
            Instant startDate,
            Instant endDate
    );

    //todo ready
    ResponseEntity<BigDecimal> totalSumWithDateRangeFromAllUsers(
            Instant startDate,
            Instant endDate
    );
}
