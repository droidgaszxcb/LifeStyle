package com.team.lifestyle.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.MaterialEntity;

public interface MaterialRepository extends JpaRepository<MaterialEntity, Long> {
}
