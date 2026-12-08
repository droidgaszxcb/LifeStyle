package com.team.lifestyle.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.team.lifestyle.enums.MemberRole;
import com.team.lifestyle.enums.MemberStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tblMember")
public class MemberEntity {
	@Id
	@SequenceGenerator(name = "seqMember", allocationSize = 1, sequenceName = "seqMember")
	@GeneratedValue(generator = "seqMember", strategy = GenerationType.SEQUENCE)
	private Long memberId;
	private String email;
	private String name;
	private String nickname;
	private String phone;
	private LocalDate birthDate;
	@Enumerated(EnumType.STRING)
	private MemberRole role;
	@Enumerated(EnumType.STRING)
	private MemberStatus status;
	private LocalDateTime termsAgreedAt;
	private LocalDateTime privacyAgreedAt;
	private String marketingAgreed;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private LocalDateTime withdrawnAt;
	private LocalDateTime lastLoginAt;
}
