package com.travely.engagement.review.controller;

import com.travely.engagement.common.PageResponse;
import com.travely.engagement.config.CurrentUser;
import com.travely.engagement.review.dtos.CreateReviewRequest;
import com.travely.engagement.review.dtos.RatingSummary;
import com.travely.engagement.review.dtos.ReviewResponse;
import com.travely.engagement.review.dtos.UpdateReviewRequest;
import com.travely.engagement.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public PageResponse<ReviewResponse> findByAttraction(
            @RequestParam Long attractionId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return reviewService.findByAttraction(attractionId, pageable);
    }

    @GetMapping("/summary")
    public RatingSummary summary(@RequestParam Long attractionId) {
        return reviewService.getSummary(attractionId);
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> create(@AuthenticationPrincipal Jwt jwt,
                                                 @Valid @RequestBody CreateReviewRequest request) {
        ReviewResponse created = reviewService.create(CurrentUser.from(jwt), request);
        return ResponseEntity.created(URI.create("/api/reviews/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ReviewResponse update(@AuthenticationPrincipal Jwt jwt,
                                 @PathVariable Long id,
                                 @Valid @RequestBody UpdateReviewRequest request) {
        return reviewService.update(CurrentUser.from(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        reviewService.delete(CurrentUser.from(jwt), id);
    }
}
