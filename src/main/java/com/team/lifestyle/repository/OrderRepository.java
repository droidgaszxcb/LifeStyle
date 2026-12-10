package com.team.lifestyle.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.OrderEntity;
import com.team.lifestyle.enums.OrderStatus;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    // 내 주문 전체 (최신순). 같은 시각이면 주문 번호 큰 것(나중 주문)이 먼저
    // 메서드 이름만으로 Spring Data JPA가 쿼리를 만든다:
    //   where memberId = ? order by createdAt desc, orderId desc  + 페이지(limit/offset) + 전체 개수(count)
    Page<OrderEntity> findByMemberIdOrderByCreatedAtDescOrderIdDesc(Long memberId, Pageable pageable);

    // 내 주문 중 한 상태만 (주문 내역의 상태 탭)
    Page<OrderEntity> findByMemberIdAndOrderStatusOrderByCreatedAtDescOrderIdDesc(
            Long memberId, OrderStatus orderStatus, Pageable pageable);
}
