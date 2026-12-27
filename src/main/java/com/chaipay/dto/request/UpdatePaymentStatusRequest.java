package com.chaipay.dto.request;

import com.chaipay.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdatePaymentStatusRequest(

        @NotNull(message = "Payment status is required")
        PaymentStatus status

) {}