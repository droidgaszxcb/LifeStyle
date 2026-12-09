package com.team.lifestyle.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.WishlistEntity;

public interface WishlistRepository extends JpaRepository<WishlistEntity, Long> {

    boolean existsByMemberIdAndProductId(Long memberId, Long productId);
}
