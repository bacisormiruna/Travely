package com.travely.engagement.review.repository;

import com.travely.engagement.review.entities.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @EntityGraph(attributePaths = "attraction")
    Page<Review> findByAttractionAttractionId(Long attractionId, Pageable pageable);

    boolean existsByUserIdAndAttractionAttractionId(Long userId, Long attractionId);

    long countByAttractionAttractionId(Long attractionId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.attraction.attractionId = :attractionId")
    Double averageRating(@Param("attractionId") Long attractionId);
}
