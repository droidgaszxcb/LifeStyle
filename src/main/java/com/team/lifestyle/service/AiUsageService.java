package com.team.lifestyle.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.team.lifestyle.dto.AiUsageDto;
import com.team.lifestyle.entity.AiUsageEntity;
import com.team.lifestyle.enums.AiFeatureType;
import com.team.lifestyle.enums.AiUsageStatus;
import com.team.lifestyle.exception.BusinessException;
import com.team.lifestyle.exception.ErrorCode;
import com.team.lifestyle.repository.AiUsageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AiUsageService {

	private final AiUsageRepository aiUsageRepository;
	
	public void validateFittingAvailability(Long memberId) {
		
		long aiUsedCount = aiUsageRepository.getUsedCount(memberId, AiFeatureType.FITTING.name());
		
		if(aiUsedCount >= 5) {
			throw new BusinessException(ErrorCode.AI_USAGE_LIMIT_EXCEEDED);
		}
		
	}

	public Long createFittingUsage(AiUsageEntity usageEntity) {
		
		
		AiUsageEntity entity = aiUsageRepository.save(usageEntity);
		
		return entity.getAiUsageId();
	}

	@Transactional
	public void updateStatus(Long taskId, AiUsageStatus status) {
		
		Optional<AiUsageEntity> opt = aiUsageRepository.findById(taskId);

		AiUsageEntity entity = opt.get();
		
	    entity.setRequestStatus(status.name());
	    
	    if (status == AiUsageStatus.COMPLETED || status == AiUsageStatus.FAILED) {
	        entity.setFinishedAt(LocalDateTime.now(ZoneId.of("Asia/Seoul")));
	    }
	    
	}

	@Transactional(readOnly = true)
	public AiUsageEntity getRequest(Long memberId, String requestKey, AiFeatureType featureType) {
	    AiUsageEntity usage = aiUsageRepository.findByRequestKeyAndEntryType(requestKey, "REQUEST")
	            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));

	    if (!featureType.name().equals(usage.getFeatureType())) {
	        throw new BusinessException(ErrorCode.NOT_FOUND);
	    }

	    if (!usage.getMemberId().equals(memberId)) {
	        throw new BusinessException(ErrorCode.FORBIDDEN);
	    }
	    
	    return usage;
	}
}
