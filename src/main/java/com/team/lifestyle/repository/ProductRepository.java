package com.team.lifestyle.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.ProductEntity;
import com.team.lifestyle.enums.ProductSaleStatus;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    Page<ProductEntity> findBySaleStatusIn(List<ProductSaleStatus> saleStatuses, Pageable pageable);
}