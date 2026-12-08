package com.team.lifestyle.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.team.lifestyle.enums.MemberRole;
import com.team.lifestyle.enums.MemberStatus;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDto {
	private Long memberId;
	private String email;
	private String name;
	private String nickname;
	private String phone;
	private LocalDate birthDate;
	private MemberRole role;
	private MemberStatus status;
	private LocalDateTime termsAgreedAt;
	private LocalDateTime privacyAgreedAt;
	private String marketingAgreed;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private LocalDateTime withdrawnAt;
	private LocalDateTime lastLoginAt;
}
