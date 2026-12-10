package com.team.lifestyle.repository;

import java.time.LocalDateTime;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.team.lifestyle.entity.ProductEntity;
import com.team.lifestyle.enums.ProductSaleStatus;

// 상품 목록 검색(필터)은 ProductQueryRepository(QueryDSL)에서 한다
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    // 주문 취소: 품절(SOLD_OUT)이었던 상품을 다시 판매중(ON_SALE)으로. 판매중지·삭제 상품은 건드리지 않는다
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ProductEntity p set p.saleStatus = :onSale, p.updatedAt = :now "
            + "where p.productId in :productIds and p.saleStatus = :soldOut")
    int reopenSoldOut(@Param("productIds") Collection<Long> productIds, @Param("soldOut") ProductSaleStatus soldOut,
            @Param("onSale") ProductSaleStatus onSale, @Param("now") LocalDateTime now);
}
