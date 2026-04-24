package com.innowise.payment.service.util;

import lombok.experimental.UtilityClass;

import java.time.Instant;

@UtilityClass
public class DefaultRangeDateUtil {

    public Instant startOrDefault(Instant startDate) {
        return startDate != null ? startDate : Instant.EPOCH;
    }

    public Instant endOrDefault(Instant endDate) {
        return endDate != null ? endDate : Instant.now();
    }

}
