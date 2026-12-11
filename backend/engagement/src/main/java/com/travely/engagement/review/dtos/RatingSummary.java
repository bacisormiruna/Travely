package com.travely.engagement.review.dtos;

public record RatingSummary(
        Long attractionId,
        double averageRating,
        long reviewCount
) {}
