package com.chaipay.specifications;

import com.chaipay.entity.Payment;
import com.chaipay.enums.PaymentStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.UUID;

public class PaymentSpecification {
    public static Specification<Payment> hasMerchantId(UUID merchant_id){
        return ((root, query, criteriaBuilder) ->  criteriaBuilder.equal(root.get("merchant").get("id"),merchant_id));
    }

    public static Specification<Payment> hasStatus(PaymentStatus paymentStatus){
        return ((root, query, criteriaBuilder) ->  criteriaBuilder.equal(root.get("status"),paymentStatus));
    }

    public static Specification<Payment> hasCustomerMobile(String customerMobile){
        return ((root, query, criteriaBuilder) ->  criteriaBuilder.equal(root.get("customerMobile"),customerMobile));
    }

    public static Specification<Payment> createdOnOrAfter(Instant from){
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(root.get("createdOn"),from));
    }

    public static Specification<Payment> createdOnOrBefore(Instant to){
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(root.get("createdOn"),to));
    }


    public static Specification<Payment> afterCursor(
            Instant cursorCreatedOn,
            UUID cursorId
    ) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.or(
                        criteriaBuilder.lessThan(
                                root.get("createdOn"),
                                cursorCreatedOn
                        ),
                        criteriaBuilder.and(
                                criteriaBuilder.equal(
                                        root.get("createdOn"),
                                        cursorCreatedOn
                                ),
                                criteriaBuilder.lessThan(
                                        root.get("id"),
                                        cursorId
                                )
                        )
                );
    }

}

