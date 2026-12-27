package com.chaipay.entity;

import com.chaipay.enums.MerchantStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "merchant")
@Getter
@NoArgsConstructor

public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 15)
    private String mobile;

    @Column(nullable = false, length = 20)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MerchantStatus status;

    @Column(name="created_on",nullable = false)
    private Instant created_on;

    public Merchant(String name, String mobile, String city, MerchantStatus status) {
        this.name = name;
        this.mobile = mobile;
        this.city = city;
        this.status = status;
    }
    @PrePersist
    public void prePersist() {
        if(this.created_on == null) {
            created_on = Instant.now();
        }
    }
}
