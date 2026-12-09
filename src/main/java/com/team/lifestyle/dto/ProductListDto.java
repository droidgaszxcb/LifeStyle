package com.team.lifestyle.dto;

import com.team.lifestyle.entity.ProductEntity;
import com.team.lifestyle.enums.ProductSaleStatus;

import lombok.Getter;

@Getter
public class ProductListDto {

    private final Long productId;
    private final Long categoryId;
    private final String productName;
    private final Long basePrice;
    private final boolean soldOut;

    private ProductListDto(Long productId, Long categoryId, String productName, Long basePrice, boolean soldOut) {
        this.productId = productId;
        this.categoryId = categoryId;
        this.productName = productName;
        this.basePrice = basePrice;
        this.soldOut = soldOut;
    }

    public static ProductListDto from(ProductEntity entity) {
        return new ProductListDto(
                entity.getProductId(),
                entity.getCategoryId(),
                entity.getProductName(),
                entity.getBasePrice(),
                entity.getSaleStatus() == ProductSaleStatus.SOLD_OUT);
    }
}