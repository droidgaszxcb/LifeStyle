package com.team.lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.team.lifestyle.entity.ProductOptionEntity;
import com.team.lifestyle.enums.ProductOptionStatus;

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
}
