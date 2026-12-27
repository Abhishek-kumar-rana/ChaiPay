package com.chaipay.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;



public record CreatePaymentRequest(

        @NotNull(message = "Merchant ID is required")
        UUID merchantId,

        @NotBlank(message = "Payment reference is required")
        @Size(max = 100)
        String paymentRef,

        @NotBlank(message = "Customer mobile is required")
        @Pattern(regexp = "^[0-9]{10,15}$")
        String customerMobile,

        @NotNull(message = "Payment amount is required")
        @DecimalMin(value = "0.0001", message = "Amount must be greater than zero")
        @Digits(integer = 16, fraction = 4)
        BigDecimal amount

) {
}