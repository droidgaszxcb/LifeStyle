package com.team.lifestyle.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.team.lifestyle.entity.ReviewEntity;
import com.team.lifestyle.enums.MemberStatus;
import com.team.lifestyle.repository.ReviewQueryRepository.ReviewRow;

import lombok.Getter;

// 리뷰 목록의 리뷰 하나
@Getter
public class ReviewDto {

    // 탈퇴 회원은 작성자를 가린다 (명세 F-REV-01)
    private static final String WITHDRAWN_WRITER = "탈퇴한 회원";

    private final Long reviewId;
    private final int rating;
    private final String content;
    private final String writerNickname;
    private final String optionName;
    private final List<String> imageUrls;
    private final LocalDateTime createdAt;
    private final boolean edited;

    private ReviewDto(Long reviewId, int rating, String content, String writerNickname, String optionName,
            List<String> imageUrls, LocalDateTime createdAt, boolean edited) {
        this.reviewId = reviewId;
        this.rating = rating;
        this.content = content;
        this.writerNickname = writerNickname;
        this.optionName = optionName;
        this.imageUrls = imageUrls;
        this.createdAt = createdAt;
        this.edited = edited;
    }

    // imageUrls는 Service가 사진 테이블에서 한 번에 찾아 넘겨준다 (사진이 없으면 빈 목록)
    public static ReviewDto from(ReviewRow row, List<String> imageUrls) {
        ReviewEntity review = row.review();
        String writer = row.memberStatus() == MemberStatus.WITHDRAWN || row.nickname() == null
                ? WITHDRAWN_WRITER
                : row.nickname();

        return new ReviewDto(
                review.getReviewId(),
                review.getRating(),
                review.getContent(),
                writer,
                row.optionName(),
                imageUrls,
                review.getCreatedAt(),
                // 수정한 적이 있으면 화면에 '수정됨' 표시용
                review.getUpdatedAt() != null && review.getUpdatedAt().isAfter(review.getCreatedAt()));
    }
}
