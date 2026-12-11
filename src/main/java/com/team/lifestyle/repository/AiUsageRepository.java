package com.team.lifestyle.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.team.lifestyle.entity.AiUsageEntity;

public interface AiUsageRepository extends JpaRepository<AiUsageEntity, Long>{

	@Query(value = """
	        SELECT COALESCE(SUM(a.quotaCount), 0)
	        FROM tblAiUsage a
	        WHERE a.memberId = :memberId
	          AND a.featureType = :featureType
	          AND a.requestedAt >= date_trunc('day', now() AT TIME ZONE 'Asia/Seoul')
	          AND a.requestedAt <  date_trunc('day', now() AT TIME ZONE 'Asia/Seoul')
	                               + interval '1 day'
	        """, nativeQuery = true)
	long getUsedCount(
	        @Param("memberId") Long memberId,
	        @Param("featureType") String featureType
	);

	Optional<AiUsageEntity> findByRequestKeyAndEntryType(String requestKey, String string);
}
