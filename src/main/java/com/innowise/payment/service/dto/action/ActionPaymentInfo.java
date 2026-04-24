package com.innowise.payment.service.dto.action;

import com.innowise.payment.dao.enums.EventType;
import com.innowise.payment.dao.enums.Status;

import java.math.BigDecimal;

public record ActionPaymentInfo(
        EventType eventType,
        String paymentId,
        String orderId,
        String userId,
        Status status,
        BigDecimal paymentAmount
) {}
