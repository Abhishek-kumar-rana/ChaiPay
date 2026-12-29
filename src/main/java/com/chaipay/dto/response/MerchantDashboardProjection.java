package com.chaipay.dto.response;

import java.math.BigDecimal;

public interface MerchantDashboardProjection {
    BigDecimal getTodayCollection();
    
    BigDecimal getMonthlyCollection();
    
    Long getCreatedCount();

    Long getPendingCount();

    Long getProcessingCount();

    Long getSuccessCount();

    Long getFailedCount();

    Long getCancelledCount();

    Long getRefundedCount();


}
