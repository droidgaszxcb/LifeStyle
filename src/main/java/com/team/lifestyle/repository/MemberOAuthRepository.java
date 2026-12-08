package com.team.lifestyle.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.MemberOAuthEntity;

public interface MemberOAuthRepository extends JpaRepository<MemberOAuthEntity, Long> {
	@EntityGraph(attributePaths = "member")
	Optional<MemberOAuthEntity> findByProviderAndProviderUserId(String provider, String providerUserId);

}
