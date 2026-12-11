package com.team.lifestyle.entity;

import com.team.lifestyle.enums.ProductOptionStatus;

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
@Table(name = "tblProductOption")
public class ProductOptionEntity {

    @Id
    @SequenceGenerator(name = "seqProductOption", sequenceName = "seqProductOption", allocationSize = 1)
    @GeneratedValue(generator = "seqProductOption", strategy = GenerationType.SEQUENCE)
    private Long productOptionId;

    private Long productId;
    private Long productColorId;
    private Long sizeId;
    private String optionName;
    private Long priceAdjustment;
    private Integer stock;

    @Enumerated(EnumType.STRING)
    private ProductOptionStatus optionStatus;

    // 'Y' = 사용, 'N' = 삭제된 옵션 (주문·장바구니 기록 보존용 소프트 삭제)
    private String enabled;

    public boolean isEnabled() {
        return "Y".equals(enabled);
    }

    // 지금 살 수 있는 옵션인지 (판매중 + 재고 있음). 상품 판매 상태는 따로 본다
    public boolean isPurchasable() {
        return optionStatus == ProductOptionStatus.ON_SALE && stock != null && stock > 0;
    }

    // 관리자 재고 수정 (명세 F-ADM-07): 0이 되면 품절, 품절에서 다시 채우면 판매중. 판매중지(STOPPED)는 그대로
    public void changeStock(int newStock) {
        this.stock = newStock;
        if (newStock == 0 && optionStatus == ProductOptionStatus.ON_SALE) {
            this.optionStatus = ProductOptionStatus.SOLD_OUT;
        } else if (newStock > 0 && optionStatus == ProductOptionStatus.SOLD_OUT) {
            this.optionStatus = ProductOptionStatus.ON_SALE;
        }
    }
}
