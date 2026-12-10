package com.team.lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.OrderStatusHistoryEntity;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistoryEntity, Long> {

    // 한 주문의 상태 변경 기록 (오래된 순 → 화면의 진행 단계 표시)
    List<OrderStatusHistoryEntity> findByOrderIdOrderByChangedAtAscOrderStatusHistoryIdAsc(Long orderId);
}
