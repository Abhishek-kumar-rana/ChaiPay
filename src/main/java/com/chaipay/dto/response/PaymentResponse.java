package com.chaipay.dto.response;

import com.chaipay.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID merchantId,
        String paymentRef,
        String customerMobile,
        BigDecimal amount,
        PaymentStatus status,
        Instant createdOn
) {
}