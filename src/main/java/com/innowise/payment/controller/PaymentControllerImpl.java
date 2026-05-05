package com.innowise.payment.controller;

import com.innowise.payment.dao.enums.Status;
import com.innowise.payment.service.PaymentService;
import com.innowise.payment.service.dto.PaymentDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
public class PaymentControllerImpl implements PaymentController {

    private final PaymentService paymentService;

    @PostMapping()
    @Override
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<PaymentDto> createPayment(@Valid @RequestBody PaymentDto paymentDto) {
        PaymentDto payment = paymentService.createPayment(paymentDto);
        return ResponseEntity
                .status(HttpStatus.CREATED).body(payment);
    }

    @GetMapping()
    @Override
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<PaymentDto>> getPaymentByUserIdOrOrderIdOrStatus(
           @RequestParam(required = false) String userId,
           @RequestParam(required = false) String orderId,
           @RequestParam(required = false) Status status,
           @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<PaymentDto> paymentsByUserIdOrIdOrderIdOrStatus = paymentService.getPaymentsByUserIdOrIdOrderIdOrStatus(
                userId, orderId, status, pageable
        );
        return ResponseEntity.ok(paymentsByUserIdOrIdOrderIdOrStatus);
    }

    @GetMapping("/sums/profile")
    @Override
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<BigDecimal> totalSumCurrentUserWithDateRange(
            @RequestParam String userId,
            @RequestParam(required = false) Instant startDate,
            @RequestParam(required = false) Instant endDate
    ) {
        BigDecimal totalSum = paymentService.totalSumCurrentUserWithDateRange(
                userId, startDate, endDate
        );
        return ResponseEntity.ok(totalSum);
    }

    @GetMapping("/sums/all")
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BigDecimal> totalSumWithDateRangeFromAllUsers(
            @RequestParam(required = false) Instant startDate,
            @RequestParam(required = false) Instant endDate
    ) {
        BigDecimal totalSum = paymentService.totalSumFromAllUsersWithDateRange(startDate, endDate);
        return ResponseEntity.ok(totalSum);
    }
}
