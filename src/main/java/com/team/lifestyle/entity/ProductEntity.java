package com.team.lifestyle.entity;

import java.time.LocalDateTime;

import com.team.lifestyle.enums.ProductSaleStatus;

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

@Entity
@Getter
@NoArgsConstructor
@Table(name = "tblProduct")
public class ProductEntity {

    @Id
    @SequenceGenerator(name = "seqProduct", sequenceName = "seqProduct", allocationSize = 1)
    @GeneratedValue(generator = "seqProduct", strategy = GenerationType.SEQUENCE)
    private Long productId;

    private Long categoryId;
    private Long brandId;
    private String productName;
    private String description;
    private Long basePrice;

    @Enumerated(EnumType.STRING)
    private ProductSaleStatus saleStatus;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}