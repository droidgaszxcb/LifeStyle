package com.team.lifestyle.dto;

//서로 다른 제공자(구글 네이버 카카오) 정보 > 정규화
public interface OAuth2Response {
	String getProvider();
	String getProviderId();
	String getEmail();
	String getName();
	String getPicture();
}
