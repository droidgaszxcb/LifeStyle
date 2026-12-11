package com.team.lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.TagGroupEntity;

public interface TagGroupRepository extends JpaRepository<TagGroupEntity, Long> {

    List<TagGroupEntity> findAllByOrderByTagGroupIdAsc();

    List<TagGroupEntity> findByCategoryIdOrderByTagGroupIdAsc(Long categoryId);
}
