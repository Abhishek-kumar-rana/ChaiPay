package com.chaipay.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateMerchantRequest(
        @NotBlank(message = "Merchant Name is Required")
        @Size(max = 100, message = "Merchant name is too long")
        String name,

        @NotBlank(message = "Mobile Number is required")
        @Pattern(
                regexp = "^[0-9]{10,15}$",
                message = "Mobile number must contain 10 to 15 digits"
        )
        String mobile,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City cannot exceed 100 characters")
        String city
) {
}
