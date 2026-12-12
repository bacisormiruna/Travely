package com.travely.engagement.wishlist.repository;

import com.travely.engagement.wishlist.entities.WishlistItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {

    @EntityGraph(attributePaths = "attraction")
    Page<WishlistItem> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT w.attraction.attractionId FROM WishlistItem w WHERE w.userId = :userId")
    List<Long> findAttractionIdsByUserId(@Param("userId") Long userId);

    @Modifying
    @Query(value = """
            INSERT INTO wishlist_items (user_id, attraction_id)
            VALUES (:userId, :attractionId)
            ON CONFLICT (user_id, attraction_id) DO NOTHING
            """, nativeQuery = true)
    int addIfMissing(@Param("userId") Long userId, @Param("attractionId") Long attractionId);

    @Modifying
    @Query("DELETE FROM WishlistItem w WHERE w.userId = :userId AND w.attraction.attractionId = :attractionId")
    int removeByUserIdAndAttractionId(@Param("userId") Long userId, @Param("attractionId") Long attractionId);
}
