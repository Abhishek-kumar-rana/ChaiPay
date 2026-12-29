package com.chaipay.repository;

import com.chaipay.dto.response.MerchantDashboardProjection;
import com.chaipay.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID>, JpaSpecificationExecutor<Payment> {

    boolean existsByPaymentRef(String paymentRef);

    @Query("""
    SELECT p
    FROM Payment p
    WHERE p.merchant.id = :merchantId
    ORDER BY p.createdOn DESC 
    """)
    Page<Payment> findAllByMerchant_Id(UUID merchantId, Pageable pageable);

    @Query("""
        SELECT p
        FROM Payment p
        WHERE p.merchant.id = :merchantId
          AND(p.createdOn < :cursorCreatedOn
                OR (    p.createdOn = :cursorCreatedOn AND p.id < :cursorId )
          )
        ORDER BY p.createdOn DESC, p.id DESC
        """)
    List<Payment> findNextPayments(
            @Param("merchantId") UUID merchantId,
            @Param("cursorCreatedOn") Instant cursorCreatedOn,
            @Param("cursorId") UUID cursorId,
            Pageable pageable
    );


    @Query(value = """
        SELECT
            COALESCE(
                SUM(p.amount) FILTER (
                    WHERE p.status = 'SUCCESS'
                    AND p.created_on >= :todayStart
                    AND p.created_on < :tomorrowStart
                ), 0
            ) AS "todayCollection",

            COALESCE(
                SUM(p.amount) FILTER (
                    WHERE p.status = 'SUCCESS'
                    AND p.created_on >= :monthStart
                    AND p.created_on < :nextMonthStart
                ), 0
            ) AS "monthlyCollection",

            COUNT(p.id) FILTER (WHERE p.status = 'CREATED') AS "createdCount",
            COUNT(p.id) FILTER (WHERE p.status = 'PENDING') AS "pendingCount",
            COUNT(p.id) FILTER (WHERE p.status = 'PROCESSING') AS "processingCount",
            COUNT(p.id) FILTER (WHERE p.status = 'SUCCESS') AS "successCount",
            COUNT(p.id) FILTER (WHERE p.status = 'FAILED') AS "failedCount",
            COUNT(p.id) FILTER (WHERE p.status = 'CANCELLED') AS "cancelledCount",
            COUNT(p.id) FILTER (WHERE p.status = 'REFUNDED') AS "refundedCount"

        FROM merchant m
        LEFT JOIN payment p ON p.merchant_id = m.id
        WHERE m.id = :merchantId
        GROUP BY m.id
        """, nativeQuery = true)
    MerchantDashboardProjection getMerchantDashboard(
            @Param("merchantId") UUID merchantId,
            @Param("todayStart") Instant todayStart,
            @Param("tomorrowStart") Instant tomorrowStart,
            @Param("monthStart") Instant monthStart,
            @Param("nextMonthStart") Instant nextMonthStart
    );
}
