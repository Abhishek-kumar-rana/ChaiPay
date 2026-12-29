package com.chaipay.dto.response;

public record PaymentStatusCounts(
        long created,
        long pending,
        long processing,
        long success,
        long failed,
        long cancelled,
        long refunded
) {
}
