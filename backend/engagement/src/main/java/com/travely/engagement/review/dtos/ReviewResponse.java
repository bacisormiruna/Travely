package com.travely.engagement.review.dtos;

import com.travely.engagement.review.entities.Review;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long attractionId,
        String attractionName,
        Long userId,
        String authorName,
        Integer rating,
        String comment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}