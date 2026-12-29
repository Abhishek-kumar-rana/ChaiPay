package com.chaipay.dto.response;

import java.time.Instant;
import java.util.UUID;

public record PaymentCursor(
        Instant createdOn,
        UUID id
) {
}
