package com.team.lifestyle.entity;

import java.time.LocalDateTime;

import com.team.lifestyle.enums.PaymentMethod;
import com.team.lifestyle.enums.PaymentStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 모의 결제 기록. 주문 하나에 결제 하나 (UNIQUE(orderId))
@Entity
@Getter
@NoArgsConstructor
@Table(name = "tblPayment")
public class PaymentEntity {

    @Id
    @SequenceGenerator(name = "seqPayment", sequenceName = "seqPayment", allocationSize = 1)
    @GeneratedValue(generator = "seqPayment", strategy = GenerationType.SEQUENCE)
    private Long paymentId;

    private Long orderId;

    private Long paymentAmount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    private LocalDateTime paidAt;

    private LocalDateTime cancelledAt;
}
