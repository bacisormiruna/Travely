package com.travely.engagement.review.dtos;

import jakarta.validation.constraints.*;

public record CreateReviewRequest(
        @NotNull(message = "Attraction is required")
        Long attractionId,

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Rating must be between 1 and 5")
        @Max(value = 5, message = "Rating must be between 1 and 5")
        Integer rating,

        @Size(max = 2000, message = "Comment can have at most 2000 characters")
        String comment
) {}
