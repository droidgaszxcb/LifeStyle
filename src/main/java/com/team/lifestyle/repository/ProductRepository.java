package com.team.lifestyle.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.ProductEntity;
import com.team.lifestyle.enums.ProductSaleStatus;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    // 브랜드를 같은 SELECT에서 함께 가져온다 (상품마다 브랜드 SELECT가 따로 나가는 N+1 방지)
    @EntityGraph(attributePaths = "brand")
    Page<ProductEntity> findBySaleStatusIn(List<ProductSaleStatus> saleStatuses, Pageable pageable);
}