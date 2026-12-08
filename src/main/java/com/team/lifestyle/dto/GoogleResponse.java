package com.team.lifestyle.dto;

import java.util.Map;

public class GoogleResponse implements OAuth2Response{
	
	private final Map<String, Object> attributes;
	
	public GoogleResponse(Map<String, Object> attributes) {
		this.attributes = attributes;
	}
	
	//제공자
	public String getProvider() {
		
		return "GOOGLE";
	}
	
	//제공자에서 발급한 아이디
	public String getProviderId() {
		
		Object value = attributes.get("sub");
		
		return value != null ? value.toString() : null;
	}
	
	//이메일
	public String getEmail() {
		
		Object value = attributes.get("email");
		
		return value != null ? value.toString() : null;
	}

	//이름
	public String getName() {
		
		Object value = attributes.get("name");
		
		return value != null ? value.toString() : null;
	}
	
	//프로필 사진
	public String getPicture() {
		
		Object value = attributes.get("picture");
		
		return value != null ? value.toString() : null;
	}
}
