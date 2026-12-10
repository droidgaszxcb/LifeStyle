package com.team.lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.ReviewEntity;

public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {

    // 주문 상품당 리뷰는 1건
    boolean existsByOrderItemId(Long orderItemId);

    // 주문 상세: 주문 상품들에 이미 쓴 리뷰 (리뷰 쓰기 / 리뷰 수정 버튼 구분)
    List<ReviewEntity> findByOrderItemIdIn(List<Long> orderItemIds);
}
