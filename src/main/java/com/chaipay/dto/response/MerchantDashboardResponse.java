package com.chaipay.dto.response;

import java.math.BigDecimal;

public record MerchantDashboardResponse(
        BigDecimal todayCollection,
        BigDecimal monthlyCollection,
        PaymentStatusCounts statusCounts
) {
}
