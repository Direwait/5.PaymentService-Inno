package com.innowise.payment.controller;


import com.innowise.payment.dao.enums.Status;
import com.innowise.payment.service.dto.PaymentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import java.math.BigDecimal;
import java.time.Instant;

public interface PaymentController {

    /**
     * Creates a new payment.
     *
     * @param paymentDto DTO containing payment details (required fields: orderId, userId, paymentAmount)
     * @return {@link ResponseEntity} with created {@link PaymentDto} and HTTP status 201 (Created)
     */
    ResponseEntity<PaymentDto> createPayment(PaymentDto paymentDto);

    /**
     * Retrieves a filtered, paginated list of payments.
     * Filtering can be applied by one or more optional parameters:
     * user ID, order ID, or payment status.
     * If all parameters are omitted, all payments are returned.
     *
     * @param userId   (optional) user ID to filter by
     * @param orderId  (optional) order ID to filter by
     * @param status   (optional) payment {@link Status} to filter by
     * @param pageable pagination and sorting parameters
     * @return {@link ResponseEntity} with a {@link Page} of {@link PaymentDto} objects
     */
    ResponseEntity<Page<PaymentDto>> getPaymentByUserIdOrOrderIdOrStatus(
            String userId,
            String orderId,
            Status status,
            Pageable pageable
    );

    /**
     * Calculates the total payment amount for a specific user within a given date range.
     * If no dates are provided, the total for all time is returned.
     *
     * @param userId    user ID (required)
     * @param startDate (optional) start of the date range
     * @param endDate   (optional) end of the date range
     * @return {@link ResponseEntity} with the total amount as {@link BigDecimal}
     */
    ResponseEntity<BigDecimal> totalSumCurrentUserWithDateRange(
            String userId,
            Instant startDate,
            Instant endDate
    );

    /**
     * Calculates the total payment amount for all users within a given date range.
     * If no dates are provided, the total for all time is returned.
     *
     * @param startDate (optional) start of the date range
     * @param endDate   (optional) end of the date range
     * @return {@link ResponseEntity} with the total amount as {@link BigDecimal}
     */
    ResponseEntity<BigDecimal> totalSumWithDateRangeFromAllUsers(
            Instant startDate,
            Instant endDate
    );
}
