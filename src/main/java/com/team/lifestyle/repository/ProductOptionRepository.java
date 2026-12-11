package com.team.lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.team.lifestyle.entity.ProductOptionEntity;
import com.team.lifestyle.enums.ProductOptionStatus;
import com.team.lifestyle.enums.ProductSaleStatus;

public interface ProductOptionRepository extends JpaRepository<ProductOptionEntity, Long> {

    // enabled = 'Y'인 옵션만 (삭제된 옵션 제외)
    List<ProductOptionEntity> findByProductIdAndEnabledOrderByProductOptionIdAsc(Long productId, String enabled);

    // 주문 취소: 재고를 되돌리고, 품절(SOLD_OUT)이었던 옵션은 다시 판매중(ON_SALE)으로 (명세 F-ORD-05)
    // 판매중지(STOPPED)는 관리자가 일부러 멈춘 것이라 그대로 둔다
    // stock = stock + :quantity 를 DB가 계산하므로 다른 주문이 동시에 재고를 바꿔도 값이 덮어써지지 않는다
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ProductOptionEntity o set o.stock = o.stock + :quantity, "
            + "o.optionStatus = case when o.optionStatus = :soldOut then :onSale else o.optionStatus end "
            + "where o.productOptionId = :optionId")
    int restoreStock(@Param("optionId") Long optionId, @Param("quantity") int quantity,
            @Param("soldOut") ProductOptionStatus soldOut, @Param("onSale") ProductOptionStatus onSale);

    // 결제하기: 재고를 뺀다. 아래 조건을 모두 만족할 때만 (아니면 0줄)
    //   사용 중인 옵션 + 옵션 판매중 + 상품 판매중 + 재고 >= 수량
    // 재고가 딱 0이 되면 옵션을 품절(SOLD_OUT)로. SET의 오른쪽은 모두 "바꾸기 전" 값으로 계산된다
    // 마지막 1개를 두 사람이 동시에 사도, 두 번째 UPDATE는 첫 번째가 끝난 뒤의 재고(0)로 조건을 다시 봐서 0줄이 된다
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ProductOptionEntity o set o.stock = o.stock - :quantity, "
            + "o.optionStatus = case when o.stock - :quantity = 0 then :soldOut else o.optionStatus end "
            + "where o.productOptionId = :optionId and o.enabled = 'Y' and o.optionStatus = :onSale "
            + "and o.stock >= :quantity "
            + "and exists (select p.productId from ProductEntity p where p.productId = o.productId and p.saleStatus = :productOnSale)")
    int deductStock(@Param("optionId") Long optionId, @Param("quantity") int quantity,
            @Param("onSale") ProductOptionStatus onSale, @Param("soldOut") ProductOptionStatus soldOut,
            @Param("productOnSale") ProductSaleStatus productOnSale);
}
