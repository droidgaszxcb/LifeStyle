package com.team.lifestyle.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "tblReview")
public class ReviewEntity {

    @Id
    @SequenceGenerator(name = "seqReview", sequenceName = "seqReview", allocationSize = 1)
    @GeneratedValue(generator = "seqReview", strategy = GenerationType.SEQUENCE)
    private Long reviewId;

    private Long productId;
    private Long memberId;
    private Long orderItemId;
    private Integer rating;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
