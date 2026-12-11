package com.team.lifestyle.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class VirtualFittingRequest {
    private List<Long> optionIds;
    private MultipartFile personImage;
}
