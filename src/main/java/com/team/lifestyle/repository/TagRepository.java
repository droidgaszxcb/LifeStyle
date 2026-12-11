package com.team.lifestyle.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.TagEntity;

public interface TagRepository extends JpaRepository<TagEntity, Long> {

    // 같은 분류에 같은 이름이 있는지 (최종 보장은 DB의 UNIQUE(tagGroupId, tagName))
    boolean existsByTagGroupIdAndTagName(Long tagGroupId, String tagName);

    // 관리자 태그 목록·필수 분류 조회: 여러 분류의 태그를 한 번에 (태그 번호 순)
    List<TagEntity> findByTagGroupIdInOrderByTagIdAsc(Collection<Long> tagGroupIds);
}
