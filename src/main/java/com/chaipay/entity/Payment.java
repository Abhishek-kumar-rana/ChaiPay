package com.chaipay.entity;


import com.chaipay.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.catalina.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="payment")
@Getter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "payment_ref", nullable = false, unique = true, length = 100)
    private String paymentRef;


    @Column(name = "customer_mobile", nullable = false, length = 15)
    private String customerMobile;

    @Column(nullable = false, precision = 20, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(name = "created_on", nullable = false)
    private Instant createdOn;

    public Payment(Merchant merchant, String paymentRef, String customerMobile, BigDecimal amount,  PaymentStatus status) {
        this.merchant = merchant;
        this.paymentRef = paymentRef;
        this.customerMobile = customerMobile;
        this.amount = amount;
        this.status = status;
    }

    public void updateStatus(PaymentStatus newStatus) {
        this.status = newStatus;
    }

    @PrePersist
    public void prePersist() {
        if(this.createdOn == null) {
            this.createdOn = Instant.now();
        }
    }

}
