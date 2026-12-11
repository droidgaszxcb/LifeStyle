package com.team.lifestyle.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.MemberOAuthEntity;

public interface MemberOAuthRepository extends JpaRepository<MemberOAuthEntity, Long> {
	@EntityGraph(attributePaths = "member")
	Optional<MemberOAuthEntity> findByProviderAndProviderUserId(String provider, String providerUserId);

	// 내 정보: 연동한 소셜 계정 (새 스키마는 회원당 1개를 DB가 막지 않으므로 목록으로 받는다)
	List<MemberOAuthEntity> findByMember_MemberIdOrderByMemberOauthIdAsc(Long memberId);

	// 회원 탈퇴: 소셜 연결 삭제. 같은 계정으로 다시 로그인하면 신규 가입으로 시작한다
	@Modifying
	@Query("delete from MemberOAuthEntity o where o.member.memberId = :memberId")
	int deleteAllByMemberId(@Param("memberId") Long memberId);
}
