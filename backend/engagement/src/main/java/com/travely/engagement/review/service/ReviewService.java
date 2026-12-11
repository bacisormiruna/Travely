package com.travely.engagement.review.service;

import com.travely.engagement.attraction.KnownAttraction;
import com.travely.engagement.attraction.repository.KnownAttractionRepository;
import com.travely.engagement.common.PageResponse;
import com.travely.engagement.config.CurrentUser;
import com.travely.engagement.exceptions.ConflictException;
import com.travely.engagement.exceptions.ForbiddenException;
import com.travely.engagement.exceptions.ResourceNotFoundException;
import com.travely.engagement.review.dtos.CreateReviewRequest;
import com.travely.engagement.review.dtos.RatingSummary;
import com.travely.engagement.review.dtos.ReviewResponse;
import com.travely.engagement.review.dtos.UpdateReviewRequest;
import com.travely.engagement.review.entities.Review;
import com.travely.engagement.review.mappers.ReviewMapper;
import com.travely.engagement.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final KnownAttractionRepository knownAttractionRepository;
    private final ReviewMapper reviewMapper;

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> findByAttraction(Long attractionId, Pageable pageable) {
        ensureAttractionExists(attractionId);
        var page = reviewRepository.findByAttractionAttractionId(attractionId, pageable)
                .map(reviewMapper::toResponse);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public RatingSummary getSummary(Long attractionId) {
        ensureAttractionExists(attractionId);
        Double average = reviewRepository.averageRating(attractionId);
        long count = reviewRepository.countByAttractionAttractionId(attractionId);
        double rounded = average == null ? 0.0 : Math.round(average * 10) / 10.0;
        return new RatingSummary(attractionId, rounded, count);
    }

    @Transactional
    public ReviewResponse create(CurrentUser user, CreateReviewRequest request) {
        KnownAttraction attraction = getAttractionOrThrow(request.attractionId());

        if (reviewRepository.existsByUserIdAndAttractionAttractionId(user.id(), request.attractionId())) {
            throw new ConflictException("You have already reviewed this attraction");
        }

        Review review = new Review();
        review.setAttraction(attraction);
        review.setUserId(user.id());
        review.setAuthorName(user.name());
        review.setRating(request.rating());
        review.setComment(normalizeComment(request.comment()));

        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Transactional
    public ReviewResponse update(CurrentUser user, Long reviewId, UpdateReviewRequest request) {
        Review review = getReviewOrThrow(reviewId);

        if (!review.getUserId().equals(user.id())) {
            throw new ForbiddenException("You can only edit your own reviews");
        }

        review.setRating(request.rating());
        review.setComment(normalizeComment(request.comment()));
        return reviewMapper.toResponse(review);
    }

    @Transactional
    public void delete(CurrentUser user, Long reviewId) {
        Review review = getReviewOrThrow(reviewId);

        if (!review.getUserId().equals(user.id()) && !user.admin()) {
            throw new ForbiddenException("You can only delete your own reviews");
        }

        reviewRepository.delete(review);
    }

    private Review getReviewOrThrow(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review with id %d not found".formatted(id)));
    }

    private KnownAttraction getAttractionOrThrow(Long attractionId) {
        return knownAttractionRepository.findById(attractionId)
                .orElseThrow(() -> new ResourceNotFoundException("Attraction with id %d not found".formatted(attractionId)));
    }

    private void ensureAttractionExists(Long attractionId) {
        if (!knownAttractionRepository.existsById(attractionId)) {
            throw new ResourceNotFoundException("Attraction with id %d not found".formatted(attractionId));
        }
    }

    private String normalizeComment(String comment) {
        return (comment == null || comment.isBlank()) ? null : comment.trim();
    }
}
