package com.innowise.payment.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.innowise.payment.dao.enums.Status;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDto implements Serializable {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String id;

    @NotNull(message = "Order ID is required")
    private String orderId;

    @NotNull(message = "User ID is required")
    private String userId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Status status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Instant timestamp;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.00", message = "Payment amount must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Payment amount must have up to 10 integer digits and 2 decimal places")
    private BigDecimal paymentAmount;
}
