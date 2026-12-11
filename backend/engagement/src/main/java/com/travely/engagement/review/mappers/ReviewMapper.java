package com.travely.engagement.review.mappers;

import com.travely.engagement.review.dtos.ReviewResponse;
import com.travely.engagement.review.entities.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getAttraction().getAttractionId(),
                review.getAttraction().getName(),
                review.getUserId(),
                review.getAuthorName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
