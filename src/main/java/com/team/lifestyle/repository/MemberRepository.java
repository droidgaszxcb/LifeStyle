package com.team.lifestyle.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team.lifestyle.entity.MemberEntity;

public interface MemberRepository extends JpaRepository<MemberEntity, Long>{

}
