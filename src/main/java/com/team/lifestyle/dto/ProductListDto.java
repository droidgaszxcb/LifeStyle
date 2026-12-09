package com.team.lifestyle.dto;

import com.team.lifestyle.entity.ProductEntity;
import com.team.lifestyle.enums.ProductSaleStatus;

import lombok.Getter;

@Getter
public class ProductListDto {

    private final Long productId;
    private final Long categoryId;
    private final String brandName;
    private final String productName;
    private final Long basePrice;
    private final String mainImageUrl;
    private final boolean soldOut;

    private ProductListDto(Long productId, Long categoryId, String brandName, String productName,
            Long basePrice, String mainImageUrl, boolean soldOut) {
        this.productId = productId;
        this.categoryId = categoryId;
        this.brandName = brandName;
        this.productName = productName;
        this.basePrice = basePrice;
        this.mainImageUrl = mainImageUrl;
        this.soldOut = soldOut;
    }

    // mainImageUrl은 Service가 이미지 테이블에서 찾아 넘겨준다 (없으면 null)
    public static ProductListDto from(ProductEntity entity, String mainImageUrl) {
        String brandName = entity.getBrand() == null ? null : entity.getBrand().getBrandName();

        return new ProductListDto(
                entity.getProductId(),
                entity.getCategoryId(),
                brandName,
                entity.getProductName(),
                entity.getBasePrice(),
                mainImageUrl,
                entity.getSaleStatus() == ProductSaleStatus.SOLD_OUT);
    }
}
