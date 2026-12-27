package com.chaipay.dto.response;

import com.chaipay.enums.MerchantStatus;

import java.time.Instant;
import java.util.UUID;

public record MerchantResponse(
        UUID id,
        String name,
        String mobile,
        String city,
        MerchantStatus status,
        Instant createdOn
) {
}